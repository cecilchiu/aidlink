
package com.volunbridge.aidlink.repository;

import com.volunbridge.aidlink.entity.VerifiedUserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VerifiedUserProfileRepository extends JpaRepository<VerifiedUserProfile, Long> {

    Optional<VerifiedUserProfile> findByContactPhone(String contactPhone);
    Optional<VerifiedUserProfile> findById(Long id);
}
