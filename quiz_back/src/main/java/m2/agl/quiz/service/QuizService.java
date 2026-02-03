package m2.agl.quiz.service;

import lombok.RequiredArgsConstructor;
import m2.agl.quiz.dto.quiz.*;
import m2.agl.quiz.mapper.QuizMapper;
import m2.agl.quiz.model.*;
import m2.agl.quiz.repository.QuizRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuizMapper quizMapper;
    private final QuizValidationService quizValidationService;
    private final AttemptService attemptService;

    @Transactional
    public QuizResponseDTO createQuiz(CreateQuizRequestDTO request, User creator) {
        Quiz quiz = new Quiz();
        quiz.setTitle(request.title());
        quiz.setDescription(request.description());
        quiz.setTimeLimitSeconds(request.timeLimitSeconds());
        quiz.setCategory(request.category());
        quiz.setStatus(QuizStatus.DRAFT);
        quiz.setCreator(creator);
        quiz.setNbParticipations(0);

        Quiz savedQuiz = quizRepository.save(quiz);

        return quizMapper.toResponse(savedQuiz);
    }

    @Transactional
    public void createQuizPopulate(CreateQuizRequestDTO request, User creator, QuizStatus quizStatus, Integer nbVote) {
        Quiz quiz = new Quiz();
        quiz.setTitle(request.title());
        quiz.setDescription(request.description());
        quiz.setTimeLimitSeconds(request.timeLimitSeconds());
        quiz.setCategory(request.category());
        quiz.setUpvoteCount(nbVote);
        quiz.setStatus(quizStatus);
        quiz.setCreator(creator);
        quiz.setNbParticipations(0);

        quizRepository.save(quiz);
    }

    public QuizResponseDTO getQuizById(Long id) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Quiz not found with id: " + id));
        return quizMapper.toResponse(quiz);
    }

    public Page<QuizResponseDTO> getQuizzesByUser(User user, Pageable pageable) {
        Page<Quiz> quizzes = quizRepository.findByCreatorOrderByIdDesc(user, pageable);
        return quizzes.map(quizMapper::toResponse);
    }

    public Page<QuizResponseDTO> getQuizzesByCategory(CategoryType category, Pageable pageable, User user) {
        Page<Quiz> quizzes;
        if (category != null) {
            quizzes = quizRepository.findByCategoryAndStatusOrderByUpvoteCountDesc(category, QuizStatus.PUBLISHED, pageable);
        } else {
            quizzes = quizRepository.findByStatusOrderByUpvoteCountDesc(QuizStatus.PUBLISHED, pageable);
        }

        return quizzes.map(quiz -> {
            boolean hasAttempted = user != null && attemptService.hasUserAttemptedQuiz(quiz, user);
            return quizMapper.toResponse(quiz, hasAttempted);
        });
    }

    @Transactional
    public QuizResponseDTO publishQuiz(Long quizId, User user) {
        Quiz quiz = quizValidationService.findQuizOrThrow(quizId);
        quizValidationService.verifyUserAuthorization(quiz, user);

        if (quiz.getStatus() != QuizStatus.DRAFT) {
            throw new IllegalArgumentException("Only DRAFT quizzes can be published");
        }
        if(quiz.getQuestions().isEmpty()) {
            throw new IllegalArgumentException("You can't publish empty quiz");
        }

        quiz.setStatus(QuizStatus.PUBLISHED);
        Quiz publishedQuiz = quizRepository.save(quiz);

        return quizMapper.toResponse(publishedQuiz);
    }
}
