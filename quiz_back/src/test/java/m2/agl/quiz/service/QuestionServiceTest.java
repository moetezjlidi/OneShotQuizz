package m2.agl.quiz.service;

import m2.agl.quiz.dto.question.CreateQuestionRequestDTO;
import m2.agl.quiz.dto.question.OptionDTO;
import m2.agl.quiz.dto.question.QuestionResponseDTO;
import m2.agl.quiz.mapper.QuestionMapper;
import m2.agl.quiz.model.*;
import m2.agl.quiz.repository.QuestionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("QuestionService Unit Tests")
class QuestionServiceTest {

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private QuizValidationService quizValidationService;

    @Mock
    private QuestionMapper questionMapper;

    @InjectMocks
    private QuestionService questionService;

    private User testUser;
    private User unauthorizedUser;
    private Quiz testQuiz;
    private Question testQuestion;
    private CreateQuestionRequestDTO validRequest;
    private QuestionResponseDTO expectedResponse;
    private List<Option> mockOptions;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");

        unauthorizedUser = new User();
        unauthorizedUser.setId(2L);
        unauthorizedUser.setUsername("otheruser");

        testQuiz = new Quiz();
        testQuiz.setId(10L);
        testQuiz.setTitle("Test Quiz");
        testQuiz.setCreator(testUser);

        testQuestion = new Question();
        testQuestion.setId(100L);
        testQuestion.setText("What is the capital of France?");
        testQuestion.setType(QuestionType.MULTIPLE_CHOICE);
        testQuestion.setQuiz(testQuiz);

        mockOptions = new ArrayList<>();
        Option option1 = new Option();
        option1.setId(1L);
        option1.setText("Paris");
        option1.setCorrect(true);
        option1.setQuestion(testQuestion);
        mockOptions.add(option1);

        Option option2 = new Option();
        option2.setId(2L);
        option2.setText("London");
        option2.setCorrect(false);
        option2.setQuestion(testQuestion);
        mockOptions.add(option2);

        testQuestion.setOptions(new ArrayList<>(mockOptions));

        List<OptionDTO> optionDTOs = List.of(
                new OptionDTO("Paris", true),
                new OptionDTO("London", false),
                new OptionDTO("Berlin", false));
        validRequest = new CreateQuestionRequestDTO(
                "What is the capital of France?",
                QuestionType.MULTIPLE_CHOICE,
                optionDTOs);

        expectedResponse = new QuestionResponseDTO(
                100L,
                "What is the capital of France?",
                QuestionType.MULTIPLE_CHOICE,
                List.of(),
                0);
    }

    @Nested
    class AddQuestionTests {

        @Test
        void shouldAddQuestionSuccessfully() {
            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);
            when(questionMapper.toOptions(any(), any())).thenReturn(mockOptions);
            when(questionRepository.save(any(Question.class))).thenReturn(testQuestion);
            when(questionMapper.toResponse(testQuestion)).thenReturn(expectedResponse);

            QuestionResponseDTO result = questionService.addQuestion(10L, validRequest, testUser);

            assertNotNull(result);
            assertEquals(expectedResponse.id(), result.id());
            assertEquals(expectedResponse.text(), result.text());
            assertEquals(expectedResponse.type(), result.type());

            verify(quizValidationService, times(1)).findQuizOrThrow(10L);
            verify(questionRepository, times(1)).save(any(Question.class));
            verify(questionMapper, times(1)).toResponse(testQuestion);
        }

        @Test
        void shouldSetQuestionPropertiesFromRequest() {
            ArgumentCaptor<Question> questionCaptor = ArgumentCaptor.forClass(Question.class);
            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);
            when(questionMapper.toOptions(any(), any())).thenReturn(mockOptions);
            when(questionRepository.save(any(Question.class))).thenReturn(testQuestion);
            when(questionMapper.toResponse(any())).thenReturn(expectedResponse);

            questionService.addQuestion(10L, validRequest, testUser);

            verify(questionRepository).save(questionCaptor.capture());
            Question capturedQuestion = questionCaptor.getValue();
            assertEquals(validRequest.text(), capturedQuestion.getText());
            assertEquals(validRequest.type(), capturedQuestion.getType());
            assertEquals(testQuiz, capturedQuestion.getQuiz());
        }

        @Test
        void shouldThrowExceptionWhenQuizNotFound() {
            when(quizValidationService.findQuizOrThrow(999L))
                    .thenThrow(new IllegalArgumentException("Quiz not found with id: " + 999L));

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> questionService.addQuestion(999L, validRequest, testUser));
            assertEquals("Quiz not found with id: 999", exception.getMessage());
            verify(questionRepository, never()).save(any());
        }

        @Test
        void shouldThrowExceptionWhenUserNotAuthorized() {
            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);
            doThrow(new SecurityException("You are not authorized to modify this quiz"))
                    .when(quizValidationService).verifyUserAuthorization(testQuiz, unauthorizedUser);

            SecurityException exception = assertThrows(
                    SecurityException.class,
                    () -> questionService.addQuestion(10L, validRequest, unauthorizedUser));
            assertEquals("You are not authorized to modify this quiz", exception.getMessage());
            verify(questionRepository, never()).save(any());
        }

        @Test
        void shouldThrowExceptionWhenNoCorrectAnswer() {
            CreateQuestionRequestDTO invalidRequest = new CreateQuestionRequestDTO(
                    "Invalid question",
                    QuestionType.MULTIPLE_CHOICE,
                    List.of(
                            new OptionDTO("Option 1", false),
                            new OptionDTO("Option 2", false)));
            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> questionService.addQuestion(10L, invalidRequest, testUser));
            assertEquals("At least one correct answer is required", exception.getMessage());
            verify(questionRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when quiz is null")
        void shouldThrowExceptionWhenQuizIsNull() {
            Quiz nullCreatorQuiz = new Quiz();
            nullCreatorQuiz.setId(10L);
            nullCreatorQuiz.setCreator(null);
            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(nullCreatorQuiz);
            doThrow(new IllegalArgumentException("Quiz and User cannot be null"))
                    .when(quizValidationService).verifyUserAuthorization(nullCreatorQuiz, testUser);

            assertThrows(
                    IllegalArgumentException.class,
                    () -> questionService.addQuestion(10L, validRequest, testUser));
        }
    }

    @Nested
    class GetQuestionsByQuizTests {

        @Test
        void shouldReturnQuestionsForExistingQuiz() {
            List<Question> questions = List.of(testQuestion);
            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);
            when(questionRepository.findByQuizOrderByIdAsc(testQuiz)).thenReturn(questions);
            when(questionMapper.toResponse(testQuestion)).thenReturn(expectedResponse);

            List<QuestionResponseDTO> result = questionService.getQuestionsByQuiz(10L);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(expectedResponse, result.get(0));
            verify(quizValidationService, times(1)).findQuizOrThrow(10L);
            verify(questionRepository, times(1)).findByQuizOrderByIdAsc(testQuiz);
        }

        @Test
        void shouldReturnEmptyListWhenNoQuestions() {
            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);
            when(questionRepository.findByQuizOrderByIdAsc(testQuiz)).thenReturn(List.of());

            List<QuestionResponseDTO> result = questionService.getQuestionsByQuiz(10L);

            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @Test
        void shouldThrowExceptionWhenQuizNotFound() {
            when(quizValidationService.findQuizOrThrow(999L))
                    .thenThrow(new IllegalArgumentException("Quiz not found with id: " + 999L));

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> questionService.getQuestionsByQuiz(999L));
            assertEquals("Quiz not found with id: 999", exception.getMessage());
        }

        @Test
        void shouldReturnQuestionsInOrder() {
            Question question2 = new Question();
            question2.setId(101L);
            question2.setText("Another question");
            question2.setType(QuestionType.TRUE_FALSE);

            List<Question> questions = List.of(testQuestion, question2);
            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);
            when(questionRepository.findByQuizOrderByIdAsc(testQuiz)).thenReturn(questions);
            when(questionMapper.toResponse(any())).thenReturn(expectedResponse);
            
            List<QuestionResponseDTO> result = questionService.getQuestionsByQuiz(10L);

            assertEquals(2, result.size());
            verify(questionRepository).findByQuizOrderByIdAsc(testQuiz);
        }
    }

    @Nested
    class UpdateQuestionTests {

        @Test
        void shouldUpdateQuestionSuccessfully() {
            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);
            when(questionRepository.findById(100L)).thenReturn(Optional.of(testQuestion));
            when(questionMapper.toOptions(any(), any())).thenReturn(mockOptions);
            when(questionRepository.save(any(Question.class))).thenReturn(testQuestion);
            when(questionMapper.toResponse(testQuestion)).thenReturn(expectedResponse);

            QuestionResponseDTO result = questionService.updateQuestion(10L, 100L, validRequest, testUser);

            assertNotNull(result);
            assertEquals(expectedResponse.id(), result.id());
            verify(questionRepository, times(1)).save(testQuestion);
        }

        @Test
        void shouldUpdateQuestionTextAndType() {
            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);
            when(questionRepository.findById(100L)).thenReturn(Optional.of(testQuestion));
            when(questionMapper.toOptions(any(), any())).thenReturn(mockOptions);
            when(questionRepository.save(any(Question.class))).thenReturn(testQuestion);
            when(questionMapper.toResponse(any())).thenReturn(expectedResponse);

            CreateQuestionRequestDTO updateRequest = new CreateQuestionRequestDTO(
                    "Updated question text",
                    QuestionType.TRUE_FALSE,
                    List.of(new OptionDTO("True", true), new OptionDTO("False", false)));

            questionService.updateQuestion(10L, 100L, updateRequest, testUser);

            assertEquals("Updated question text", testQuestion.getText());
            assertEquals(QuestionType.TRUE_FALSE, testQuestion.getType());
        }

        @Test
        void shouldClearAndUpdateOptions() {
            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);
            when(questionRepository.findById(100L)).thenReturn(Optional.of(testQuestion));

            List<Option> newOptions = new ArrayList<>();
            Option newOption = new Option();
            newOption.setText("New Option");
            newOption.setCorrect(true);
            newOptions.add(newOption);

            when(questionMapper.toOptions(any(), eq(testQuestion))).thenReturn(newOptions);
            when(questionRepository.save(testQuestion)).thenReturn(testQuestion);
            when(questionMapper.toResponse(testQuestion)).thenReturn(expectedResponse);

            questionService.updateQuestion(10L, 100L, validRequest, testUser);

            verify(questionMapper).toOptions(validRequest.options(), testQuestion);
            verify(questionRepository).save(testQuestion);
        }

        @Test
        void shouldThrowExceptionWhenQuizNotFound() {
            when(quizValidationService.findQuizOrThrow(999L))
                    .thenThrow(new IllegalArgumentException("Quiz not found with id: " + 999L));

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> questionService.updateQuestion(999L, 100L, validRequest, testUser));
            assertEquals("Quiz not found with id: 999", exception.getMessage());
        }

        @Test
        void shouldThrowExceptionWhenQuestionNotFound() {
            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);
            when(questionRepository.findById(999L)).thenReturn(Optional.empty());

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> questionService.updateQuestion(10L, 999L, validRequest, testUser));
            assertEquals("Question not found with id: 999", exception.getMessage());
        }

        @Test
        void shouldThrowExceptionWhenUserNotAuthorized() {
            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);
            doThrow(new SecurityException("You are not authorized to modify this quiz"))
                    .when(quizValidationService).verifyUserAuthorization(testQuiz, unauthorizedUser);

            SecurityException exception = assertThrows(
                    SecurityException.class,
                    () -> questionService.updateQuestion(10L, 100L, validRequest, unauthorizedUser));
            assertEquals("You are not authorized to modify this quiz", exception.getMessage());
        }

        @Test
        void shouldThrowExceptionWhenQuestionDoesNotBelongToQuiz() {
            Quiz anotherQuiz = new Quiz();
            anotherQuiz.setId(20L);
            anotherQuiz.setCreator(testUser);

            Question unrelatedQuestion = new Question();
            unrelatedQuestion.setId(100L);
            unrelatedQuestion.setQuiz(anotherQuiz);

            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);
            when(questionRepository.findById(100L)).thenReturn(Optional.of(unrelatedQuestion));

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> questionService.updateQuestion(10L, 100L, validRequest, testUser));
            assertEquals("Question does not belong to this quiz", exception.getMessage());
        }

        @Test
        void shouldThrowExceptionWhenNoCorrectAnswerInUpdate() {
            CreateQuestionRequestDTO invalidRequest = new CreateQuestionRequestDTO(
                    "Invalid question",
                    QuestionType.MULTIPLE_CHOICE,
                    List.of(
                            new OptionDTO("Wrong 1", false),
                            new OptionDTO("Wrong 2", false)));
            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);
            when(questionRepository.findById(100L)).thenReturn(Optional.of(testQuestion));

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> questionService.updateQuestion(10L, 100L, invalidRequest, testUser));
            assertEquals("At least one correct answer is required", exception.getMessage());
        }
    }

    @Nested
    class DeleteQuestionTests {

        @Test
        void shouldDeleteQuestionSuccessfully() {
            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);
            when(questionRepository.findById(100L)).thenReturn(Optional.of(testQuestion));

            questionService.deleteQuestion(10L, 100L, testUser);

            verify(questionRepository, times(1)).delete(testQuestion);
        }

        @Test
        void shouldThrowExceptionWhenQuizNotFound() {
            when(quizValidationService.findQuizOrThrow(999L))
                    .thenThrow(new IllegalArgumentException("Quiz not found with id: " + 999L));

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> questionService.deleteQuestion(999L, 100L, testUser));
            assertEquals("Quiz not found with id: 999", exception.getMessage());
            verify(questionRepository, never()).delete(any());
        }

        @Test
        void shouldThrowExceptionWhenQuestionNotFound() {
            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);
            when(questionRepository.findById(999L)).thenReturn(Optional.empty());

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> questionService.deleteQuestion(10L, 999L, testUser));
            assertEquals("Question not found with id: 999", exception.getMessage());
            verify(questionRepository, never()).delete(any());
        }

        @Test
        void shouldThrowExceptionWhenUserNotAuthorized() {
            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);
            doThrow(new SecurityException("You are not authorized to modify this quiz"))
                    .when(quizValidationService).verifyUserAuthorization(testQuiz, unauthorizedUser);

            SecurityException exception = assertThrows(
                    SecurityException.class,
                    () -> questionService.deleteQuestion(10L, 100L, unauthorizedUser));
            assertEquals("You are not authorized to modify this quiz", exception.getMessage());
            verify(questionRepository, never()).delete(any());
        }

        @Test
        void shouldThrowExceptionWhenQuestionDoesNotBelongToQuiz() {
            Quiz anotherQuiz = new Quiz();
            anotherQuiz.setId(20L);

            Question unrelatedQuestion = new Question();
            unrelatedQuestion.setId(100L);
            unrelatedQuestion.setQuiz(anotherQuiz);

            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);
            when(questionRepository.findById(100L)).thenReturn(Optional.of(unrelatedQuestion));

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> questionService.deleteQuestion(10L, 100L, testUser));
            assertEquals("Question does not belong to this quiz", exception.getMessage());
            verify(questionRepository, never()).delete(any());
        }
    }

    @Nested
    class EdgeCasesTests {

        @Test
        void shouldHandleNullQuizInAuthorization() {
            when(quizValidationService.findQuizOrThrow(10L))
                    .thenThrow(new IllegalArgumentException("Quiz not found with id: " + 10L));

            assertThrows(
                    IllegalArgumentException.class,
                    () -> questionService.addQuestion(10L, validRequest, testUser));
        }

        @Test
        void shouldHandleNullUserInAuthorization() {
            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);
            doThrow(new IllegalArgumentException("Quiz and User cannot be null"))
                    .when(quizValidationService).verifyUserAuthorization(testQuiz, null);

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> questionService.addQuestion(10L, validRequest, null));
            assertEquals("Quiz and User cannot be null", exception.getMessage());
        }

        @Test
        void shouldHandleTrueFalseQuestionType() {
            CreateQuestionRequestDTO trueFalseRequest = new CreateQuestionRequestDTO(
                    "Is Java a programming language?",
                    QuestionType.TRUE_FALSE,
                    List.of(
                            new OptionDTO("True", true),
                            new OptionDTO("False", false)));

            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);
            when(questionMapper.toOptions(any(), any())).thenReturn(mockOptions);
            when(questionRepository.save(any(Question.class))).thenReturn(testQuestion);
            when(questionMapper.toResponse(any())).thenReturn(expectedResponse);

            QuestionResponseDTO result = questionService.addQuestion(10L, trueFalseRequest, testUser);

            assertNotNull(result);
            verify(questionRepository).save(any(Question.class));
        }

        @Test
        void shouldValidateQuestionBelongsToQuizWithNullQuestion() {
            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);
            when(questionRepository.findById(100L)).thenReturn(Optional.of(testQuestion));
            testQuestion.setQuiz(null);

            assertThrows(
                    NullPointerException.class,
                    () -> questionService.updateQuestion(10L, 100L, validRequest, testUser));
        }

        @Test
        void shouldHandleMultipleCorrectAnswers() {
            CreateQuestionRequestDTO multiCorrectRequest = new CreateQuestionRequestDTO(
                    "Select all programming languages",
                    QuestionType.MULTIPLE_CHOICE,
                    List.of(
                            new OptionDTO("Java", true),
                            new OptionDTO("Python", true),
                            new OptionDTO("HTML", false)));

            when(quizValidationService.findQuizOrThrow(10L)).thenReturn(testQuiz);
            when(questionMapper.toOptions(any(), any())).thenReturn(mockOptions);
            when(questionRepository.save(any(Question.class))).thenReturn(testQuestion);
            when(questionMapper.toResponse(any())).thenReturn(expectedResponse);

            QuestionResponseDTO result = questionService.addQuestion(10L, multiCorrectRequest, testUser);

            assertNotNull(result);
            verify(questionRepository).save(any(Question.class));
        }
    }
}
