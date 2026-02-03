package m2.agl.quiz.dto.auth;

public record ChangePasswordRequestDTO(String username, String password, String confirmPassword) {
}
