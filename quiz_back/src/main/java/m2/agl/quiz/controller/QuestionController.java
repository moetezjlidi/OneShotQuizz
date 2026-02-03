package m2.agl.quiz.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import m2.agl.quiz.dto.question.CreateQuestionRequestDTO;
import m2.agl.quiz.dto.question.QuestionResponseDTO;
import m2.agl.quiz.security.CustomUserDetails;
import m2.agl.quiz.service.QuestionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes/{quizId}/questions")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
@Slf4j
public class QuestionController {

    private final QuestionService questionService;

    @PostMapping
    public ResponseEntity<QuestionResponseDTO> addQuestion(
            @PathVariable Long quizId,
            @RequestBody CreateQuestionRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("[IN] POST /api/quizzes/{}/questions - User: {}, Request: {}", quizId, userDetails.getUsername(),
                request);
        QuestionResponseDTO response = questionService.addQuestion(quizId, request, userDetails.getUser());
        log.info("[OUT] POST /api/quizzes/{}/questions - Response: {}", quizId, response);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<QuestionResponseDTO>> getQuestions(@PathVariable Long quizId) {
        log.info("[IN] GET /api/quizzes/{}/questions", quizId);
        List<QuestionResponseDTO> questions = questionService.getQuestionsByQuiz(quizId);
        log.info("[OUT] GET /api/quizzes/{}/questions - Found {} questions", quizId, questions.size());
        return ResponseEntity.ok(questions);
    }

    @PutMapping("/{questionId}")
    public ResponseEntity<QuestionResponseDTO> updateQuestion(
            @PathVariable Long quizId,
            @PathVariable Long questionId,
            @RequestBody CreateQuestionRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("[IN] PUT /api/quizzes/{}/questions/{} - User: {}, Request: {}", quizId, questionId,
                userDetails.getUsername(), request);
        QuestionResponseDTO response = questionService.updateQuestion(quizId, questionId, request,
                userDetails.getUser());
        log.info("[OUT] PUT /api/quizzes/{}/questions/{} - Response: {}", quizId, questionId, response);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{questionId}")
    public ResponseEntity<Void> deleteQuestion(
            @PathVariable Long quizId,
            @PathVariable Long questionId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("[IN] DELETE /api/quizzes/{}/questions/{} - User: {}", quizId, questionId, userDetails.getUsername());
        questionService.deleteQuestion(quizId, questionId, userDetails.getUser());
        log.info("[OUT] DELETE /api/quizzes/{}/questions/{} - Successfully deleted", quizId, questionId);
        return ResponseEntity.noContent().build();
    }
}
