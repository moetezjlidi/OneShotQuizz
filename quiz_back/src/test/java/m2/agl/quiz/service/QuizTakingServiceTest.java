package m2.agl.quiz.service;

import m2.agl.quiz.dto.quiz.*;
import m2.agl.quiz.model.*;
import m2.agl.quiz.repository.QuizRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuizTakingServiceTest {

    @Mock
    private QuizRepository quizRepository;

    @Mock
    private QuizValidationService quizValidationService;

    @Mock
    private m2.agl.quiz.repository.AttemptRepository attemptRepository;

    @InjectMocks
    private QuizTakingService quizTakingService;

    private Quiz testQuiz;
    private User testUser;
    private Question question1;
    private Question question2;
    private Option option1Q1;
    private Option option2Q1;
    private Option option1Q2;
    private Option option2Q2;

    @BeforeEach
    void setUp() {
        User creator = new User();
        creator.setId(1L);
        creator.setUsername("testuser");

        testUser = new User();
        testUser.setId(2L);
        testUser.setUsername("quiztaker");

        testQuiz = new Quiz();
        testQuiz.setId(1L);
        testQuiz.setTitle("Test Quiz");
        testQuiz.setDescription("Test Description");
        testQuiz.setTimeLimitSeconds(300);
        testQuiz.setCategory(CategoryType.SCIENCE);
        testQuiz.setStatus(QuizStatus.PUBLISHED);
        testQuiz.setCreator(creator);

        question1 = new Question();
        question1.setId(1L);
        question1.setText("What is 2+2?");
        question1.setType(QuestionType.MULTIPLE_CHOICE);
        question1.setQuiz(testQuiz);

        option1Q1 = new Option();
        option1Q1.setId(1L);
        option1Q1.setText("3");
        option1Q1.setCorrect(false);
        option1Q1.setQuestion(question1);

        option2Q1 = new Option();
        option2Q1.setId(2L);
        option2Q1.setText("4");
        option2Q1.setCorrect(true);
        option2Q1.setQuestion(question1);

        question1.setOptions(Arrays.asList(option1Q1, option2Q1));

        question2 = new Question();
        question2.setId(2L);
        question2.setText("Is the sky blue?");
        question2.setType(QuestionType.TRUE_FALSE);
        question2.setQuiz(testQuiz);

        option1Q2 = new Option();
        option1Q2.setId(3L);
        option1Q2.setText("True");
        option1Q2.setCorrect(true);
        option1Q2.setQuestion(question2);

        option2Q2 = new Option();
        option2Q2.setId(4L);
        option2Q2.setText("False");
        option2Q2.setCorrect(false);
        option2Q2.setQuestion(question2);

        question2.setOptions(Arrays.asList(option1Q2, option2Q2));

        testQuiz.setQuestions(Arrays.asList(question1, question2));
    }

    @Test
    void shouldGetQuizForTaking() {
        when(quizValidationService.findQuizOrThrow(1L)).thenReturn(testQuiz);
        when(attemptRepository.existsByUserIdAndQuizId(testUser.getId(), 1L)).thenReturn(false);

        QuizTakeDTO result = quizTakingService.getQuizForTaking(1L, testUser);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Test Quiz", result.title());
        assertEquals(2, result.totalQuestions());
        assertEquals(2, result.questions().size());

        assertNotNull(result.questions().get(0).options());
        assertEquals(2, result.questions().get(0).options().size());
    }

    @Test
    void shouldThrowExceptionForDraftQuiz() {
        testQuiz.setStatus(QuizStatus.DRAFT);
        when(quizValidationService.findQuizOrThrow(1L)).thenReturn(testQuiz);
        when(attemptRepository.existsByUserIdAndQuizId(testUser.getId(), 1L)).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> quizTakingService.getQuizForTaking(1L, testUser));
    }

    @Test
    void shouldSubmitQuizWithCorrectAnswers() {
        when(quizValidationService.findQuizOrThrow(1L)).thenReturn(testQuiz);
        when(attemptRepository.existsByUserIdAndQuizId(testUser.getId(), 1L)).thenReturn(false);

        QuestionAnswerDTO answer1 = new QuestionAnswerDTO(1L, List.of(2L)); // Correct
        QuestionAnswerDTO answer2 = new QuestionAnswerDTO(2L, List.of(3L)); // Correct
        QuizSubmissionDTO submission = new QuizSubmissionDTO(1L, Arrays.asList(answer1, answer2));

        QuizResultDTO result = quizTakingService.submitQuiz(submission, testUser);

        assertNotNull(result);
        assertEquals(1L, result.quizId());
        assertEquals("Test Quiz", result.quizTitle());
        assertEquals(2, result.totalQuestions());
        assertEquals(2, result.correctAnswers());
        assertEquals(0, result.incorrectAnswers());
        assertEquals(100.0, result.scorePercentage());
    }

    @Test
    void shouldSubmitQuizWithPartialCorrectAnswers() {
        when(quizValidationService.findQuizOrThrow(1L)).thenReturn(testQuiz);
        when(attemptRepository.existsByUserIdAndQuizId(testUser.getId(), 1L)).thenReturn(false);

        QuestionAnswerDTO answer1 = new QuestionAnswerDTO(1L, List.of(1L)); // Incorrect
        QuestionAnswerDTO answer2 = new QuestionAnswerDTO(2L, List.of(3L)); // Correct
        QuizSubmissionDTO submission = new QuizSubmissionDTO(1L, Arrays.asList(answer1, answer2));

        QuizResultDTO result = quizTakingService.submitQuiz(submission, testUser);

        assertNotNull(result);
        assertEquals(2, result.totalQuestions());
        assertEquals(1, result.correctAnswers());
        assertEquals(1, result.incorrectAnswers());
        assertEquals(50.0, result.scorePercentage());
    }

    @Test
    void shouldHandleEmptyAnswers() {
        when(quizValidationService.findQuizOrThrow(1L)).thenReturn(testQuiz);
        when(attemptRepository.existsByUserIdAndQuizId(testUser.getId(), 1L)).thenReturn(false);

        QuestionAnswerDTO answer1 = new QuestionAnswerDTO(1L, List.of()); // No answer
        QuestionAnswerDTO answer2 = new QuestionAnswerDTO(2L, List.of()); // No answer
        QuizSubmissionDTO submission = new QuizSubmissionDTO(1L, Arrays.asList(answer1, answer2));

        QuizResultDTO result = quizTakingService.submitQuiz(submission, testUser);

        assertNotNull(result);
        assertEquals(2, result.totalQuestions());
        assertEquals(0, result.correctAnswers());
        assertEquals(2, result.incorrectAnswers());
        assertEquals(0.0, result.scorePercentage());
    }

    @Test
    void shouldProvideDetailedQuestionResults() {
        when(quizValidationService.findQuizOrThrow(1L)).thenReturn(testQuiz);
        when(attemptRepository.existsByUserIdAndQuizId(testUser.getId(), 1L)).thenReturn(false);

        QuestionAnswerDTO answer1 = new QuestionAnswerDTO(1L, List.of(2L)); // Correct
        QuestionAnswerDTO answer2 = new QuestionAnswerDTO(2L, List.of(4L)); // Incorrect
        QuizSubmissionDTO submission = new QuizSubmissionDTO(1L, Arrays.asList(answer1, answer2));

        QuizResultDTO result = quizTakingService.submitQuiz(submission, testUser);

        assertNotNull(result.questionResults());
        assertEquals(2, result.questionResults().size());

        QuestionResultDTO result1 = result.questionResults().get(0);
        assertTrue(result1.isCorrect());
        assertEquals(List.of(2L), result1.selectedOptionIds());
        assertEquals(List.of(2L), result1.correctOptionIds());

        QuestionResultDTO result2 = result.questionResults().get(1);
        assertFalse(result2.isCorrect());
        assertEquals(List.of(4L), result2.selectedOptionIds());
        assertEquals(List.of(3L), result2.correctOptionIds());
    }
}
