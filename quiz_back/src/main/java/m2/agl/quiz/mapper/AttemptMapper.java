package m2.agl.quiz.mapper;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;
import m2.agl.quiz.dto.question.OptionTakeDTO;
import org.springframework.stereotype.Component;

import m2.agl.quiz.dto.quiz.AttemptDetailDTO;
import m2.agl.quiz.dto.quiz.QuestionResultDTO;
import m2.agl.quiz.model.Attempt;
import m2.agl.quiz.model.Option;
import m2.agl.quiz.model.Quiz;

@Slf4j
@Component
public class AttemptMapper {
    
     public AttemptDetailDTO convertToAttemptDetailDTO(Attempt attempt) {
        Quiz quiz = attempt.getQuiz();

        Map<Long, List<Long>> userAnswersByQuestion = attempt.getUserAnswers().stream()
                .collect(Collectors.groupingBy(
                        ua -> ua.getQuestion().getId(),
                        Collectors.mapping(ua -> ua.getSelectedOption().getId(), Collectors.toList())));

        List<QuestionResultDTO> questionResults = quiz.getQuestions().stream()
                .map(question -> {
                    List<OptionTakeDTO> options = question.getOptions().stream()
                            .map(option -> new OptionTakeDTO(option.getId(), option.getText()))
                            .toList();
                    List<Long> selectedOptionIds = userAnswersByQuestion.getOrDefault(question.getId(), List.of());
                    List<Long> correctOptionIds = question.getOptions().stream()
                            .filter(Option::isCorrect)
                            .map(Option::getId)
                            .collect(Collectors.toList());

                    boolean isCorrect = Set.copyOf(selectedOptionIds).equals(Set.copyOf(correctOptionIds));

                    long scorePercentage = Math.round(((double) question.getNbGoodAnswers() / quiz.getNbParticipations()) * 100.0);

                    return new QuestionResultDTO(
                            question.getId(),
                            question.getText(),
                            isCorrect,
                            options,
                            selectedOptionIds,
                            correctOptionIds,
                            scorePercentage);
                })
                .collect(Collectors.toList());

        int totalQuestions = quiz.getQuestions().size();
        long correctCount = questionResults.stream().filter(QuestionResultDTO::isCorrect).count();
        int incorrectCount = totalQuestions - (int) correctCount;

        return new AttemptDetailDTO(
                attempt.getId(),
                quiz.getId(),
                quiz.getTitle(),
                attempt.getUser().getId(),
                attempt.getUser().getUsername(),
                attempt.getStartedAt(),
                attempt.getCompletedAt(),
                attempt.getScore(),
                totalQuestions,
                (int) correctCount,
                incorrectCount,
                attempt.getScore(),
                questionResults);
    }

}
