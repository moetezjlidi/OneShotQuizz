package m2.agl.quiz.service;

import lombok.RequiredArgsConstructor;
import m2.agl.quiz.dto.auth.AuthResponseDTO;
import m2.agl.quiz.dto.auth.ChangePasswordRequestDTO;
import m2.agl.quiz.dto.auth.LoginRequestDTO;
import m2.agl.quiz.dto.auth.RegisterRequestDTO;
import m2.agl.quiz.model.User;
import m2.agl.quiz.repository.UserRepository;
import m2.agl.quiz.security.JwtUtils;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    public AuthResponseDTO register(RegisterRequestDTO request) {
        String username = request.username();
        String password = request.password();
        String confirmPassword = request.confirmPassword();

        verifyUsername(username);
        verifyPassword(password, confirmPassword);

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));

        userRepository.save(user);

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        String token = jwtUtils.generateToken(userDetails);

        return new AuthResponseDTO(token);
    }

    public AuthResponseDTO login(LoginRequestDTO request) {
        String username = request.username();
        String password = request.password();

        if(username == null) {
            throw new RuntimeException("Empty username");
        }
        if(password.isEmpty()) {
            throw new RuntimeException("Empty password");
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            username,
                            password));
        } catch (BadCredentialsException e) {
            throw new RuntimeException("Invalid username or password");
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        String token = jwtUtils.generateToken(userDetails);
        return new AuthResponseDTO(token);
    }

    public AuthResponseDTO changePassword(ChangePasswordRequestDTO request) {
        String username = request.username();
        String password = request.password();
        String confirmPassword = request.confirmPassword();

        verifyPassword(password, confirmPassword);

        Optional<User> optUser = userRepository.findByUsername(username);
        if(optUser.isPresent()) {
            User user = optUser.get();
            if(Objects.equals(user.getPassword(), password)) {
                throw new RuntimeException("It's the same password as before");
            }
            user.setPassword(passwordEncoder.encode(password));
            userRepository.save(user);

            return new AuthResponseDTO("Password changed");
        } else {
            throw new RuntimeException("Unable to find user");
        }
    }


    public void verifyPassword(String password, String confirmPassword) {
        if (password == null) {
            throw new RuntimeException("Empty password");
        }

        String regex = "^(?=.*[A-Z])(?=.*\\d).{6,}$";
        if(!Pattern.matches(regex, password)) {
            throw new RuntimeException("Password should contain 6 caracters with at least 1 caps and 1 number");
        }

        if(!Objects.equals(password, confirmPassword)) {
            throw new RuntimeException("Passwords do not match");
        }
    }

    public void verifyUsername(String username) {
        if (username == null) {
            throw new RuntimeException("Empty username");
        }

        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        String regex = "^[a-zA-Z0-9]+$";
        if(!Pattern.matches(regex, username)) {
            throw new RuntimeException("Username should only contain letters and numbers");
        }
    }

    public User getUserByUsername(String username){
        Optional<User> optUser = userRepository.findByUsername(username);
        return optUser.orElse(null);
    }

}
