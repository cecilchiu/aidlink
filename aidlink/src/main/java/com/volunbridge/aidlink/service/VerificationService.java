package com.volunbridge.aidlink.service;

import com.volunbridge.aidlink.dto.*;
import com.volunbridge.aidlink.dto.response.HumanResourceDemandResponse;
import com.volunbridge.aidlink.dto.response.VerificationResultResponse;
import com.volunbridge.aidlink.dto.response.VerificationSandboxResponse;
import com.volunbridge.aidlink.entity.BaseProfile;
import com.volunbridge.aidlink.entity.VerifiedUserProfile;
import com.volunbridge.aidlink.repository.BaseProfileRepository;
import com.volunbridge.aidlink.repository.VerifiedUserProfileRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Service
public class VerificationService {

    private final WebClient webClient;
    private final VerifiedUserProfileRepository verifiedUserProfileRepository;
    private final BaseProfileRepository baseProfileRepository;
    private final HumanDemandService humanDemandService;
    private final DemandService demandService;
    private final InventoryItemService inventoryItemService;

    private final String accessToken = "UTWtr8RROM8uzMoYFqErov6tUuIO6iyX";

    public VerificationService(WebClient.Builder webClientBuilder, VerifiedUserProfileRepository verifiedUserProfileRepository, BaseProfileRepository baseProfileRepository, HumanDemandService humanDemandService, DemandService demandService, InventoryItemService inventoryItemService) {
        this.webClient = webClientBuilder.baseUrl("https://verifier-sandbox.wallet.gov.tw").build();
        this.verifiedUserProfileRepository = verifiedUserProfileRepository;
        this.baseProfileRepository = baseProfileRepository;
        this.humanDemandService = humanDemandService;
        this.demandService = demandService;
        this.inventoryItemService = inventoryItemService;
    }

    public VerificationSandboxResponse getVerificationQRCode(String ref) {
        // 1. 產生唯一的 transactionId
        String transactionId = UUID.randomUUID().toString();

        // 2. 呼叫外部 API
        VerificationSandboxResponse response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/oidvp/qrcode")
                        .queryParam("ref", ref)
                        .queryParam("transactionId", transactionId)
                        .build())
                .header("Access-Token", accessToken)
                .retrieve()
                .bodyToMono(VerificationSandboxResponse.class)
                .block();

        // 3. 儲存 QR Code 並回傳
        return Optional.ofNullable(response)
                .map(this::saveQrCodeToFile)
                .orElseThrow(() -> new RuntimeException("從 Sandbox API 未收到任何回應"));
    }

    public PollingResponseDto getVerificationResult(String transactionId,
                                                    boolean needToSaveVerifiedUser,
                                                    boolean isGetCurrentMission,
                                                    boolean isSupplierStation,
                                                    HttpServletRequest request) {
        return webClient.post()
                .uri("/api/oidvp/result")
                .header("Access-Token", accessToken)
                .bodyValue(Map.of("transactionId", transactionId))
                .retrieve()
                .bodyToMono(VerificationResultResponse.class)
                .map(result -> {
                    PollingResponseDto pollingResponse = transformToPollingResponse(result, needToSaveVerifiedUser, isGetCurrentMission, isSupplierStation,request);
                    return pollingResponse;
                })
                .onErrorResume(WebClientResponseException.class, ex -> {
                    if (ex.getStatusCode() == HttpStatus.BAD_REQUEST) {
                        return Mono.just(new PollingResponseDto("PENDING", "報到失敗",null, null,null));
                    }
                    return Mono.error(ex);
                })
                .block();
    }

    private PollingResponseDto transformToPollingResponse(VerificationResultResponse thirdPartyResponse,
                                                          boolean needToSaveVerifiedUser,
                                                          boolean isGetCurrentMission,
                                                          boolean isSupplierStation,
                                                          HttpServletRequest request) {
        if (thirdPartyResponse == null || thirdPartyResponse.data() == null || thirdPartyResponse.data().isEmpty()) {
            return new PollingResponseDto("PENDING","報到失敗",null, null,null);
        }

        CredentialDataDto credentialData = thirdPartyResponse.data().get(0);
        String name = null;
        String rocBirthday = null;
        String registeredAddress = null;
        String contactPhone = null;
        String bloodType = null;
        String nationalIdNo = null;
        String professionalLicense = null;
        String driverLicense = null;
        String specialSkill = null;
        String effortLevel = null;
        String language = null;
        String emergencyContact = null;
        String emergencyContactPhone = null;

        for (ClaimDto claim : credentialData.claims()) {
            switch (claim.ename()) {
                case "name" -> name = claim.value();
                case "ad_birthday" -> rocBirthday = claim.value();
                case "registered_address" -> registeredAddress = claim.value();
                case "contact_phone" -> contactPhone = claim.value();
                case "blood_type" -> bloodType = claim.value();
                case "id_number" -> nationalIdNo = claim.value();
                case "professional_license" -> professionalLicense = claim.value();
                case "driver_license" -> driverLicense = claim.value();
                case "special_skill" -> specialSkill = claim.value();
                case "effort_level" -> effortLevel = claim.value();
                case "language" -> language = claim.value();
                case "emergency_contact" -> emergencyContact = claim.value();
                case "emergency_contact_phone" -> emergencyContactPhone = claim.value();
            }
        }

        VerifiedUserDataDto userData = new VerifiedUserDataDto(
                name,
                rocBirthday,
                registeredAddress,
                contactPhone,
                bloodType,
                nationalIdNo,
                professionalLicense,
                driverLicense,
                specialSkill,
                effortLevel,
                language,
                emergencyContact,
                emergencyContactPhone
        );
        // 將轉換後的資料存入資料庫
        if(needToSaveVerifiedUser && verifiedUserProfileRepository.findByContactPhone(contactPhone).isEmpty()){
            String finalContactPhone = contactPhone;
            Long baseProfileId = baseProfileRepository.findByContactPhone(contactPhone)
                    .map(BaseProfile::getId)
                    .orElseThrow(() -> new RuntimeException("BaseProfile not found for contact phone: " + finalContactPhone));

            VerifiedUserProfile profileToSave = new VerifiedUserProfile(baseProfileId, userData);
            verifiedUserProfileRepository.save(profileToSave);
            System.out.println("已將驗證成功的資料存入 verified_user_profile 資料表。");
        }

        if (isGetCurrentMission) {
            return new PollingResponseDto("SUCCESS", "報到成功", userData, demandService.findOnBoardTask(contactPhone).getRecommendTask(), new ArrayList<>());
        }
        if (isSupplierStation) {
            return new PollingResponseDto("SUCCESS", "物資站報到成功", userData, demandService.findOnBoardTask(contactPhone).getRecommendTask(), inventoryItemService.getInventoryByRole(contactPhone));
        }

        return new PollingResponseDto("SUCCESS", humanDemandService.getRecommendTask(userData, request).getMessage(), userData, humanDemandService.getRecommendTask(userData, request).getRecommendTask(), new ArrayList<>());
    }

    private VerificationSandboxResponse saveQrCodeToFile(VerificationSandboxResponse response) {
        try {
            String base64Image = response.qrCodeImage().split(",")[1];
            byte[] imageBytes = Base64.getDecoder().decode(base64Image);
            Path qrCodeDir = Paths.get("qrcodes");
            if (!Files.exists(qrCodeDir)) {
                Files.createDirectories(qrCodeDir);
            }
            Path filePath = qrCodeDir.resolve(response.transactionId() + ".png");
            Files.write(filePath, imageBytes);
            System.out.println("Verification QR Code 已儲存至: " + filePath.toAbsolutePath());
        } catch (IOException | ArrayIndexOutOfBoundsException e) {
            System.err.println("儲存 Verification QR Code 圖片時發生錯誤: " + e.getMessage());
        }
        return response;
    }
}