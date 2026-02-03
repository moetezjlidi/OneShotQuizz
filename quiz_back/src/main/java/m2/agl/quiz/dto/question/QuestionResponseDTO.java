package m2.agl.quiz.dto.question;

import m2.agl.quiz.model.QuestionType;
import java.util.List;

public record QuestionResponseDTO(
        Long id,
        String text,
        QuestionType type,
        List<OptionResponseDTO> options,
        Integer nbGoodAnswers
) {
}
