package m2.agl.quiz.dto.quiz;

import m2.agl.quiz.dto.question.OptionTakeDTO;

import java.util.List;

/**
 * DTO for individual question result
 */
public record QuestionResultDTO(
        Long questionId,
        String questionText,
        boolean isCorrect,
        List<OptionTakeDTO> options,
        List<Long> selectedOptionIds,
        List<Long> correctOptionIds,
        Long scorePercentage) {
}
