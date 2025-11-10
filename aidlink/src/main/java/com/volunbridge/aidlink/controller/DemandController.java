
package com.volunbridge.aidlink.controller;

import com.volunbridge.aidlink.dto.*;
import com.volunbridge.aidlink.dto.Request.CreateDemandRequest;
import com.volunbridge.aidlink.dto.Request.UpdateDemandStatusRequest;
import com.volunbridge.aidlink.dto.response.BoardStatusDemandTaskResponse;
import com.volunbridge.aidlink.dto.response.HumanResourceDemandResponse;
import com.volunbridge.aidlink.entity.HumanResourceDemand;
import com.volunbridge.aidlink.enums.RecordStatus;
import com.volunbridge.aidlink.enums.TaskStatus;
import com.volunbridge.aidlink.service.DemandService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

import com.volunbridge.aidlink.service.HumanDemandService;

@Tag(name = "4. 人力需求 (Human Resource Demands)")
@RestController
@RequestMapping("/api/demands")
@SecurityRequirement(name = "bearerAuth")
public class DemandController {

    private final DemandService demandService;
    private final HumanDemandService humanDemandService; // 注入 HumanDemandService

    public DemandController(DemandService demandService, HumanDemandService humanDemandService) {
        this.demandService = demandService;
        this.humanDemandService = humanDemandService; // 初始化
    }

    @Operation(summary = "更新人力需求的狀態", description = "更新指定 ID 的人力需求任務的狀態。僅限 Admin 或 Worker 操作。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功更新狀態"),
            @ApiResponse(responseCode = "400", description = "輸入資料格式錯誤"),
            @ApiResponse(responseCode = "404", description = "找不到指定的人力需求"),
            @ApiResponse(responseCode = "403", description = "權限不足")
    })
    @PutMapping("/status")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_WORKER')")
    public ResponseEntity<HumanResourceDemand> updateDemandStatus(@Valid @RequestBody UpdateDemandStatusRequest request) {
        HumanResourceDemand updatedDemand = demandService.updateDemandStatus(request.id(), request.status());
        return ResponseEntity.ok(updatedDemand);
    }

    @Operation(summary = "根據狀態獲取人力需求列表", description = "允許根據一個或多個任務狀態來篩選查詢人力需求列表。如果不提供狀態，則回傳所有需求。僅限 Admin 或 Worker 操作。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功獲取列表"),
            @ApiResponse(responseCode = "403", description = "權限不足")
    })
    @GetMapping
//    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_WORKER')")
    public ResponseEntity<List<HumanResourceDemand>> getDemandsByStatus(
            @RequestParam(required = false) Set<TaskStatus> statuses) {
        List<HumanResourceDemand> demands = demandService.findDemandsByStatuses(statuses);
        return ResponseEntity.ok(demands);
    }

    @Operation(summary = "建立新的人力需求", description = "由通報人或管理員建立一筆新的人力需求。初始狀態通常為 PENDING_VERIFICATION。僅限 Admin 或 Worker 操作。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "成功建立需求"),
            @ApiResponse(responseCode = "400", description = "輸入資料格式錯誤"),
            @ApiResponse(responseCode = "403", description = "權限不足")
    })
    @PostMapping
//    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_WORKER')")
    public ResponseEntity<HumanResourceDemand> createDemand(@Valid @RequestBody CreateDemandRequest request) {
        HumanResourceDemand createdDemand = demandService.createDemand(request);
        return new ResponseEntity<>(createdDemand, HttpStatus.CREATED);
    }

    @Operation(summary = "獲取人力需求狀態摘要", description = "獲取所有人力需求按狀態分組的數量摘要。此API為公開訪問。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功獲取狀態摘要")
    })
    @GetMapping("/status-summary")
    public ResponseEntity<List<DemandStatusSummaryDTO>> getDemandStatusSummary() {
        List<DemandStatusSummaryDTO> summary = demandService.getDemandStatusSummary();
        return ResponseEntity.ok(summary);
    }

    @Operation(summary = "使用者offBroad紀錄", description = "獲取所有人力需求按狀態分組的數量摘要。此API為公開訪問。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功獲取狀態摘要")
    })
    @GetMapping("/off-broad")
    public  ResponseEntity<BoardStatusDemandTaskResponse> offBroadDemandTask(@RequestParam String phone, @RequestParam boolean needDeleted) throws Exception {

        return ResponseEntity.ok(demandService.offBoardDemandTask(phone,needDeleted));
    }

    @Operation(summary = "使用者onboard紀錄", description = "獲取所有人力需求按狀態分組的數量摘要。此API為公開訪問。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功獲取狀態摘要")
    })

    @GetMapping("/on-broad")
    public  boolean onBroadDemandTask(@RequestParam Long taskId,
                                        @RequestParam String phone) throws Exception {

        return demandService.addDemandTaskPeople(taskId, phone);
    }

    @GetMapping("/task-volunteers")
    @Operation(summary = "參與人員", description = "獲取當下任務下方參與的所有志工資料")
    public List<VerifiedUserDataDto> getTaskVolunteers(@RequestParam Long taskId , @RequestParam List<RecordStatus> status) {

        return demandService.getTaskVolunteers(taskId,status);
    }

    @GetMapping("/volunteers")
    @Operation(summary = "志工參與任務", description = "獲取當下任務下方參與的所有志工資料")
    public HumanResourceDemandResponse getTaskVolunteers(@RequestParam String phone) {

        return demandService.findOnBoardTask(phone);
    }


}
