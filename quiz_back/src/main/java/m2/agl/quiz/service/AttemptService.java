package m2.agl.quiz.service;

import lombok.extern.slf4j.Slf4j;
import m2.agl.quiz.dto.quiz.AttemptDTO;
import m2.agl.quiz.dto.quiz.AttemptDetailDTO;
import m2.agl.quiz.mapper.AttemptMapper;
import m2.agl.quiz.model.Attempt;
import m2.agl.quiz.model.UserAnswer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import m2.agl.quiz.model.Quiz;
import m2.agl.quiz.model.User;
import m2.agl.quiz.repository.AttemptRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttemptService {

    private final AttemptRepository attemptRepository;
    private final AttemptMapper attemptMapper;

    public void createAttempt(User user, Quiz quiz, LocalDateTime startTime) {
        Attempt attempt = new Attempt();
        attempt.setUser(user);
        attempt.setQuiz(quiz);
        attempt.setStartedAt(startTime);

        attemptRepository.save(attempt);
    }

    public boolean hasUserAttemptedQuiz(Quiz quiz, User user) {
        return attemptRepository.existsByQuizAndUser(quiz, user);
    }

    public Attempt findExistingAttempt(User user, Quiz quiz) {
        return attemptRepository.findByUserIdAndQuizId(user.getId(), quiz.getId())
                .orElseThrow(() -> new IllegalArgumentException("Attempt not found"));
    }

    public void updateAttempt(
            Attempt userAttempt,
            double scorePercentage,
            LocalDateTime submissionTime,
            List<UserAnswer> userAnswers,
            User user,
            Quiz quiz) {

        userAttempt.setScore(scorePercentage);
        userAttempt.setCompletedAt(submissionTime);
        userAttempt.setUserAnswers(userAnswers);

        attemptRepository.save(userAttempt);
        log.info("Attempt saved for user {} on quiz {} with score {}%",
                user.getUsername(), quiz.getTitle(), scorePercentage);
    }

    @Transactional(readOnly = true)
    public Page<AttemptDTO> getUserAttempts(User user, Pageable pageable) {
        Page<Attempt> attempts = attemptRepository.findByUserIdOrderByCompletedAtDesc(user.getId(), pageable);

        return attempts.map(this::convertToAttemptDTO);
    }

    private AttemptDTO convertToAttemptDTO(Attempt attempt) {
        Quiz quiz = attempt.getQuiz();
        int totalQuestions = quiz.getQuestions().size();
        double scorePercentage = attempt.getScore();
        int correctAnswers = (int) Math.round((scorePercentage * totalQuestions) / 100.0);

        return new AttemptDTO(
                attempt.getId(),
                quiz.getId(),
                quiz.getTitle(),
                attempt.getUser().getId(),
                attempt.getUser().getUsername(),
                attempt.getStartedAt(),
                attempt.getCompletedAt(),
                attempt.getScore(),
                totalQuestions,
                correctAnswers);
    }

    @Transactional(readOnly = true)
    public AttemptDetailDTO getAttemptDetail(Long attemptId, User user) {
        Attempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new IllegalArgumentException("Attempt not found"));

        if (!attempt.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Access denied");
        }

        return attemptMapper.convertToAttemptDetailDTO(attempt);
    }
}
