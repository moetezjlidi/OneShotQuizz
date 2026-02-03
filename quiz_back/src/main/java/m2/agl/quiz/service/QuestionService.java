package m2.agl.quiz.service;

import lombok.RequiredArgsConstructor;
import m2.agl.quiz.dto.question.CreateQuestionRequestDTO;
import m2.agl.quiz.dto.question.QuestionResponseDTO;
import m2.agl.quiz.mapper.QuestionMapper;
import m2.agl.quiz.model.*;
import m2.agl.quiz.repository.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final QuizValidationService quizValidationService;
    private final QuestionMapper questionMapper;

    @Transactional
    public QuestionResponseDTO addQuestion(Long quizId, CreateQuestionRequestDTO request, User user) {
        Quiz quiz = quizValidationService.findQuizOrThrow(quizId);
        quizValidationService.verifyUserAuthorization(quiz, user);
        validateAtLeastOneCorrectAnswer(request);

        Question question = new Question();
        question.setText(request.text());
        question.setType(request.type());
        question.setQuiz(quiz);
        question.setNbGoodAnswers(0);

        List<Option> options = questionMapper.toOptions(request.options(), question);
        question.setOptions(options);

        Question savedQuestion = questionRepository.save(question);

        return questionMapper.toResponse(savedQuestion);
    }

    public List<QuestionResponseDTO> getQuestionsByQuiz(Long quizId) {
        Quiz quiz = quizValidationService.findQuizOrThrow(quizId);
        List<Question> questions = questionRepository.findByQuizOrderByIdAsc(quiz);
        return questions.stream()
                .map(questionMapper::toResponse)
                .toList();
    }

    @Transactional
    public QuestionResponseDTO updateQuestion(Long quizId, Long questionId, CreateQuestionRequestDTO request,
            User user) {
        Quiz quiz = quizValidationService.findQuizOrThrow(quizId);
        quizValidationService.verifyUserAuthorization(quiz, user);
        if(quiz.getStatus() == QuizStatus.PUBLISHED) {
            throw new SecurityException("You are not authorized to update a question when the quiz is published");
        }

        Question question = findQuestionOrThrow(questionId);
        validateQuestionBelongsToQuiz(question, quizId);
        validateAtLeastOneCorrectAnswer(request);

        question.setText(request.text());
        question.setType(request.type());
        updateQuestionOptions(question, request);

        Question updatedQuestion = questionRepository.save(question);

        return questionMapper.toResponse(updatedQuestion);
    }

    @Transactional
    public void deleteQuestion(Long quizId, Long questionId, User user) {
        Quiz quiz = quizValidationService.findQuizOrThrow(quizId);
        quizValidationService.verifyUserAuthorization(quiz, user);
        if(quiz.getStatus() == QuizStatus.PUBLISHED) {
            throw new SecurityException("You are not authorized to delete a question when the quiz is published");
        }

        Question question = findQuestionOrThrow(questionId);
        validateQuestionBelongsToQuiz(question, quizId);

        questionRepository.delete(question);
    }

    private Question findQuestionOrThrow(Long questionId) {
        return questionRepository.findById(questionId)
                .orElseThrow(() -> new IllegalArgumentException("Question not found with id: " + questionId));
    }

    private void updateQuestionOptions(Question question, CreateQuestionRequestDTO request) {
        question.getOptions().clear();
        List<Option> newOptions = questionMapper.toOptions(request.options(), question);
        question.getOptions().addAll(newOptions);
    }

    private void validateQuestionBelongsToQuiz(Question question, Long quizId) {
        if (question == null || quizId == null) {
            throw new IllegalArgumentException("Question and Quiz ID cannot be null");
        }
        if (!question.getQuiz().getId().equals(quizId)) {
            throw new IllegalArgumentException("Question does not belong to this quiz");
        }
    }

    private void validateAtLeastOneCorrectAnswer(CreateQuestionRequestDTO request) {
        boolean hasCorrectAnswer = request.options().stream()
                .anyMatch(opt -> opt.isCorrect());
        if (!hasCorrectAnswer) {
            throw new IllegalArgumentException("At least one correct answer is required");
        }
    }

}
