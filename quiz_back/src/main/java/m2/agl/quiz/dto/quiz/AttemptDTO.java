package m2.agl.quiz.dto.quiz;

import java.time.LocalDateTime;

public record AttemptDTO(
        Long id,
        Long quizId,
        String quizTitle,
        Long userId,
        String username,
        LocalDateTime startedAt,
        LocalDateTime completedAt,
        double score,
        int totalQuestions,
        int correctAnswers
) {
}
