package com.volunbridge.aidlink.service.impl;

import com.volunbridge.aidlink.entity.Admin;
import com.volunbridge.aidlink.entity.Worker;
import com.volunbridge.aidlink.repository.AdminRepository;
import com.volunbridge.aidlink.repository.WorkerRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final AdminRepository adminRepository;
    private final WorkerRepository workerRepository;

    public UserDetailsServiceImpl(AdminRepository adminRepository, WorkerRepository workerRepository) {
        this.adminRepository = adminRepository;
        this.workerRepository = workerRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. 先嘗試尋找 Admin
        Optional<Admin> adminOptional = adminRepository.findByUsername(username);
        if (adminOptional.isPresent()) {
            Admin admin = adminOptional.get();
            return User.builder()
                    .username(admin.getUsername())
                    .password(admin.getPassword())
                    .authorities(admin.getRole())
                    .build();
        }

        // 2. 如果找不到 Admin，再嘗試尋找 Worker (使用 contactPhone 作為 username)
        Optional<Worker> workerOptional = workerRepository.findByContactPhone(username);
        if (workerOptional.isPresent()) {
            Worker worker = workerOptional.get();
            return User.builder()
                    .username(worker.getContactPhone())
                    .password("") // Worker 是無密碼登入
                    .authorities("ROLE_WORKER")
                    .build();
        }

        // 3. 如果都找不到，拋出異常
        throw new UsernameNotFoundException("找不到使用者: " + username);
    }
}