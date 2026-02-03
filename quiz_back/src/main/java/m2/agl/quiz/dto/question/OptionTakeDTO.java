package m2.agl.quiz.dto.question;

/**
 * DTO for option display during quiz (without correct answer indicator)
 */
public record OptionTakeDTO(
        Long id,
        String text) {
}
