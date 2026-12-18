package fr._42.transcendence.userservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    @Column(unique = true)
    @Email
    private String email;

    @NotBlank
    @Column(unique = true)
    private String username;

    @Column
    private String password = null;

    @Column
    private String avatarUrl = null;
   
	@Column(nullable = false)
    private boolean twoFactorEnabled = false;

    @Column
    private String twoFactorSecret;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(255) default 'USER'")
    private UserRole role = UserRole.USER;

    @Column(unique = true)
    private Long intra42Id = null;
}
