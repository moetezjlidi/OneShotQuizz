package m2.agl.quiz.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Data
@Table(name = "app_user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_known_ips", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "ip_address")
    private Set<String> knownIps = new HashSet<>();

    @OneToMany(mappedBy = "creator")
    private List<Quiz> createdQuizzes;
}
