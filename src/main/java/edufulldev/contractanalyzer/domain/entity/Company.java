package edufulldev.contractanalyzer.domain.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Nationalized;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Entity
@Table(name = "companies", schema = "contract_analyzer")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Nationalized
    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "document", nullable = false,
            unique = true, length = 18)
    private String document;

    @Nationalized
    @Column(name = "email", nullable = false, length = 150)
    private String email;

    @Column(name = "created_at", nullable = false,
            updatable = false, columnDefinition = "DATETIME2(3)")
    private Instant createdAt;

    @OneToMany(mappedBy = "company", fetch = FetchType.LAZY)
    private List<Contract> contracts = new ArrayList<>();

    public Company(String name, String document, String email) {
        this.name = name;
        this.document = document;
        this.email = email;
    }

    public void update(String name, String email) {
        this.name = name;
        this.email = email;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }
}