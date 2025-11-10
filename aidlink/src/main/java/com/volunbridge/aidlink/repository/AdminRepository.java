
package com.volunbridge.aidlink.repository;

import com.volunbridge.aidlink.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {

    // Spring Security 會使用這個方法來根據使用者名稱讀取使用者資料
    Optional<Admin> findByUsername(String username);
}
