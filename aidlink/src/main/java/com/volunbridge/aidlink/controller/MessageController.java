package com.volunbridge.aidlink.controller;

import com.volunbridge.aidlink.dto.response.BoardStatusDemandTaskResponse;
import com.volunbridge.aidlink.dto.Coordinates;
import com.volunbridge.aidlink.dto.response.HumanResourceDemandResponse;
import com.volunbridge.aidlink.dto.VerifiedUserDataDto;
import com.volunbridge.aidlink.entity.InventoryItem;
import com.volunbridge.aidlink.enums.AdjustInventoryStatus;
import com.volunbridge.aidlink.enums.RecordStatus;
import com.volunbridge.aidlink.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "簡訊郵件訊息管理(message Management)")
@RestController
@RequestMapping("/message") // 將基礎路徑改為 /api
public class MessageController {

    private final MessageService messageService;
    private final HumanDemandService humanDemandService;
    private final DemandService demandService;
    private final InventoryItemService inventoryItemService;
    private final Ipservice ipservice;

    public MessageController(MessageService messageService, HumanDemandService humanDemandService, DemandService demandService, InventoryItemService inventoryItemService, Ipservice ipservice) {
        this.messageService = messageService;
        this.humanDemandService = humanDemandService;
        this.demandService = demandService;
        this.inventoryItemService = inventoryItemService;
        this.ipservice = ipservice;
    }

    @GetMapping("/send-mail-code")
    public void validateMessage(@RequestParam String name, @RequestParam String email) {
        messageService.sendEmail(name, email);
    }

    @GetMapping("/validate-mail-code")
    public boolean validateEmailPass(@RequestParam String email, @RequestParam String code) {
       return messageService.validatedEmail(email, code);
    }

    @PostMapping("/recommend")
    public ResponseEntity<HumanResourceDemandResponse> getRecommendedDemands(@Valid @RequestBody VerifiedUserDataDto userDataDto,HttpServletRequest request) {
        HumanResourceDemandResponse recommendedDemands = humanDemandService.getRecommendTask(userDataDto, request);
        return ResponseEntity.ok(recommendedDemands);
    }

    @GetMapping("/add")
    public boolean addDemandTaskPeople(@RequestParam Long taskId, @RequestParam String phone) throws Exception {
        return demandService.addDemandTaskPeople(taskId, phone);
    }

    @GetMapping("/off-broad")
    public ResponseEntity<BoardStatusDemandTaskResponse> offBroadDemandTask(@RequestParam String phone, @RequestParam boolean needDeleted) throws Exception {
        return ResponseEntity.ok(demandService.offBoardDemandTask(phone,needDeleted));
    }

    @GetMapping("/task-volunteers")
    public List<VerifiedUserDataDto> getTaskVolunteers(@RequestParam Long taskId, @RequestParam List<RecordStatus> status ) {
        return demandService.getTaskVolunteers(taskId,status);
    }

    @GetMapping("/adjust/inventory")
    public ResponseEntity<InventoryItem> adjustInventoryItems(
            @RequestParam Long id,
            @RequestParam AdjustInventoryStatus status,
            @RequestParam int count) throws Exception {
        InventoryItem updated = inventoryItemService.adjustInventoryItems(id, status, count);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/whereami")
    @Operation(summary = "獲取使用者當前經緯度", description = "根據請求的 IP 位址，回傳使用者大概的地理經緯度。")
    public ResponseEntity<Coordinates> whereAmI(HttpServletRequest request) {
        Coordinates coords = ipservice.getCoordinatesFromRequest(request);
        if (coords != null) {
            return ResponseEntity.ok(coords);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/warn/inventory")
    public ResponseEntity<List<InventoryItem>> adjustInventoryItems() {
        List<InventoryItem> updated = inventoryItemService.getWarnInventoryItems();
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/volunteers")
    @Operation(summary = "志工參與任務", description = "獲取當下任務下方參與的所有志工資料")
    public HumanResourceDemandResponse getTaskVolunteers(@RequestParam String phone) {

        return demandService.findOnBoardTask(phone);
    }
}