package m2.agl.quiz.dto.quiz;

import m2.agl.quiz.model.CategoryType;
import m2.agl.quiz.model.QuizStatus;

public record QuizResponseDTO(
        Long id,
        String title,
        String description,
        Integer timeLimitSeconds,
        CategoryType category,
        QuizStatus status,
        Long creatorId,
        String creatorUsername,
        Integer questionCount,
        Integer upvoteCount,
        Boolean hasUserAttempted,
        Integer nbParticipation) {
}
