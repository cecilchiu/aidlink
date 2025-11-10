package com.volunbridge.aidlink.controller;

import com.volunbridge.aidlink.dto.*;
import com.volunbridge.aidlink.dto.Request.RegisterRequest;
import com.volunbridge.aidlink.dto.Request.UpdateIssuanceStatusRequest;
import com.volunbridge.aidlink.dto.response.SandboxApiResponse;
import com.volunbridge.aidlink.dto.response.UpdateIssuanceStatusResponse;
import com.volunbridge.aidlink.service.RegisterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "2. 志工註冊與憑證發行 (Volunteer Registration & VC Issuance)")
@RestController
@RequestMapping("/api")
public class RegisterController {

    private final RegisterService registerService;

    @Value("${vc-templates.volunteer-card}")
    private String volunteerCardVcUid;

    public RegisterController(RegisterService registerService) {
        this.registerService = registerService;
    }

    @Operation(summary = "建立「志工證」註冊用的 QR Code", description = "接收使用者提供的註冊資料 (如身分證、姓名等)，並產生一個用於發行「志工證」VC 的 QR Code。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功產生 QR Code"),
            @ApiResponse(responseCode = "400", description = "輸入資料格式錯誤"),
            @ApiResponse(responseCode = "500", description = "後端伺服器錯誤")
    })
    @PostMapping("/qrcode/data")
    public ResponseEntity<SandboxApiResponse> createQrCode(@Valid @RequestBody RegisterRequest request) {
        try {
            // 呼叫通用的 Service 方法，並傳入從設定檔讀取的「志工證」vcUid
            SandboxApiResponse response = registerService.createRegistrationVC(request, volunteerCardVcUid);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("在 /api/qrcode/data 處理請求時發生錯誤: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    @Operation(summary = "輪詢「志工證」的發行狀態", description = "前端透過此 API，使用 transactionId 來輪詢志工證 VC 的發行狀態 (例如：是否已掃描、是否已領取)。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功獲取狀態"),
            @ApiResponse(responseCode = "500", description = "後端伺服器錯誤")
    })
    @GetMapping("/issuance/status/{transactionId}")
    public ResponseEntity<IssuanceStatusDto> getIssuanceStatus(@PathVariable String transactionId) {
        try {
            IssuanceStatusDto response = registerService.getIssuanceStatus(transactionId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("在 /api/issuance/status/" + transactionId + " 處理請求時發生錯誤: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    @Operation(summary = "更新「志工證」的發行狀態 (Webhook)", description = "此 API 通常由 Gala-Chain 的 Webhook 呼叫。當 VC 發行狀態在鏈上有變動時，Gala-Chain 會通知此端點以更新資料庫中的狀態。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功更新狀態"),
            @ApiResponse(responseCode = "400", description = "輸入資料格式錯誤"),
            @ApiResponse(responseCode = "500", description = "後端伺服器錯誤")
    })
    @PutMapping("/issuance/status")
    public ResponseEntity<UpdateIssuanceStatusResponse> updateIssuanceStatus(@Valid @RequestBody UpdateIssuanceStatusRequest request) {
        try {
            UpdateIssuanceStatusResponse response = registerService.updateIssuanceStatus(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("在 /api/issuance/status 處理請求時發生錯誤: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
}