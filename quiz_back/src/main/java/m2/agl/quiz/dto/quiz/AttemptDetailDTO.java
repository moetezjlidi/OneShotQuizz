package m2.agl.quiz.dto.quiz;

import java.time.LocalDateTime;
import java.util.List;

public record AttemptDetailDTO(
        Long id,
        Long quizId,
        String quizTitle,
        Long userId,
        String username,
        LocalDateTime startedAt,
        LocalDateTime completedAt,
        double score,
        int totalQuestions,
        int correctAnswers,
        int incorrectAnswers,
        double scorePercentage,
        List<QuestionResultDTO> questionResults
) {
}
