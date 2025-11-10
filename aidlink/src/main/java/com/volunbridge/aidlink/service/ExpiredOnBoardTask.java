package com.volunbridge.aidlink.service;

import com.volunbridge.aidlink.entity.VolunteerTaskParticipation;
import com.volunbridge.aidlink.enums.RecordStatus;
import com.volunbridge.aidlink.repository.VolunteerTaskParticipationRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ExpiredOnBoardTask {

    private final VolunteerTaskParticipationRepository volunteerTaskParticipationRepository;

    public ExpiredOnBoardTask(VolunteerTaskParticipationRepository volunteerTaskParticipationRepository) {
        this.volunteerTaskParticipationRepository = volunteerTaskParticipationRepository;
    }

    /**
     * 每天凌晨 12:05 執行。
     * 這個排程會尋找 24 小時前建立且狀態仍為 ON_BOARD 的任務參與紀錄，
     * 並將它們的狀態更新為 OFF_BOARD。
     */

    @EventListener(ApplicationReadyEvent.class)
    public void runOnceOnStartup() {
        System.out.println("應用啟動時立即執行一次任務");
        processExpiredOnBoardTasks();
    }

    @Scheduled(cron = "0 5 0 * * ?")
    @Transactional
    public void processExpiredOnBoardTasks() {
        System.out.println("開始執行過期 ON_BOARD 任務排程...");

        LocalDateTime twentyFourHoursAgo = LocalDateTime.now().minusHours(24);

        List<VolunteerTaskParticipation> expiredTasks = volunteerTaskParticipationRepository.findByStatusAndCreatedAtBefore(
                RecordStatus.ON_BOARD,
                twentyFourHoursAgo
        );

        if (expiredTasks.isEmpty()) {
            System.out.println("沒有找到需要處理的過期任務。");
            return;
        }

        System.out.println("找到 " + expiredTasks.size() + " 筆過期任務，準備更新狀態...");

        for (VolunteerTaskParticipation task : expiredTasks) {
            task.setStatus(RecordStatus.OFF_BOARD_SYSTEM);
            task.setEndAt(LocalDateTime.now());
        }

        volunteerTaskParticipationRepository.saveAll(expiredTasks);

        System.out.println("所有過期任務狀態已更新完畢。");
    }
}
