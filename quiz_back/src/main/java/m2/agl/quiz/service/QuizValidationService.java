package m2.agl.quiz.service;

import lombok.RequiredArgsConstructor;
import m2.agl.quiz.model.Quiz;
import m2.agl.quiz.model.User;
import m2.agl.quiz.repository.QuizRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class QuizValidationService {

    private final QuizRepository quizRepository;

    public Quiz findQuizOrThrow(Long quizId) {
        return quizRepository.findById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Quiz not found with id: " + quizId));
    }

    public void verifyUserAuthorization(Quiz quiz, User user) {
        if (quiz == null || user == null) {
            throw new IllegalArgumentException("Quiz and User cannot be null");
        }
        if (!quiz.getCreator().getId().equals(user.getId())) {
            throw new SecurityException("You are not authorized to modify this quiz");
        }
    }
}
