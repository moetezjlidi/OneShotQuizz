package m2.agl.quiz.repository;

import m2.agl.quiz.model.CategoryType;
import m2.agl.quiz.model.Quiz;
import m2.agl.quiz.model.QuizStatus;
import m2.agl.quiz.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    Page<Quiz> findByCreatorOrderByIdDesc(User creator, Pageable pageable);

    Page<Quiz> findByCategoryAndStatusOrderByUpvoteCountDesc(CategoryType category, QuizStatus quizStatus, Pageable pageable);

    Page<Quiz> findByStatusOrderByUpvoteCountDesc(QuizStatus status, Pageable pageable);

}
