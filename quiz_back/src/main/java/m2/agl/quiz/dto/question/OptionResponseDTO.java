package m2.agl.quiz.dto.question;

public record OptionResponseDTO(
        Long id,
        String text,
        boolean isCorrect
) {
}
