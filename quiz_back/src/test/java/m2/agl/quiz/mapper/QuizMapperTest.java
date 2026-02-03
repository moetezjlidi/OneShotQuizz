package m2.agl.quiz.mapper;

import m2.agl.quiz.dto.quiz.QuizResponseDTO;
import m2.agl.quiz.model.CategoryType;
import m2.agl.quiz.model.Quiz;
import m2.agl.quiz.model.QuizStatus;
import m2.agl.quiz.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class QuizMapperTest {

    private QuizMapper quizMapper;

    @BeforeEach
    void setUp() {
        quizMapper = new QuizMapper();
    }

    @Test
    void shouldMapQuizToResponseDTO() {
        // Given
        User creator = new User();
        creator.setId(1L);
        creator.setUsername("testuser");

        Quiz quiz = new Quiz();
        quiz.setId(10L);
        quiz.setTitle("Test Quiz");
        quiz.setDescription("Test Description");
        quiz.setTimeLimitSeconds(300);
        quiz.setCategory(CategoryType.SCIENCE);
        quiz.setStatus(QuizStatus.DRAFT);
        quiz.setCreator(creator);
        quiz.setQuestions(new ArrayList<>());

        // When
        QuizResponseDTO response = quizMapper.toResponse(quiz);

        // Then
        assertNotNull(response);
        assertEquals(10L, response.id());
        assertEquals("Test Quiz", response.title());
        assertEquals("Test Description", response.description());
        assertEquals(300, response.timeLimitSeconds());
        assertEquals(CategoryType.SCIENCE, response.category());
        assertEquals(QuizStatus.DRAFT, response.status());
        assertEquals(1L, response.creatorId());
        assertEquals("testuser", response.creatorUsername());
        assertEquals(0, response.questionCount());
    }

    @Test
    void shouldMapQuizWithNullQuestionsToResponseDTO() {
        // Given
        User creator = new User();
        creator.setId(2L);
        creator.setUsername("anotheruser");

        Quiz quiz = new Quiz();
        quiz.setId(20L);
        quiz.setTitle("Quiz Without Questions");
        quiz.setDescription(null);
        quiz.setTimeLimitSeconds(null);
        quiz.setCategory(CategoryType.HISTORY);
        quiz.setStatus(QuizStatus.PUBLISHED);
        quiz.setCreator(creator);
        quiz.setQuestions(null);

        // When
        QuizResponseDTO response = quizMapper.toResponse(quiz);

        // Then
        assertNotNull(response);
        assertEquals(20L, response.id());
        assertEquals("Quiz Without Questions", response.title());
        assertNull(response.description());
        assertNull(response.timeLimitSeconds());
        assertEquals(CategoryType.HISTORY, response.category());
        assertEquals(QuizStatus.PUBLISHED, response.status());
        assertEquals(2L, response.creatorId());
        assertEquals("anotheruser", response.creatorUsername());
        assertEquals(0, response.questionCount());
    }
}
