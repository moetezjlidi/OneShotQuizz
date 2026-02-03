package m2.agl.quiz.dto.quiz;

import java.util.List;

/**
 * DTO for quiz results after submission
 */
public record QuizResultDTO(
        Long quizId,
        String quizTitle,
        Integer totalQuestions,
        Integer correctAnswers,
        Integer incorrectAnswers,
        Double scorePercentage,
        List<QuestionResultDTO> questionResults) {
}
