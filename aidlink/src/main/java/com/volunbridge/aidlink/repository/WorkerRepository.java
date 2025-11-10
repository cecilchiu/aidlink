
package com.volunbridge.aidlink.repository;

import com.volunbridge.aidlink.entity.Worker;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WorkerRepository extends JpaRepository<Worker, Long> {
    boolean existsByContactPhone(String contactPhone);

    Optional<Worker> findByContactPhone(String contactPhone);

    Page<Worker> findByNameContainingIgnoreCaseOrContactPhoneContainingIgnoreCase(String name, String contactPhone, Pageable pageable);
}
