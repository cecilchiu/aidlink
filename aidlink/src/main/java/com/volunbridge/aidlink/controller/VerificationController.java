
package com.volunbridge.aidlink.controller;

import com.volunbridge.aidlink.dto.PollingResponseDto;
import com.volunbridge.aidlink.dto.response.VerificationSandboxResponse;
import com.volunbridge.aidlink.entity.InventoryItem;
import com.volunbridge.aidlink.service.VerificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "3. 可驗證憑證 (Verifiable Presentation)")
@RestController
@RequestMapping("/api/verifications") // 將 Controller 的基礎路徑改為更有語意的 /api/verifications
public class VerificationController {

    private final VerificationService verificationService;

    // 從 application.yml 注入 VP 模板的 ref 代碼
    @Value("${vp-templates.worker-verification}")
    private String workerVerificationRef;

    @Value("${vp-templates.volunteer-verification}")
    private String volunteerVerificationRef;

    @Value("${vp-templates.current-mission-verification}")
    private String currentMissionVerificationRef;

    public VerificationController(VerificationService verificationService) {
        this.verificationService = verificationService;
    }


    @Operation(summary = "獲取「啟用新人員」的 VP 請求 QR Code", description = "產生一個要求使用者出示「志工證」的 VP (可驗證憑證) 請求 QR Code，用於將既有志工註冊為系統的「工作人員」。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功獲取 QR Code"),
            @ApiResponse(responseCode = "500", description = "後端伺服器錯誤")
    })
    @GetMapping("/volunteer/enrollment-request")
    public ResponseEntity<VerificationSandboxResponse> getVolunteerEnrollmentRequest() {
        try {
            VerificationSandboxResponse response = verificationService.getVerificationQRCode(volunteerVerificationRef);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("在 /volunteer/enrollment-request 處理請求時發生錯誤: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    @Operation(summary = "獲取「當前任務」的 VP 請求 QR Code", description = "產生一個要求使用者出示「志工證」以獲取「當前任務」的 VP (可驗證憑證) 請求 QR Code。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功獲取 QR Code"),
            @ApiResponse(responseCode = "500", description = "後端伺服器錯誤")
    })
    @GetMapping("/volunteer/mission/current-request")
    public ResponseEntity<VerificationSandboxResponse> getCurrentMissionRequest() {
        try {
            VerificationSandboxResponse response = verificationService.getVerificationQRCode(currentMissionVerificationRef);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("在 /volunteer/mission/current-request 處理請求時發生錯誤: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    @Operation(summary = "輪詢 VP 驗證結果", description = "前端透過交易 ID，輪詢使用者出示 VP 的驗證結果 (例如：是否已掃描、驗證是否成功、以及回傳的資料)。適用於所有 VP 驗證流程。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功獲取驗證結果"),
            @ApiResponse(responseCode = "500", description = "後端伺服器錯誤")
    })
    @GetMapping("/result/{transactionId}")
    public ResponseEntity<PollingResponseDto> getVerificationResult(@PathVariable String transactionId, HttpServletRequest request) {
        try {
            PollingResponseDto response = verificationService.getVerificationResult(transactionId, true, false, false,request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("[getVerificationResult]" + transactionId + " 處理請求時發生錯誤: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    @Operation(summary = "前端輪詢「當前任務」的 VP 驗證結果", description = "前端透過交易 ID，輪詢使用者出示「志工證」以獲取「當前任務」的驗證結果。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功獲取驗證結果"),
            @ApiResponse(responseCode = "500", description = "後端伺服器錯誤")
    })
    @GetMapping("/volunteer/mission/result/{transactionId}")
    public ResponseEntity<PollingResponseDto> getCurrentMissionVerificationResult(@PathVariable String transactionId, HttpServletRequest request) {
        try {
            // 傳入 false 以觸發「當前任務」的特定後續流程
            PollingResponseDto response = verificationService.getVerificationResult(transactionId, false, true,false, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("[getCurrentMissionVerificationResult]" + transactionId + " 處理請求時發生錯誤: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }


    @Operation(summary = "前端輪詢「當前獲取物資」的 VP 驗證結果", description = "前端透過交易 ID，輪詢使用者出示「志工證」以獲取「物資」的驗證結果。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功獲取驗證結果"),
            @ApiResponse(responseCode = "500", description = "後端伺服器錯誤")
    })
    @GetMapping("/result/supplier/{transactionId}")
    public ResponseEntity<PollingResponseDto> getVerificationResultSupplier(@PathVariable String transactionId, HttpServletRequest request) {
        try {
            PollingResponseDto response = verificationService.getVerificationResult(transactionId, false, false, true,request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("[getVerificationResult]" + transactionId + " 處理請求時發生錯誤: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

}
