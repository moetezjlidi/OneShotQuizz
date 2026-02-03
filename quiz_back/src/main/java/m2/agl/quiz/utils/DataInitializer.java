package m2.agl.quiz.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import m2.agl.quiz.dto.auth.RegisterRequestDTO;
import m2.agl.quiz.dto.question.CreateQuestionRequestDTO;
import m2.agl.quiz.dto.question.OptionDTO;
import m2.agl.quiz.dto.quiz.CreateQuizRequestDTO;
import m2.agl.quiz.dto.quiz.QuestionAnswerDTO;
import m2.agl.quiz.dto.quiz.QuizSubmissionDTO;
import m2.agl.quiz.model.*;
import m2.agl.quiz.service.*;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AuthService authService;
    private final QuestionService questionService;
    private final QuizService quizService;
    private final QuizTakingService quizTakingService;
    private final AttemptService attemptService;
    private final QuizValidationService quizValidationService;
    private final ObjectMapper objectMapper;

    @Override
    public void run(String... args) {
        loadUsers();
        loadQuizzes();
        loadQuestions();
        loadAttempts();
    }

    private void loadUsers() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new ClassPathResource("data/users.csv").getInputStream()));
             CSVParser csvParser = CSVFormat.DEFAULT
                 .withFirstRecordAsHeader()
                 .withTrim()
                 .parse(reader)) {
            for (CSVRecord record : csvParser) {
                String username = record.get("username");
                String password = record.get("password");

                authService.register(new RegisterRequestDTO(username, password, password));
            }
            System.out.println("Users loaded from CSV");
        } catch (Exception e) {
            throw new RuntimeException("Failed to load users from CSV", e);
        }
    }

    private void loadQuizzes() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new ClassPathResource("data/quizzes.csv").getInputStream()));
             CSVParser csvParser = CSVFormat.DEFAULT
                 .withFirstRecordAsHeader()
                 .withTrim()
                 .parse(reader)) {

            for(CSVRecord record : csvParser) {
                String title = record.get("title");
                String description = record.get("description");
                Integer timeLimit = Integer.parseInt(record.get("time_limit"));
                String creator = record.get("creator");
                CategoryType category = CategoryType.valueOf(record.get("category"));
                QuizStatus status = QuizStatus.valueOf(record.get("status"));
                Integer nbVote = Integer.parseInt(record.get("nb_vote"));

                User user = authService.getUserByUsername(creator);
                quizService.createQuizPopulate(new CreateQuizRequestDTO(title, description, timeLimit, category), user, status, nbVote);
            }
            System.out.println("Quizzes loaded from CSV");
        } catch (Exception e) {
            throw new RuntimeException("Failed to load quizzes from CSV", e);
        }
    }

    private void loadQuestions() {
        try {
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath:data/questions/*.csv");
            for (Resource resource : resources) {
                loadQuestionsFromFile(resource);
            }
            System.out.println("All questions loaded from CSV files");
        } catch (Exception e) {
            throw new RuntimeException("Failed to load all questions from CSV files", e);
        }
    }

    private void loadQuestionsFromFile(Resource resource) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()));
             CSVParser csvParser = CSVFormat.DEFAULT
                 .withFirstRecordAsHeader()
                 .withTrim()
                 .parse(reader)) {
            for (CSVRecord record : csvParser) {
                String text = record.get("text");
                QuestionType type = QuestionType.valueOf(record.get("questionType"));
                String optionsJson = record.get("options");
                List<OptionDTO> options = objectMapper.readValue(
                        optionsJson,
                        new TypeReference<>() {}
                );
                Long quizId = Long.valueOf(record.get("quizId"));
                String creator = record.get("user");
                User user = authService.getUserByUsername(creator);
                questionService.addQuestion(quizId, new CreateQuestionRequestDTO(text, type, options), user);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to load file: " + resource.getFilename(), e);
        }
    }

    private void loadAttempts() {
        try {
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath:data/attempts/*.csv");
            for (Resource resource : resources) {
                loadAttemptFromFile(resource);
            }
            System.out.println("All attempts loaded from CSV files");
        } catch (Exception e) {
            throw new RuntimeException("Failed to load all attempts from CSV files", e);
        }
    }

    private void loadAttemptFromFile(Resource resource) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()));
             CSVParser csvParser = CSVFormat.DEFAULT
                     .withFirstRecordAsHeader()
                     .withTrim()
                     .parse(reader)) {
            for (CSVRecord record : csvParser) {
                String creator = record.get("username");
                Long quizId = Long.valueOf(record.get("quizId"));
                String answers = record.get("answers");

                List<QuestionAnswerDTO> questionAnswerDTOS = objectMapper.readValue(
                        answers,
                        new TypeReference<>() {}
                );
                User user = authService.getUserByUsername(creator);
                Quiz quiz = quizValidationService.findQuizOrThrow(quizId);
                QuizSubmissionDTO quizSubmissionDTO = new QuizSubmissionDTO(quizId, questionAnswerDTOS);

                attemptService.createAttempt(user, quiz, LocalDateTime.now());
                quizTakingService.submitQuiz(quizSubmissionDTO, user);

            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to load file: " + resource.getFilename(), e);
        }
    }
}