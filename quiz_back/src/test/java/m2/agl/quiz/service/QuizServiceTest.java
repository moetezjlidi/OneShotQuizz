package m2.agl.quiz.service;

import m2.agl.quiz.dto.quiz.CreateQuizRequestDTO;
import m2.agl.quiz.dto.quiz.QuizResponseDTO;
import m2.agl.quiz.mapper.QuizMapper;
import m2.agl.quiz.model.CategoryType;
import m2.agl.quiz.model.Quiz;
import m2.agl.quiz.model.QuizStatus;
import m2.agl.quiz.model.User;
import m2.agl.quiz.repository.QuizRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    @Mock
    private QuizRepository quizRepository;

    @Mock
    private QuizMapper quizMapper;

    @InjectMocks
    private QuizService quizService;

    private User testUser;
    private CreateQuizRequestDTO createRequest;
    private Quiz savedQuiz;
    private QuizResponseDTO expectedResponse;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");

        createRequest = new CreateQuizRequestDTO(
                "Test Quiz",
                "Test Description",
                300,
                CategoryType.SCIENCE);

        savedQuiz = new Quiz();
        savedQuiz.setId(10L);
        savedQuiz.setTitle("Test Quiz");
        savedQuiz.setDescription("Test Description");
        savedQuiz.setTimeLimitSeconds(300);
        savedQuiz.setCategory(CategoryType.SCIENCE);
        savedQuiz.setStatus(QuizStatus.DRAFT);
        savedQuiz.setCreator(testUser);

        expectedResponse = new QuizResponseDTO(
                10L,
                "Test Quiz",
                "Test Description",
                300,
                CategoryType.SCIENCE,
                QuizStatus.DRAFT,
                1L,
                "testuser",
                0,
                0, null,
                0);
    }

    @Test
    void shouldCreateQuizSuccessfully() {
        when(quizRepository.save(any(Quiz.class))).thenReturn(savedQuiz);
        when(quizMapper.toResponse(savedQuiz)).thenReturn(expectedResponse);

        QuizResponseDTO result = quizService.createQuiz(createRequest, testUser);

        assertNotNull(result);
        assertEquals(expectedResponse.id(), result.id());
        assertEquals(expectedResponse.title(), result.title());
        assertEquals(expectedResponse.description(), result.description());
        assertEquals(expectedResponse.status(), result.status());

        verify(quizRepository, times(1)).save(any(Quiz.class));
        verify(quizMapper, times(1)).toResponse(savedQuiz);
    }

    @Test
    void shouldSetQuizStatusToDraftWhenCreating() {
        ArgumentCaptor<Quiz> quizCaptor = ArgumentCaptor.forClass(Quiz.class);
        when(quizRepository.save(any(Quiz.class))).thenReturn(savedQuiz);
        when(quizMapper.toResponse(any(Quiz.class))).thenReturn(expectedResponse);

        quizService.createQuiz(createRequest, testUser);

        verify(quizRepository).save(quizCaptor.capture());
        Quiz capturedQuiz = quizCaptor.getValue();
        assertEquals(QuizStatus.DRAFT, capturedQuiz.getStatus());
    }

    @Test
    void shouldAssignCreatorToQuiz() {
        ArgumentCaptor<Quiz> quizCaptor = ArgumentCaptor.forClass(Quiz.class);
        when(quizRepository.save(any(Quiz.class))).thenReturn(savedQuiz);
        when(quizMapper.toResponse(any(Quiz.class))).thenReturn(expectedResponse);

        quizService.createQuiz(createRequest, testUser);

        verify(quizRepository).save(quizCaptor.capture());
        Quiz capturedQuiz = quizCaptor.getValue();
        assertEquals(testUser, capturedQuiz.getCreator());
    }

    @Test
    void shouldSetAllFieldsFromRequest() {
        ArgumentCaptor<Quiz> quizCaptor = ArgumentCaptor.forClass(Quiz.class);
        when(quizRepository.save(any(Quiz.class))).thenReturn(savedQuiz);
        when(quizMapper.toResponse(any(Quiz.class))).thenReturn(expectedResponse);

        quizService.createQuiz(createRequest, testUser);

        verify(quizRepository).save(quizCaptor.capture());
        Quiz capturedQuiz = quizCaptor.getValue();
        assertEquals(createRequest.title(), capturedQuiz.getTitle());
        assertEquals(createRequest.description(), capturedQuiz.getDescription());
        assertEquals(createRequest.timeLimitSeconds(), capturedQuiz.getTimeLimitSeconds());
        assertEquals(createRequest.category(), capturedQuiz.getCategory());
    }

    @Test
    void shouldHandleNullOptionalFields() {
        CreateQuizRequestDTO requestWithNulls = new CreateQuizRequestDTO(
                "Minimal Quiz",
                null,
                null,
                CategoryType.GENERAL_KNOWLEDGE);

        Quiz minimalQuiz = new Quiz();
        minimalQuiz.setId(20L);
        minimalQuiz.setTitle("Minimal Quiz");
        minimalQuiz.setDescription(null);
        minimalQuiz.setTimeLimitSeconds(null);
        minimalQuiz.setCategory(CategoryType.GENERAL_KNOWLEDGE);
        minimalQuiz.setStatus(QuizStatus.DRAFT);
        minimalQuiz.setCreator(testUser);

        QuizResponseDTO minimalResponse = new QuizResponseDTO(
                20L, "Minimal Quiz", null, null,
                CategoryType.GENERAL_KNOWLEDGE, QuizStatus.DRAFT,
                1L, "testuser", 0, 0, null,
                0);

        when(quizRepository.save(any(Quiz.class))).thenReturn(minimalQuiz);
        when(quizMapper.toResponse(minimalQuiz)).thenReturn(minimalResponse);

        QuizResponseDTO result = quizService.createQuiz(requestWithNulls, testUser);

        assertNotNull(result);
        assertEquals("Minimal Quiz", result.title());
        assertNull(result.description());
        assertNull(result.timeLimitSeconds());
        assertEquals(CategoryType.GENERAL_KNOWLEDGE, result.category());

        verify(quizRepository, times(1)).save(any(Quiz.class));
    }
}
