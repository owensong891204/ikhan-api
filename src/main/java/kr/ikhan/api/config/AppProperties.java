package kr.ikhan.api.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Admin admin, Storage storage, List<String> corsOrigins) {
    public record Jwt(String secret, long ttlMinutes) {}

    /** 최초 실행 시 만들 관리자 계정 (관리자가 하나도 없을 때만). */
    public record Admin(String email, String password) {}

    public record Storage(String publicBaseUrl) {}
}
