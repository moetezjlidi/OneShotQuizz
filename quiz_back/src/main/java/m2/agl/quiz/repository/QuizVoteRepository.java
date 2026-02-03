package m2.agl.quiz.repository;

import m2.agl.quiz.model.QuizVote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface QuizVoteRepository extends JpaRepository<QuizVote, Long> {
    
    Optional<QuizVote> findByUserIdAndQuizId(Long userId, Long quizId);
    
    boolean existsByUserIdAndQuizId(Long userId, Long quizId);
    
    void deleteByUserIdAndQuizId(Long userId, Long quizId);
    
    long countByQuizId(Long quizId);
}
