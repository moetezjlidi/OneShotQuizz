package m2.agl.quiz.mapper;

import m2.agl.quiz.dto.quiz.QuizResponseDTO;
import m2.agl.quiz.model.Quiz;
import org.springframework.stereotype.Component;

@Component
public class QuizMapper {

    public QuizResponseDTO toResponse(Quiz quiz) {
        return new QuizResponseDTO(
                quiz.getId(),
                quiz.getTitle(),
                quiz.getDescription(),
                quiz.getTimeLimitSeconds(),
                quiz.getCategory(),
                quiz.getStatus(),
                quiz.getCreator().getId(),
                quiz.getCreator().getUsername(),
                quiz.getQuestions() != null ? quiz.getQuestions().size() : 0,
                quiz.getUpvoteCount(),
                null,
                quiz.getNbParticipations());
    }

    public QuizResponseDTO toResponse(Quiz quiz, Boolean hasUserAttempted) {
        return new QuizResponseDTO(
                quiz.getId(),
                quiz.getTitle(),
                quiz.getDescription(),
                quiz.getTimeLimitSeconds(),
                quiz.getCategory(),
                quiz.getStatus(),
                quiz.getCreator().getId(),
                quiz.getCreator().getUsername(),
                quiz.getQuestions() != null ? quiz.getQuestions().size() : 0,
                quiz.getUpvoteCount(),
                hasUserAttempted,
                quiz.getNbParticipations());
    }
}
