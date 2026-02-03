package m2.agl.quiz.repository;

import m2.agl.quiz.model.Attempt;
import m2.agl.quiz.model.Quiz;
import m2.agl.quiz.model.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;

@Repository
public interface AttemptRepository extends JpaRepository<Attempt, Long> {
    Optional<Attempt> findByUserIdAndQuizId(Long userId, Long quizId);

    Page<Attempt> findByUserIdOrderByCompletedAtDesc(Long userId,Pageable pageable);

    Page<Attempt> findByQuizIdOrderByCompletedAtDesc(Long quizId,Pageable pageable);

    boolean existsByUserIdAndQuizId(Long userId, Long quizId);

    boolean existsByQuizAndUser(Quiz quiz, User user);
}
