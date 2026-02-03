package m2.agl.quiz.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import m2.agl.quiz.model.Quiz;
import m2.agl.quiz.model.QuizVote;
import m2.agl.quiz.model.User;
import m2.agl.quiz.repository.QuizRepository;
import m2.agl.quiz.repository.QuizVoteRepository;

@Service
@RequiredArgsConstructor
public class QuizVoteService {

    private final QuizVoteRepository quizVoteRepository;
    private final QuizRepository quizRepository;

    @Transactional
    public boolean toggleUpvote(Long quizId, User user) {
        Quiz quiz = quizRepository.findById(quizId)
            .orElseThrow(() -> new IllegalArgumentException("Quiz not found"));
        
        Optional<QuizVote> existingVote = quizVoteRepository.findByUserIdAndQuizId(user.getId(), quizId);
        
        if (existingVote.isPresent()) {
            quizVoteRepository.delete(existingVote.get());
            quiz.setUpvoteCount(quiz.getUpvoteCount() - 1);
            quizRepository.save(quiz);
            return false;
        } else {
            QuizVote vote = new QuizVote();
            vote.setUser(user);
            vote.setQuiz(quiz);
            quizVoteRepository.save(vote);
            quiz.setUpvoteCount(quiz.getUpvoteCount() + 1);
            quizRepository.save(quiz);
            return true; 
        }
    }
    
    public boolean hasUserVoted(Long quizId, Long userId) {
        return quizVoteRepository.existsByUserIdAndQuizId(userId, quizId);
    }
    
}
