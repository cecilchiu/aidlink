package com.volunbridge.aidlink.controller;

import com.volunbridge.aidlink.dto.WorkerDto;
import com.volunbridge.aidlink.dto.WorkerStatusUpdateRequest;
import com.volunbridge.aidlink.dto.response.EnrollmentRequestResponse;
import com.volunbridge.aidlink.dto.response.EnrollmentStatusResponse;
import com.volunbridge.aidlink.dto.response.IssueVcResponse;
import com.volunbridge.aidlink.service.WorkerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "5. 工作人員管理 (Worker Management)")
@RestController
@RequestMapping("/api/workers")
@SecurityRequirement(name = "bearerAuth")
public class WorkerController {

    private final WorkerService workerService;

    public WorkerController(WorkerService workerService) {
        this.workerService = workerService;
    }

    @Operation(summary = "(步驟一) 獲取註冊工作人員的 QR Code", description = "產生一個要求使用者出示「志工證」的 VP 請求 QR Code，用於將志工註冊為系統的「工作人員」。僅限 Admin 操作。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功獲取 QR Code"),
            @ApiResponse(responseCode = "403", description = "權限不足"),
            @ApiResponse(responseCode = "500", description = "後端伺服器錯誤")
    })
    @GetMapping("/enrollment-request")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<EnrollmentRequestResponse> getEnrollmentRequest() {
        EnrollmentRequestResponse response = workerService.initiateEnrollment();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "(步驟二) 輪詢註冊狀態並建立工作人員", description = "前端透過交易 ID，輪詢使用者出示 VP 的驗證結果。驗證成功後，後端會用 VP 裡的資料建立一筆新的 Worker 紀錄。僅限 Admin 操作。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功獲取狀態，`status` 為 `DONE` 時表示已成功建立 Worker"),
            @ApiResponse(responseCode = "403", description = "權限不足"),
            @ApiResponse(responseCode = "500", description = "後端伺服器錯誤")
    })
    @GetMapping("/enrollment/status/{transactionId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<EnrollmentStatusResponse> getEnrollmentStatus(@PathVariable String transactionId, HttpServletRequest request) {
        EnrollmentStatusResponse response = workerService.getEnrollmentStatusAndCreateWorker(transactionId, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "(步驟三) 為工作人員發行「工作人員證」", description = "在 Worker 紀錄建立後，呼叫此 API 為該 Worker 發行一張「工作人員證 VC」，這張 VC 將用於工作人員的登入。僅限 Admin 操作。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功發行或已發行"),
            @ApiResponse(responseCode = "403", description = "權限不足"),
            @ApiResponse(responseCode = "404", description = "找不到指定的 Worker"),
            @ApiResponse(responseCode = "500", description = "後端伺服器錯誤")
    })
    @PostMapping("/{workerId}/issue-vc")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<IssueVcResponse> issueWorkerVc(@PathVariable Long workerId) {
        IssueVcResponse response = workerService.issueWorkerVc(workerId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "獲取工作人員列表", description = "獲取所有工作人員的列表，支援分頁和搜尋。僅限 Admin 操作。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功獲取工作人員列表"),
            @ApiResponse(responseCode = "403", description = "權限不足"),
            @ApiResponse(responseCode = "500", description = "後端伺服器錯誤")
    })
    @GetMapping("/list")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Page<WorkerDto>> getAllWorkers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String searchKeyword) {
        Page<WorkerDto> workersPage = workerService.getAllWorkers(page, size, searchKeyword);
        return ResponseEntity.ok(workersPage);
    }

    @Operation(summary = "更新工作人員狀態", description = "更新指定工作人員的啟用/停用狀態。僅限 Admin 操作。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功更新工作人員狀態"),
            @ApiResponse(responseCode = "403", description = "權限不足"),
            @ApiResponse(responseCode = "404", description = "找不到指定的 Worker"),
            @ApiResponse(responseCode = "500", description = "後端伺服器錯誤")
    })
    @PutMapping("/{workerId}/status")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> updateWorkerStatus(@PathVariable Long workerId, @RequestBody WorkerStatusUpdateRequest request) {
        workerService.updateWorkerStatus(workerId, request.getStatus());
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "刪除工作人員", description = "刪除指定工作人員，並撤銷其工作人員證。僅限 Admin 操作。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功刪除工作人員"),
            @ApiResponse(responseCode = "403", description = "權限不足"),
            @ApiResponse(responseCode = "404", description = "找不到指定的 Worker"),
            @ApiResponse(responseCode = "500", description = "後端伺服器錯誤")
    })
    @DeleteMapping("/{workerId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteWorker(@PathVariable Long workerId) {
        workerService.deleteWorker(workerId);
        return ResponseEntity.ok().build();
    }
}