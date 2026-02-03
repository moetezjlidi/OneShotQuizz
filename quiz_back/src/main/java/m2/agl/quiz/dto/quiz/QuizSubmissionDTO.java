package m2.agl.quiz.dto.quiz;

import java.util.List;

/**
 * DTO for submitting quiz answers
 */
public record QuizSubmissionDTO(
        Long quizId,
        List<QuestionAnswerDTO> answers) {
}
