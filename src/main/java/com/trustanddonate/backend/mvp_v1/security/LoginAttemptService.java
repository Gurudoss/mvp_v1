package com.trustanddonate.backend.mvp_v1.security;

import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 6;

    private final UserRepository userRepo;

    public LoginAttemptService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public void loginFailed(User user) {
        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);

        if (attempts >= MAX_ATTEMPTS) {
            user.setAccountLocked(true);
            user.setLockUntil(LocalDateTime.now().plusMinutes(15));
        }

        userRepo.save(user);
        applyDelay(attempts);
    }

    public void loginSucceeded(User user) {
        user.setFailedLoginAttempts(0);
        user.setAccountLocked(false);
        user.setLockUntil(null);
        userRepo.save(user);
    }

    public boolean isLocked(User user) {
        if (!user.isAccountLocked()) return false;

        if (user.getLockUntil().isBefore(LocalDateTime.now())) {
            unlock(user);
            return false;
        }
        return true;
    }

    private void unlock(User user) {
        user.setAccountLocked(false);
        user.setFailedLoginAttempts(0);
        user.setLockUntil(null);
        userRepo.save(user);
    }

    private void applyDelay(int attempts) {
        try {
            if (attempts >= 4) Thread.sleep(3000);
            else Thread.sleep(1000);
        } catch (InterruptedException ignored) {}
    }
}
