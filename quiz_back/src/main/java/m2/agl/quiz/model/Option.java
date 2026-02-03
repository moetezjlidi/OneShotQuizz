package m2.agl.quiz.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "question_option")
public class Option {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String text;

    private boolean isCorrect;

    @ManyToOne
    @JoinColumn(name = "question_id")
    private Question question;
}
