package m2.agl.quiz.dto.quiz;

import m2.agl.quiz.model.CategoryType;

public record CreateQuizRequestDTO(
        String title,
        String description,
        Integer timeLimitSeconds,
        CategoryType category) {
}
