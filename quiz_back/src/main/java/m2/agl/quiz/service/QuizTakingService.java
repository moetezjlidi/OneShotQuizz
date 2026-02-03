package m2.agl.quiz.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import m2.agl.quiz.dto.question.OptionTakeDTO;
import m2.agl.quiz.dto.question.QuestionTakeDTO;
import m2.agl.quiz.dto.quiz.*;
import m2.agl.quiz.mapper.QuestionMapper;
import m2.agl.quiz.model.*;
import m2.agl.quiz.repository.AttemptRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class QuizTakingService {

    private final QuizValidationService quizValidationService;
    private final AttemptService attemptService;
    private final QuestionMapper questionMapper;
    private final AttemptRepository attemptRepository;

    @Transactional
    public QuizTakeDTO getQuizForTaking(Long quizId, User user) {
        Quiz quiz = quizValidationService.findQuizOrThrow(quizId);

        if (quiz.getStatus() != QuizStatus.PUBLISHED) {
            throw new IllegalArgumentException("Quiz must be published to be taken");
        }

        if (attemptRepository.existsByUserIdAndQuizId(user.getId(), quizId)) {
            throw new IllegalArgumentException("You have already completed this quiz");
        }

        List<QuestionTakeDTO> questions = quiz.getQuestions().stream()
                .map(questionMapper::toQuestionTakeDTO)
                .collect(Collectors.toList());

        LocalDateTime startTime = LocalDateTime.now();

        attemptService.createAttempt(user, quiz, startTime);

        return new QuizTakeDTO(
                quiz.getId(),
                quiz.getTitle(),
                quiz.getDescription(),
                quiz.getTimeLimitSeconds(),
                quiz.getCategory(),
                questions,
                questions.size());
    }

    @Transactional
    public QuizResultDTO submitQuiz(QuizSubmissionDTO submission, User user) {
        LocalDateTime submissionTime = LocalDateTime.now();

        Quiz quiz = validateQuizForSubmission(submission, user);
        Attempt userAttempt = attemptService.findExistingAttempt(user, quiz);

        Map<Long, QuestionAnswerDTO> answerMap = buildAnswerMap(submission);
        List<QuestionResultDTO> questionResults = new ArrayList<>();
        List<UserAnswer> userAnswers = new ArrayList<>();
        int correctCount = evaluateQuestionsAndCreateAnswers(quiz, answerMap, userAttempt, questionResults,
                userAnswers);

        double scorePercentage = calculateScorePercentage(quiz.getQuestions().size(), correctCount);
        attemptService.updateAttempt(userAttempt, scorePercentage, submissionTime, userAnswers, user, quiz);

        int totalQuestions = quiz.getQuestions().size();
        int incorrectCount = totalQuestions - correctCount;

        return buildQuizResultDTO(quiz, totalQuestions, correctCount, incorrectCount, scorePercentage, questionResults);
    }

    private Quiz validateQuizForSubmission(QuizSubmissionDTO submission, User user) {
        Quiz quiz = quizValidationService.findQuizOrThrow(submission.quizId());

        if (!attemptRepository.existsByUserIdAndQuizId(user.getId(), quiz.getId())) {
            throw new IllegalArgumentException("The attempt does not exist for this user and quiz, fucking hacker");
        }

        quiz.addNbParticipation();

        return quiz;
    }

    private Map<Long, QuestionAnswerDTO> buildAnswerMap(QuizSubmissionDTO submission) {
        return submission.answers().stream()
                .collect(Collectors.toMap(QuestionAnswerDTO::questionId, answer -> answer));
    }

    private int evaluateQuestionsAndCreateAnswers(
            Quiz quiz,
            Map<Long, QuestionAnswerDTO> answerMap,
            Attempt userAttempt,
            List<QuestionResultDTO> questionResults,
            List<UserAnswer> userAnswers) {

        int correctCount = 0;

        for (Question question : quiz.getQuestions()) {
            QuestionAnswerDTO answer = answerMap.get(question.getId());
            QuestionResultDTO result = evaluateQuestion(question, answer, quiz);
            questionResults.add(result);

            if (result.isCorrect()) {
                correctCount++;
            }

            createUserAnswersForQuestion(question, answer, userAttempt, userAnswers);
        }

        return correctCount;
    }

    private void createUserAnswersForQuestion(
            Question question,
            QuestionAnswerDTO answer,
            Attempt userAttempt,
            List<UserAnswer> userAnswers) {

        if (answer != null && !answer.selectedOptionIds().isEmpty()) {
            for (Long optionId : answer.selectedOptionIds()) {
                Option selectedOption = findOptionById(question, optionId);

                if (selectedOption != null) {
                    UserAnswer userAnswer = new UserAnswer();
                    userAnswer.setAttempt(userAttempt);
                    userAnswer.setQuestion(question);
                    userAnswer.setSelectedOption(selectedOption);
                    userAnswers.add(userAnswer);
                }
            }
        }
    }

    private Option findOptionById(Question question, Long optionId) {
        return question.getOptions().stream()
                .filter(opt -> opt.getId().equals(optionId))
                .findFirst()
                .orElse(null);
    }

    private double calculateScorePercentage(int totalQuestions, int correctCount) {
        return totalQuestions > 0 ? (correctCount * 100.0) / totalQuestions : 0.0;
    }

    private QuizResultDTO buildQuizResultDTO(
            Quiz quiz,
            int totalQuestions,
            int correctCount,
            int incorrectCount,
            double scorePercentage,
            List<QuestionResultDTO> questionResults) {

        return new QuizResultDTO(
                quiz.getId(),
                quiz.getTitle(),
                totalQuestions,
                correctCount,
                incorrectCount,
                Math.round(scorePercentage * 100.0) / 100.0,
                questionResults);
    }
   
    private QuestionResultDTO evaluateQuestion(Question question, QuestionAnswerDTO answer, Quiz quiz) {
        List<Long> correctOptionIds = question.getOptions().stream()
                .filter(Option::isCorrect)
                .map(Option::getId)
                .collect(Collectors.toList());

        List<Long> selectedOptionIds = answer != null ? answer.selectedOptionIds() : List.of();

        List<OptionTakeDTO> options = question.getOptions().stream().map(option -> new OptionTakeDTO(option.getId(), option.getText())).toList();
        Set<Long> correctSet = Set.copyOf(correctOptionIds);
        Set<Long> selectedSet = Set.copyOf(selectedOptionIds);
        boolean isCorrect = correctSet.equals(selectedSet);
        long scorePercentage = Math.round(((double) question.getNbGoodAnswers() / quiz.getNbParticipations()) * 100.0);

        if(isCorrect) {
            question.addNbGoodAnswers();
        }

        return new QuestionResultDTO(
                question.getId(),
                question.getText(),
                isCorrect,
                options,
                selectedOptionIds,
                correctOptionIds,
                scorePercentage);
    }
}
