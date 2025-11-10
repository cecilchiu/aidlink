package com.volunbridge.aidlink.service;
import com.volunbridge.aidlink.dto.IssuanceStatusDto;
import com.volunbridge.aidlink.entity.BaseProfile;
import com.volunbridge.aidlink.entity.Worker;
import com.volunbridge.aidlink.repository.BaseProfileRepository;
import com.volunbridge.aidlink.repository.WorkerRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class IssuanceTrackingService {

    private final StringRedisTemplate redisTemplate;
    private final RegisterService registerService;
    private final WorkerRepository workerRepository;
    private final BaseProfileRepository baseProfileRepository;

    @Value("${spring.application.name}")
    private String appName;
    private String pendingIssuanceKey; // 追蹤「志工證」發行
    private String pendingWorkerVcKey; // 追蹤「工作人員證」發行

    public IssuanceTrackingService(StringRedisTemplate redisTemplate, RegisterService registerService, WorkerRepository workerRepository, BaseProfileRepository baseProfileRepository) {
        this.redisTemplate = redisTemplate;
        this.registerService = registerService;
        this.workerRepository = workerRepository;
        this.baseProfileRepository = baseProfileRepository;
    }

    @PostConstruct
    public void init() {
        this.pendingIssuanceKey = appName + ":PENDING_ISSUANCE";
        this.pendingWorkerVcKey = appName + ":PENDING_WORKER_VC";
    }

    /**
     * 定時任務：追蹤「志工證」的發行狀態 (我們最早建立的流程)
     */
    @Scheduled(fixedRate = 10000)
    @Transactional
    public void trackVolunteerVcIssuances() {
        System.out.println("【定時任務-志工證】開始執行... ");
        Map<Object, Object> pendingTasks = redisTemplate.opsForHash().entries(pendingIssuanceKey);

        if (pendingTasks.isEmpty()) {
            System.out.println("【定時任務-志工證】沒有待處理的任務。");
            return;
        }

        System.out.println("【定時任務-志工證】發現 " + pendingTasks.size() + " 個待處理的任務。");

        for (Map.Entry<Object, Object> entry : pendingTasks.entrySet()) {
            String transactionId = (String) entry.getKey();
            System.out.println("【定時任務-志工證】正在處理 Transaction ID: " + transactionId);

            IssuanceStatusDto statusDto = registerService.getIssuanceStatus(transactionId);

            if ("SUCCESS".equals(statusDto.status())) {
                System.out.println("【定時任務-志工證】成功取得 CID: " + statusDto.cid() + " (Transaction ID: " + transactionId + ")");
                baseProfileRepository.save(new BaseProfile(statusDto.cid(), (String) entry.getValue()));
                redisTemplate.opsForHash().delete(pendingIssuanceKey, transactionId);
                System.out.println("【定時任務-志工證】已從 Redis 移除任務: " + transactionId);
            } else {
                System.out.println("【定時任務-志工證】Transaction ID: " + transactionId + " 狀態仍為 PENDING。");
            }
        }
        System.out.println("【定時任務-志工證】執行完畢。");
    }

    /**
     * 新增的定時任務：追蹤「工作人員證」的發行狀態
     */
    @Scheduled(fixedRate = 10000, initialDelay = 5000) // 延遲1分鐘啟動，避免和上一個任務同時跑
    @Transactional
    public void trackWorkerVcIssuances() {
        System.out.println("【定時任務-工作人員證】開始執行... ");
        Map<Object, Object> pendingTasks = redisTemplate.opsForHash().entries(pendingWorkerVcKey);

        if (pendingTasks.isEmpty()) {
            System.out.println("【定時任務-工作人員證】沒有待處理的任務。");
            return;
        }

        System.out.println("【定時任務-工作人員證】發現 " + pendingTasks.size() + " 個待處理的任務。");

        for (Map.Entry<Object, Object> entry : pendingTasks.entrySet()) {
            String transactionId = (String) entry.getKey();
            Long workerId = Long.parseLong((String) entry.getValue());

            System.out.println("【定時任務-工作人員證】正在處理 Transaction ID: " + transactionId);
            IssuanceStatusDto statusDto = registerService.getIssuanceStatus(transactionId);

            if ("SUCCESS".equals(statusDto.status())) {
                String cid = statusDto.cid();
                System.out.println("【定時任務-工作人員證】成功取得 CID: " + cid);

                // 更新 Worker 紀錄
                workerRepository.findById(workerId).ifPresent(worker -> {
                    worker.setWorkerVcCid(cid);
                    worker.setStatus("ACTIVE"); // 狀態更新為「啟用」
                    workerRepository.save(worker);
                    System.out.println("【定時任務-工作人員證】已更新 Worker (ID: " + workerId + ") 的 CID 和狀態。");

                    // TODO: 呼叫簡訊模組，通知 Worker 帳號已啟用
                    System.out.println("【定時任務-工作人員證】模擬發送簡訊至：" + worker.getContactPhone());
                });

                redisTemplate.opsForHash().delete(pendingWorkerVcKey, transactionId);
                System.out.println("【定時任務-工作人員證】已從 Redis 移除任務: " + transactionId);
            }
        }
        System.out.println("【定時任務-工作人員證】執行完畢。");
    }


}
