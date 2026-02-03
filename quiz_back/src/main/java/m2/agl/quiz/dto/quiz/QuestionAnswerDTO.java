package m2.agl.quiz.dto.quiz;

import java.util.List;

/**
 * DTO for a single question answer
 */
public record QuestionAnswerDTO(
        Long questionId,
        List<Long> selectedOptionIds) {
}
