
package com.volunbridge.aidlink.repository;

import com.volunbridge.aidlink.entity.HumanResourceDemand;
import com.volunbridge.aidlink.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface HumanResourceDemandRepository extends JpaRepository<HumanResourceDemand, Long> {
    // Spring Data JPA 會根據方法名稱自動產生查詢
    // 這個方法會轉換成類似 "SELECT * FROM human_resource_demand WHERE status IN (?)"
    List<HumanResourceDemand> findByStatusIn(Collection<TaskStatus> statuses);

    /**
     * 撈取狀態為指定值之一 (OPEN 或 IN_PROGRESS)，
     * 且當前時間介於 start_time 和 end_time 之間的 HumanResourceDemand 列表
     * 邏輯轉換：
     * 1. WHERE status IN (:statuses)
     * 2. AND start_time <= :currentTime
     * 3. AND end_time >= :currentTime
     *
     * @param statuses    狀態集合 (例如：[OPEN, IN_PROGRESS])
     * @param currentTime 當前的系統時間
     * @return 符合條件的 HumanResourceDemand 列表
     */
    List<HumanResourceDemand> findByStatusInAndStartTimeLessThanEqualAndEndTimeGreaterThanEqual(
            Collection<TaskStatus> statuses,
            LocalDateTime currentTime,
            LocalDateTime currentTime2 // 注意：需要傳入兩次當前時間參數
    );

    /**
     * (另一種寫法)
     * 根據主鍵 ID 查找 HumanResourceDemand (如果找不到則返回 null)。
     */
    HumanResourceDemand findByid(Long id);

    @Query("SELECT d.status, COUNT(d.id) FROM HumanResourceDemand d GROUP BY d.status")
    List<Object[]> countDemandsByStatus();

    /**
     * 根據 ID 查找任務，並確保其狀態為指定的狀態之一 (例如 OPEN 或 IN_PROGRESS)。
     *
     * @param id       任務 ID
     * @param statuses 一個包含有效狀態的集合
     * @return 如果找到且狀態符合，則返回 Optional<HumanResourceDemand>，否則返回 Optional.empty()
     */
    Optional<HumanResourceDemand> findByIdAndStatusIn(Long id, Collection<TaskStatus> statuses);

    @Query(value = "SELECT *, " +
            "(6371 * acos(cos(radians(:lat)) * cos(radians(latitude)) * cos(radians(longitude) - radians(:lng)) + sin(radians(:lat)) * sin(radians(latitude)))) AS distance " +
            "FROM human_resource_demand " +
            "WHERE status IN ('OPEN', 'IN_PROGRESS') " +
            "AND start_time <= :now " +
            "AND end_time >= :now " +
            "HAVING distance <= 100 " +
            "ORDER BY distance",
            nativeQuery = true)
    List<HumanResourceDemand> findAllWithinDistance(@Param("lat") double lat,
                                                    @Param("lng") double lng,
                                                    @Param("now") LocalDateTime now);
}
