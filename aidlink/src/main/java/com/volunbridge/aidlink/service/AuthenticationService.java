
package com.volunbridge.aidlink.service;

import com.volunbridge.aidlink.config.JwtTokenProvider;
import com.volunbridge.aidlink.dto.response.LoginStatusResponse;
import com.volunbridge.aidlink.dto.PollingResponseDto;
import com.volunbridge.aidlink.dto.UserDto;
import com.volunbridge.aidlink.dto.VerifiedUserDataDto;
import com.volunbridge.aidlink.entity.Worker;
import com.volunbridge.aidlink.exception.WorkerStatusException;
import com.volunbridge.aidlink.repository.WorkerRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {

    private final VerificationService verificationService;
    private final WorkerRepository workerRepository;
    private final JwtTokenProvider tokenProvider;

    public AuthenticationService(VerificationService verificationService, WorkerRepository workerRepository, JwtTokenProvider tokenProvider) {
        this.verificationService = verificationService;
        this.workerRepository = workerRepository;
        this.tokenProvider = tokenProvider;
    }

    /**
     * 根據 VP 驗證的 transactionId，嘗試為 Worker 登入並產生 JWT
     *
     * @param transactionId a {@link java.lang.String} object.
     * @return a {@link LoginStatusResponse} object.
     */
    public LoginStatusResponse loginWithVp(String transactionId, HttpServletRequest request) {
        // 1. 取得 VP 的驗證結果
        PollingResponseDto pollingResponse = verificationService.getVerificationResult(transactionId, false, false,false, request);

        // 2. 如果還在等待，回傳 PENDING 狀態
        if (!"SUCCESS".equals(pollingResponse.status()) || pollingResponse.data() == null) {
            return new LoginStatusResponse("PENDING", null, null, "PENDING");
        }

        // 3. 從 VP 結果中解析出 workerId (這裡我們用 contactPhone 作為唯一鍵)
        VerifiedUserDataDto vpData = pollingResponse.data();
        String contactPhone = vpData.contactPhone();

        // 4. 用 phone 去資料庫中查詢 Worker
        Worker worker = workerRepository.findByContactPhone(contactPhone)
                .orElseThrow(() -> new RuntimeException("根據 VP 中的電話號碼找不到對應的 Worker"));

        // 5. 檢查 Worker 狀態是否為 ACTIVE
        if (!"ACTIVE".equals(worker.getStatus())) {
            throw new WorkerStatusException("此 Worker 帳號尚未被啟用或已被停用");
        }

        // 6. 身份確認，手動建立一個 Authentication 物件
        UserDetails userDetails = User.builder()
                .username(worker.getContactPhone()) // 在 Token 中，我們用電話當作 subject
                .password("") // 無密碼登入，密碼為空
                .authorities("ROLE_WORKER")
                .build();

        Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

        // 7. 產生 JWT Token
        String token = tokenProvider.createToken(authentication);

        // 8. 建立 UserDto
        UserDto userDto = new UserDto(worker.getName(), "ROLE_WORKER"); // Worker 的角色固定為 ROLE_WORKER

        // 9. 回傳 LoginStatusResponse
        return new LoginStatusResponse("SUCCESS", token, userDto, "SUCCESS");
    }

}
