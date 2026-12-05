package kr.ikhan.api.auth;

import jakarta.persistence.*;
import kr.ikhan.api.common.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "admin_users")
public class AdminUser extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    private String name;

    /** OWNER / STAFF */
    @Column(nullable = false, length = 20)
    private String role = "STAFF";
}
