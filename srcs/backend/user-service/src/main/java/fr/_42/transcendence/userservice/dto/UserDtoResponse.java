 package fr._42.transcendence.userservice.dto;

 import jakarta.validation.constraints.NotBlank;
 import lombok.*;//getter y setter

@Setter
@Getter
public class UserDtoResponse {
	@NotBlank 
	private String	name;
	@NotBlank 
	private String	username;
	@NotBlank 
	private String	email;
	@NotBlank 
	private String	pasword;
}
