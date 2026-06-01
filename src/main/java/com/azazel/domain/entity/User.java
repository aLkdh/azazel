package com.azazel.domain.entity;

import com.azazel.domain.enums.Role;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(length = 200)
    private String bio;

    private String profileImageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Role role = Role.USER;

    private LocalDate birthDate;

    @Column(nullable = false)
    @Builder.Default
    private boolean adultVerified = false;

    @Builder.Default
    private boolean active = true;

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Project> projects = new ArrayList<>();

    public void updateProfile(String bio, String profileImageUrl) {
        this.bio = bio;
        this.profileImageUrl = profileImageUrl;
    }

    public void verifyAdult() {
        this.adultVerified = true;
        this.role = Role.ADULT_USER;
    }

    public void deactivate() {
        this.active = false;
    }
}
