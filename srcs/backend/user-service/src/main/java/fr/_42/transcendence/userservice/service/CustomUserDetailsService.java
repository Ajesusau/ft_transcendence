package fr._42.transcendence.userservice.service;
import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService (UserRepository userRepository){
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        User miUsuario = userRepository.findByEmail(email);
        if (miUsuario == null) {
            throw new UsernameNotFoundException("Usuario no encontrado: " + email);
        }

        return org.springframework.security.core.userdetails.User
                .withUsername(miUsuario.getEmail())
                .password(miUsuario.getPassword())
                .authorities("ROLE_USER")
                .build();
    }
}