package m2.agl.quiz.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import m2.agl.quiz.dto.quiz.*;
import m2.agl.quiz.model.CategoryType;

import m2.agl.quiz.model.User;
import m2.agl.quiz.security.CustomUserDetails;
import m2.agl.quiz.service.AttemptService;
import m2.agl.quiz.service.QuizService;
import m2.agl.quiz.service.QuizTakingService;
import m2.agl.quiz.service.QuizVoteService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/quizzes")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
@Slf4j
public class QuizController {

    private final QuizService quizService;
    private final QuizTakingService quizTakingService;
    private final QuizVoteService quizVoteService;
    private final AttemptService attemptService;

    @PostMapping
    public ResponseEntity<QuizResponseDTO> createQuiz(
            @RequestBody CreateQuizRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("[IN] POST /api/quizzes - User: {}, Request: {}", userDetails.getUsername(), request);
        QuizResponseDTO response = quizService.createQuiz(request, userDetails.getUser());
        log.info("[OUT] POST /api/quizzes - Response: {}", response);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuizResponseDTO> getQuizById(@PathVariable Long id) {
        log.info("[IN] GET /api/quizzes/{}", id);
        QuizResponseDTO response = quizService.getQuizById(id);
        log.info("[OUT] GET /api/quizzes/{} - Response: {}", id, response);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-quizzes")
    public ResponseEntity<Page<QuizResponseDTO>> getMyQuizzes(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam int page,
            @RequestParam int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<QuizResponseDTO> quizzes = quizService.getQuizzesByUser(userDetails.getUser(), pageable);
        return ResponseEntity.ok(quizzes);
    }

    @GetMapping("")
    public ResponseEntity<Page<QuizResponseDTO>> getQuizzesByCategory(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(required = false) CategoryType category,
            @RequestParam int page,
            @RequestParam int size) {
        Pageable pageable = PageRequest.of(page, size);
        User user = (userDetails != null) ? userDetails.getUser() : null;
        Page<QuizResponseDTO> quizzes = quizService.getQuizzesByCategory(category, pageable, user);

        return ResponseEntity.ok(quizzes);
    }

    @PatchMapping("/{id}/publish")
    public ResponseEntity<QuizResponseDTO> publishQuiz(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("[IN] PATCH /api/quizzes/{}/publish - User: {}", id, userDetails.getUsername());
        QuizResponseDTO response = quizService.publishQuiz(id, userDetails.getUser());
        log.info("[OUT] PATCH /api/quizzes/{}/publish - Response: {}", id, response);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/take")
    public ResponseEntity<QuizTakeDTO> getQuizForTaking(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("[IN] GET /api/quizzes/{}/take - User: {}", id, userDetails.getUsername());
        QuizTakeDTO response = quizTakingService.getQuizForTaking(id, userDetails.getUser());
        log.info("[OUT] GET /api/quizzes/{}/take - Response: Quiz with {} questions", id, response.totalQuestions());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/submit")
    public ResponseEntity<QuizResultDTO> submitQuiz(
            @RequestBody QuizSubmissionDTO submission,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("[IN] POST /api/quizzes/submit - QuizId: {}, User: {}, Answers: {}",
                submission.quizId(), userDetails.getUsername(), submission.answers().size());
        QuizResultDTO result = quizTakingService.submitQuiz(submission, userDetails.getUser());
        log.info("[OUT] POST /api/quizzes/submit - Score: {}/{} ({}%)",
                result.correctAnswers(), result.totalQuestions(), result.scorePercentage());
        return ResponseEntity.ok(result);
    }

        @GetMapping("/attempts")
        public ResponseEntity<Page<AttemptDTO>> getUserAttempts(
                @AuthenticationPrincipal CustomUserDetails userDetails,
                @RequestParam(defaultValue = "0") int page,
                @RequestParam(defaultValue = "5") int size
        ) {
            log.info("[IN] GET /api/quizzes/attempts - User: {} | page={} size={}",
                    userDetails.getUsername(), page, size);

            Page<AttemptDTO> attempts =
                    attemptService.getUserAttempts(
                            userDetails.getUser(),
                            PageRequest.of(page, size)
                    );

            log.info("[OUT] GET /api/quizzes/attempts - TotalElements: {}",
                    attempts.getTotalElements());

            return ResponseEntity.ok(attempts);
        }

    @GetMapping("/attempts/{id}")
    public ResponseEntity<AttemptDetailDTO> getAttemptDetail(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("[IN] GET /api/quizzes/attempts/{} - User: {}", id, userDetails.getUsername());
        AttemptDetailDTO attempt = attemptService.getAttemptDetail(id, userDetails.getUser());
        log.info("[OUT] GET /api/quizzes/attempts/{} - Quiz: {}", id, attempt.quizTitle());
        return ResponseEntity.ok(attempt);
    }

    @PostMapping("/{quizId}/upvote")
    public ResponseEntity<Boolean> toggleUpvote(
            @PathVariable Long quizId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        boolean upvoted = quizVoteService.toggleUpvote(quizId, userDetails.getUser());
        return ResponseEntity.ok(upvoted);
    }
    
    @GetMapping("/{quizId}/has-upvoted")
    public ResponseEntity<Boolean> hasUserUpvoted(
            @PathVariable Long quizId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        boolean hasVoted = quizVoteService.hasUserVoted(quizId, userDetails.getUser().getId());
        return ResponseEntity.ok(hasVoted);
    }
}
