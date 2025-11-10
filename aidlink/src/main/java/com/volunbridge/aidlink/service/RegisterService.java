package com.volunbridge.aidlink.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.volunbridge.aidlink.dto.*;
import com.volunbridge.aidlink.dto.Request.RegisterRequest;
import com.volunbridge.aidlink.dto.Request.UpdateIssuanceStatusRequest;
import com.volunbridge.aidlink.dto.response.*;
import com.volunbridge.aidlink.enums.DriverLicense;
import com.volunbridge.aidlink.enums.Language;
import com.volunbridge.aidlink.enums.ProfessionalLicense;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class RegisterService {

    private record SandboxApiRequest(String vcUid, List<FieldDto> fields) {}

    private final WebClient issuerWebClient;
    private final ObjectMapper objectMapper;
    private final StringRedisTemplate redisTemplate;

    @Value("${spring.application.name}")
    private String appName;
    private String pendingIssuanceKey;

    private final String issuerAccessToken = "e5TeiA669S6jSjkolOj6ssX2RplEEzQs";

    public RegisterService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper, StringRedisTemplate redisTemplate) {
        this.issuerWebClient = webClientBuilder.baseUrl("https://issuer-sandbox.wallet.gov.tw").build();
        this.objectMapper = objectMapper;
        this.redisTemplate = redisTemplate;
    }

    @PostConstruct
    public void init() {
        this.pendingIssuanceKey = appName + ":PENDING_ISSUANCE";
    }

    public SandboxApiResponse createRegistrationVC(RegisterRequest request, String vcUid) {
        // 1. 將強型別的 DTO 轉換為通用的 List<FieldDto>
        List<FieldDto> fields = new ArrayList<>();
        fields.add(new FieldDto("ad_birthday", request.rocBirthday()));
        fields.add(new FieldDto("name", request.name()));
        fields.add(new FieldDto("registered_address", request.registeredAddress()));
        fields.add(new FieldDto("contact_phone", request.contactPhone()));
        fields.add(new FieldDto("blood_type", request.bloodType()));
        fields.add(new FieldDto("id_number", request.nationalIdNo()));
        fields.add(new FieldDto("professional_license", ProfessionalLicense.getNamesByCodes(request.professionalLicense())));
        fields.add(new FieldDto("driver_license", DriverLicense.getNamesByCodes(request.driverLicense())));
        fields.add(new FieldDto("special_skill", request.specialSkill()));
        fields.add(new FieldDto("effort_level", String.valueOf(request.effortLevel())));
        fields.add(new FieldDto("language", Language.getNamesByCodes(request.language())));
        fields.add(new FieldDto("emergency_contact", request.emergencyContact()));
        fields.add(new FieldDto("emergency_contact_phone", request.emergencyContactPhone()));

        // 2. 呼叫通用的發行方法
        SandboxApiResponse response = issueVc(vcUid, fields);

        // 3. 將待辦任務存入 Redis (這部分邏輯只屬於志工註冊流程)
        Optional.ofNullable(response).ifPresent(res -> {
            String transactionId = res.transactionId();
            String contactPhone = request.contactPhone();
            if (transactionId != null && contactPhone != null) {
                redisTemplate.opsForHash().put(pendingIssuanceKey, transactionId, contactPhone);
                System.out.println("已將任務存入 Redis: Key=" + pendingIssuanceKey + ", Field=" + transactionId);
            }
        });

        return response;
    }

    /**
     * 通用的 VC 發行方法
     * @param vcUid 憑證模板 ID
     * @param fields 憑證的欄位資料
     * @return a {@link SandboxApiResponse} object.
     */
    public SandboxApiResponse issueVc(String vcUid, List<FieldDto> fields) {
        SandboxApiRequest sandboxRequest = new SandboxApiRequest(vcUid, fields);

        SandboxApiResponse response = issuerWebClient.post()
                .uri("/api/qrcode/data")
                .header("Access-Token", issuerAccessToken)
                .body(Mono.just(sandboxRequest), SandboxApiRequest.class)
                .retrieve()

                // >>> 修正後的錯誤處理部分 <<<
                .onStatus(
                        // 修正：使用 Lambda 語法 (status -> status.isError())
                        HttpStatusCode::isError,
                        clientResponse -> clientResponse.bodyToMono(SandboxApiErrorResponse.class)
                                .flatMap(errorBody -> {
                                    // 1. 印出您期望的錯誤訊息
                                    System.err.println("API 錯誤碼: " + errorBody.code());
                                    System.err.println("API 錯誤訊息: " + errorBody.message());

                                    // 2. 修正：使用 Mono.error 確保返回類型為 Mono<? extends Throwable>
                                    return Mono.error(new RuntimeException(
                                            "發證失敗, Code: " + errorBody.code() + ", Detail: " + errorBody.message()
                                    ));
                                })
                )
                // >>> 錯誤處理結束 <<<

                .bodyToMono(SandboxApiResponse.class)
                .block();

        return Optional.ofNullable(response)
                .map(this::saveQrCodeToFile)
                .orElseThrow(() -> new RuntimeException("從 Sandbox API 未收到任何回應"));
    }

    public IssuanceStatusDto getIssuanceStatus(String transactionId) {
        return issuerWebClient.get()
                .uri("/api/credential/nonce/{transactionId}", transactionId)
                .header("Access-Token", issuerAccessToken)
                .retrieve()
                .bodyToMono(IssuanceSuccessResponse.class)
                .map(this::transformToIssuanceStatus)
                .onErrorResume(WebClientResponseException.class, ex -> {
                    if (ex.getStatusCode().is4xxClientError()) {
                        return Mono.just(new IssuanceStatusDto("PENDING", null));
                    }
                    return Mono.error(ex);
                })
                .block();
    }

    public UpdateIssuanceStatusResponse updateIssuanceStatus(UpdateIssuanceStatusRequest request) {
        RevocationSuccessResponse response = issuerWebClient.put()
                .uri("/api/credential/{cid}/{action}", request.cid(), request.action())
                .header("Access-Token", issuerAccessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(RevocationSuccessResponse.class)
                .block();
        return new UpdateIssuanceStatusResponse(request.cid(), response.credentialStatus());
    }

    private IssuanceStatusDto transformToIssuanceStatus(IssuanceSuccessResponse response) {
        try {
            String cid = extractCidFromJwt(response.credential());
            return new IssuanceStatusDto("SUCCESS", cid);
        } catch (Exception e) {
            System.err.println("解析 JWT 時發生錯誤: " + e.getMessage());
            return new IssuanceStatusDto("PENDING", null);
        }
    }

    private String extractCidFromJwt(String jwt) throws JsonProcessingException {
        String[] chunks = jwt.split("\\.");
        Base64.Decoder decoder = Base64.getUrlDecoder();
        String payload = new String(decoder.decode(chunks[1]));
        JsonNode payloadNode = objectMapper.readTree(payload);
        String jti = payloadNode.get("jti").asText();
        return jti.substring(jti.lastIndexOf('/') + 1);
    }



    private SandboxApiResponse saveQrCodeToFile(SandboxApiResponse response) {
        try {
            String base64Image = response.qrCode().split(",")[1];
            byte[] imageBytes = Base64.getDecoder().decode(base64Image);
            Path qrCodeDir = Paths.get("qrcodes");
            if (!Files.exists(qrCodeDir)) {
                Files.createDirectories(qrCodeDir);
            }
            Path filePath = qrCodeDir.resolve(response.transactionId() + ".png");
            Files.write(filePath, imageBytes);
            System.out.println("QR Code 已儲存至: " + filePath.toAbsolutePath());
        } catch (IOException | ArrayIndexOutOfBoundsException e) {
            System.err.println("儲存 QR Code 圖片時發生錯誤: " + e.getMessage());
        }
        return response;
    }
}
