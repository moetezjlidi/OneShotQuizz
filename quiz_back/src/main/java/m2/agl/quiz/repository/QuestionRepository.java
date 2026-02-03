package m2.agl.quiz.repository;

import m2.agl.quiz.model.Question;
import m2.agl.quiz.model.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByQuizOrderByIdAsc(Quiz quiz);
}
