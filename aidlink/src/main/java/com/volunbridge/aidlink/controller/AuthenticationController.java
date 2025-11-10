
package com.volunbridge.aidlink.controller;

import com.volunbridge.aidlink.config.JwtTokenProvider;
import com.volunbridge.aidlink.dto.*;
import com.volunbridge.aidlink.dto.Request.LoginRequest;
import com.volunbridge.aidlink.dto.ErrorResponse;
import com.volunbridge.aidlink.dto.response.LoginResponse;
import com.volunbridge.aidlink.dto.response.LoginStatusResponse;
import com.volunbridge.aidlink.dto.response.VerificationSandboxResponse;
import com.volunbridge.aidlink.exception.WorkerStatusException;
import com.volunbridge.aidlink.service.AuthenticationService;
import com.volunbridge.aidlink.service.VerificationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;



import io.swagger.v3.oas.annotations.Operation;

import io.swagger.v3.oas.annotations.responses.ApiResponse;

import io.swagger.v3.oas.annotations.responses.ApiResponses;

import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;



@Tag(name = "1. 身份驗證 (Authentication)")

@RestController

@RequestMapping("/api/auth")

public class AuthenticationController {



    private final AuthenticationManager authenticationManager;

    private final JwtTokenProvider tokenProvider;

    private final VerificationService verificationService;

    private final AuthenticationService authenticationService;

    private final com.volunbridge.aidlink.repository.AdminRepository adminRepository; // Injected AdminRepository



    @Value("${vp-templates.worker-verification}")

    private String workerVerificationRef;



    public AuthenticationController(AuthenticationManager authenticationManager, JwtTokenProvider tokenProvider, VerificationService verificationService, AuthenticationService authenticationService, com.volunbridge.aidlink.repository.AdminRepository adminRepository) {

        this.authenticationManager = authenticationManager;

        this.tokenProvider = tokenProvider;

        this.verificationService = verificationService;

        this.authenticationService = authenticationService;

        this.adminRepository = adminRepository; // Initialize AdminRepository

    }



    @Operation(summary = "管理員帳號密碼登入", description = "提供管理員的帳號密碼，驗證成功後回傳 JWT Token。")

    @ApiResponses(value = {

            @ApiResponse(responseCode = "200", description = "登入成功，回傳 JWT Token"),

            @ApiResponse(responseCode = "401", description = "帳號或密碼錯誤")

    })

    @PostMapping("/login")

    public ResponseEntity<LoginResponse> authenticateAdmin(@Valid @RequestBody LoginRequest loginRequest) {

        Authentication authentication = authenticationManager.authenticate(

            new UsernamePasswordAuthenticationToken(loginRequest.username(), loginRequest.password())

        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwt = tokenProvider.createToken(authentication);



        // Find user and create UserDto

        String username = authentication.getName();

        com.volunbridge.aidlink.entity.Admin admin = adminRepository.findByUsername(username)

            .orElseThrow(() -> new org.springframework.security.core.userdetails.UsernameNotFoundException("User not found"));

        UserDto userDto = new UserDto(admin.getUsername(), admin.getRole());



        return ResponseEntity.ok(new LoginResponse(jwt, userDto));

    }



    @Operation(summary = "使用者登出", description = "主要由前端負責清除儲存的 JWT Token。後端可選擇性地將 Token 加入黑名單。")

    @ApiResponse(responseCode = "200", description = "登出成功")

    @PostMapping("/logout")

    public ResponseEntity<String> logout() {

        // For stateless JWTs, actual logout happens on the client by discarding the token.

        // Backend can optionally perform token invalidation (e.g., add to a blacklist) or session cleanup here.

        // For now, just return a success message.

        return ResponseEntity.ok("Logged out successfully");

    }



    @Operation(summary = "獲取「工作人員登入」的 VP 請求 QR Code", description = "產生一個用於「可驗證憑證 (VP)」的請求，並以 QR Code 的形式回傳，供工作人員 App 掃描登入。")

    @ApiResponses(value = {

            @ApiResponse(responseCode = "200", description = "成功獲取 QR Code 資訊"),

            @ApiResponse(responseCode = "500", description = "後端伺服器錯誤")

    })

    @GetMapping("/worker/login-request")

    public ResponseEntity<VerificationSandboxResponse> getWorkerLoginRequest() {

        VerificationSandboxResponse response = verificationService.getVerificationQRCode(workerVerificationRef);

        return ResponseEntity.ok(response);

    }



    @Operation(summary = "輪詢「工作人員登入」狀態", description = "前端在顯示 QR Code 後，應定期呼叫此 API。一旦工作人員掃描並同意提供憑證，此 API 會驗證通過並回傳 JWT，完成登入。")

    @ApiResponses(value = {

            @ApiResponse(responseCode = "200", description = "回傳登入狀態，`status` 為 `DONE` 時表示登入成功，並附帶 JWT Token"),

            @ApiResponse(responseCode = "500", description = "後端伺服器錯誤")

    })

    @GetMapping("/worker/login/token/{transactionId}")

    public ResponseEntity<LoginStatusResponse> getWorkerLoginToken(@PathVariable String transactionId, HttpServletRequest request) {

        try {

            LoginStatusResponse response = authenticationService.loginWithVp(transactionId, request);

            return ResponseEntity.ok(response);

        } catch (WorkerStatusException e) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new LoginStatusResponse("ERROR", null, null, e.getMessage()));

        }

    }

}


