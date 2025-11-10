
package com.volunbridge.aidlink.service;

import com.volunbridge.aidlink.dto.FieldDto;
import com.volunbridge.aidlink.dto.PollingResponseDto;
import com.volunbridge.aidlink.dto.Request.UpdateIssuanceStatusRequest;
import com.volunbridge.aidlink.dto.VerifiedUserDataDto;
import com.volunbridge.aidlink.dto.WorkerDto;
import com.volunbridge.aidlink.dto.response.*;
import com.volunbridge.aidlink.entity.Worker;
import com.volunbridge.aidlink.repository.WorkerRepository;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class WorkerService {

    private final VerificationService verificationService;
    private final RegisterService registerService;
    private final WorkerRepository workerRepository;
    private final StringRedisTemplate redisTemplate;

    @Value("${vp-templates.worker-enrollment-verification}")
    private String workerEnrollmentRef;

    @Value("${vc-templates.worker-card}")
    private String workerCardVcUid;

    @Value("${spring.application.name}")
    private String appName;
    private String pendingWorkerVcKey;

    public WorkerService(VerificationService verificationService, RegisterService registerService, WorkerRepository workerRepository, StringRedisTemplate redisTemplate) {
        this.verificationService = verificationService;
        this.registerService = registerService;
        this.workerRepository = workerRepository;
        this.redisTemplate = redisTemplate;
    }

    @PostConstruct
    public void init() {
        this.pendingWorkerVcKey = appName + ":PENDING_WORKER_VC";
    }

    @Transactional
    public IssueVcResponse issueWorkerVc(Long workerId) {
        // 1. 找出需要被發證的 Worker
        Worker worker = workerRepository.findById(workerId)
                .orElseThrow(() -> new EntityNotFoundException("找不到 ID 為 " + workerId + " 的工作人員"));

        // 2. 準備發行「工作人員證 VC」所需的欄位
        List<FieldDto> workerVcFields = new ArrayList<>();
        workerVcFields.add(new FieldDto("name", worker.getName()));
        workerVcFields.add(new FieldDto("worker_id", worker.getWorkerId()));
        workerVcFields.add(new FieldDto("ROLE", "ROLE_WORKER"));
        workerVcFields.add(new FieldDto("contact_phone", worker.getContactPhone()));

        // 3. 呼叫通用的發行服務
        SandboxApiResponse issuanceResponse = registerService.issueVc(workerCardVcUid, workerVcFields);

        // 4. 更新 Worker 紀錄
        worker.setWorkerVcTransactionId(issuanceResponse.transactionId());
        worker.setStatus("PENDING_VC_ISSUANCE");
        workerRepository.save(worker);

        // 5. 將發行任務存入 Redis，以便定時任務追蹤 (Value 存 workerId，方便查找)
        redisTemplate.opsForHash().put(pendingWorkerVcKey, issuanceResponse.transactionId(), worker.getId().toString());
        System.out.println("已將 Worker VC 發行任務存入 Redis: Key=" + pendingWorkerVcKey + ", Field=" + issuanceResponse.transactionId());

        // 6. 回傳 QR Code 等資訊給前端
        return new IssueVcResponse(issuanceResponse.transactionId(), issuanceResponse.qrCode(), issuanceResponse.deepLink());
    }

    public EnrollmentRequestResponse initiateEnrollment() {
        VerificationSandboxResponse response = verificationService.getVerificationQRCode(workerEnrollmentRef);
        return new EnrollmentRequestResponse(response.transactionId(), response.qrCodeImage(), response.authUri());
    }

    @Transactional
    public EnrollmentStatusResponse getEnrollmentStatusAndCreateWorker(String transactionId, HttpServletRequest request) {
        PollingResponseDto pollingResponse = verificationService.getVerificationResult(transactionId, false, false,false, request);
        if (!"SUCCESS".equals(pollingResponse.status()) || pollingResponse.data() == null) {
            return new EnrollmentStatusResponse("PENDING", null);
        }
        VerifiedUserDataDto volunteerData = pollingResponse.data();
        if (workerRepository.existsByContactPhone(volunteerData.contactPhone())) {
            throw new IllegalStateException("電話號碼 " + volunteerData.contactPhone() + " 的工作人員已存在。");
        }
        Worker newWorker = new Worker();
        newWorker.setName(volunteerData.name());
        newWorker.setContactPhone(volunteerData.contactPhone());
        newWorker.setStatus("ENROLLED");
        Worker savedWorker = workerRepository.save(newWorker);
        return new EnrollmentStatusResponse("SUCCESS", savedWorker);
    }

    public Page<WorkerDto> getAllWorkers(int page, int size, String searchKeyword) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Worker> workersPage;

        if (searchKeyword != null && !searchKeyword.trim().isEmpty()) {
            workersPage = workerRepository.findByNameContainingIgnoreCaseOrContactPhoneContainingIgnoreCase(searchKeyword, searchKeyword, pageable);
        } else {
            workersPage = workerRepository.findAll(pageable);
        }

        return workersPage.map(this::convertToWorkerDto);
    }

    private WorkerDto convertToWorkerDto(Worker worker) {
        return new WorkerDto(
                worker.getId(),
                worker.getName(),
                worker.getContactPhone(),
                worker.getStatus(),
                worker.getCreatedAt(),
                worker.getUpdatedAt()
        );
    }

    @Transactional
    public void updateWorkerStatus(Long workerId, String newStatus) {
        Worker worker = workerRepository.findById(workerId)
                .orElseThrow(() -> new EntityNotFoundException("找不到 ID 為 " + workerId + " 的工作人員"));

        // Validate newStatus
        if (!"ACTIVE".equals(newStatus) && !"INACTIVE".equals(newStatus)) {
            throw new IllegalArgumentException("無效的工作人員狀態: " + newStatus + "。狀態必須是 'ACTIVE' 或 'INACTIVE'。");
        }

        worker.setStatus(newStatus);
        workerRepository.save(worker);
    }

    @Transactional
    public void deleteWorker(Long workerId) {
        Worker worker = workerRepository.findById(workerId)
                .orElseThrow(() -> new EntityNotFoundException("找不到 ID 為 " + workerId + " 的工作人員"));

        // Revoke VC if workerVcCid exists
        if (worker.getWorkerVcCid() != null && !worker.getWorkerVcCid().isEmpty()) {
            try {
                UpdateIssuanceStatusRequest revokeRequest = new UpdateIssuanceStatusRequest(worker.getWorkerVcCid(), "revocation");
                registerService.updateIssuanceStatus(revokeRequest);
                // Optionally, handle the response from updateIssuanceStatus if needed
            } catch (Exception e) {
                // Log the error but proceed with worker deletion, or rethrow if VC revocation is critical
                System.err.println("撤銷工作人員 VC 失敗 (CID: " + worker.getWorkerVcCid() + "): " + e.getMessage());
                // Depending on business logic, you might want to throw an exception here
                // throw new RuntimeException("撤銷工作人員 VC 失敗", e);
            }
        }

        workerRepository.delete(worker);
    }
}
