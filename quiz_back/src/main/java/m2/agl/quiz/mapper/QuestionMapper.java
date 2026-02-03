package m2.agl.quiz.mapper;

import m2.agl.quiz.dto.question.*;
import m2.agl.quiz.model.Option;
import m2.agl.quiz.model.Question;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class QuestionMapper {

        public QuestionResponseDTO toResponse(Question question) {
                List<OptionResponseDTO> optionDTOs = question.getOptions() != null
                                ? question.getOptions().stream()
                                                .map(this::toOptionResponse)
                                                .toList()
                                : List.of();

                return new QuestionResponseDTO(
                                question.getId(),
                                question.getText(),
                                question.getType(),
                                optionDTOs,
                                question.getNbGoodAnswers());
        }

        public OptionResponseDTO toOptionResponse(Option option) {
                return new OptionResponseDTO(
                                option.getId(),
                                option.getText(),
                                option.isCorrect());
        }

        public List<Option> toOptions(List<OptionDTO> optionDTOs,
                        Question question) {
                return optionDTOs.stream()
                                .map(optionDTO -> {
                                        Option option = new Option();
                                        option.setText(optionDTO.text());
                                        option.setCorrect(optionDTO.isCorrect());
                                        option.setQuestion(question);
                                        return option;
                                })
                                .collect(Collectors.toCollection(ArrayList::new));
        }

        public QuestionTakeDTO toQuestionTakeDTO(Question question) {
                List<OptionTakeDTO> options = question.getOptions().stream()
                                .map(this::toOptionTakeDTO)
                                .collect(Collectors.toList());

                return new QuestionTakeDTO(
                                question.getId(),
                                question.getText(),
                                question.getType(),
                                options);
        }

        public OptionTakeDTO toOptionTakeDTO(Option option) {
                return new OptionTakeDTO(option.getId(), option.getText());
        }
}
