
package com.volunbridge.aidlink.repository;

import com.volunbridge.aidlink.entity.BaseProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BaseProfileRepository extends JpaRepository<BaseProfile, Long> {
    // Spring Data JPA 會自動提供所有基本的 CRUD (Create, Read, Update, Delete) 方法
    // 例如 save(), findById(), findAll(), deleteById() 等
    // 未來如果需要特殊的查詢，例如 "透過 cid 尋找使用者"，可以在這裡定義方法
    // 例如: Optional<BaseProfile> findByCid(String cid);
    Optional<BaseProfile> findByContactPhone(String contactPhone);
}
