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
    private long id;

    @NotBlank
    private String name;

    @Column(unique = true)
    @Email
    private String email;

    @NotBlank
    private String username;

    @NotBlank
    private String password;

	private String avatarRoute;
   
	@Column(nullable = false)
    private boolean twoFactorEnabled = false;

    @Column
    private String twoFactorSecret;
}
