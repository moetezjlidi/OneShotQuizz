package m2.agl.quiz.dto.question;

import m2.agl.quiz.model.QuestionType;

import java.util.List;

/**
 * DTO for question display during quiz (without correct answers)
 */
public record QuestionTakeDTO(
        Long id,
        String text,
        QuestionType type,
        List<OptionTakeDTO> options) {
}
