package m2.agl.quiz.dto.quiz;

import m2.agl.quiz.dto.question.QuestionTakeDTO;
import m2.agl.quiz.model.CategoryType;

import java.util.List;

/**
 * DTO for taking a quiz (excludes correct answers)
 */
public record QuizTakeDTO(
        Long id,
        String title,
        String description,
        Integer timeLimitSeconds,
        CategoryType category,
        List<QuestionTakeDTO> questions,
        Integer totalQuestions) {
}
