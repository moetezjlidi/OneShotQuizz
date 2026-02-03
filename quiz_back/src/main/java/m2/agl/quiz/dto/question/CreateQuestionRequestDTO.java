package m2.agl.quiz.dto.question;

import m2.agl.quiz.model.QuestionType;
import java.util.List;

public record CreateQuestionRequestDTO(
        String text,
        QuestionType type,
        List<OptionDTO> options
) {
}
