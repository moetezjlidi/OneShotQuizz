package m2.agl.quiz.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import m2.agl.quiz.dto.auth.AuthResponseDTO;
import m2.agl.quiz.dto.auth.ChangePasswordRequestDTO;
import m2.agl.quiz.dto.auth.LoginRequestDTO;
import m2.agl.quiz.dto.auth.RegisterRequestDTO;
import m2.agl.quiz.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@RequestBody RegisterRequestDTO request) {
        log.info("[IN] POST /api/auth/register - Username: {}", request.username());
        AuthResponseDTO response = authService.register(request);
        log.info("[OUT] POST /api/auth/register - User registered successfully: {}", request.username());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@RequestBody LoginRequestDTO request) {
        log.info("[IN] POST /api/auth/login - Username: {}", request.username());
        AuthResponseDTO response = authService.login(request);
        log.info("[OUT] POST /api/auth/login - User logged in successfully: {}", request.username());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/change-password")
    public ResponseEntity<AuthResponseDTO> changePassword(@RequestBody ChangePasswordRequestDTO request) {
        log.info("[IN] POST /api/auth/change-password - Username: {}", request.username());
        AuthResponseDTO response = authService.changePassword(request);
        log.info("[OUT] POST /api/auth/change-password - Password changed successfully");
        return ResponseEntity.ok(response);
    }
}
