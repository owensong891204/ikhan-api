package kr.ikhan.api.auth;

import kr.ikhan.api.config.AppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** 관리자가 한 명도 없으면 환경변수(ADMIN_EMAIL / ADMIN_PASSWORD)로 첫 계정을 만든다. */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminSeeder implements ApplicationRunner {
    private final AdminUserRepository users;
    private final PasswordEncoder encoder;
    private final AppProperties props;

    @Override
    public void run(ApplicationArguments args) {
        var admin = props.admin();
        if (users.count() > 0 || admin == null || isBlank(admin.email()) || isBlank(admin.password())) {
            return;
        }
        AdminUser u = new AdminUser();
        u.setEmail(admin.email());
        u.setPasswordHash(encoder.encode(admin.password()));
        u.setName("Owner");
        u.setRole("OWNER");
        users.save(u);
        log.info("Created initial admin user {}", admin.email());
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
