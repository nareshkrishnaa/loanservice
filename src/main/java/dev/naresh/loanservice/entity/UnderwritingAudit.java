package dev.naresh.loanservice.entity;

import dev.naresh.loanservice.enums.Operation;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class UnderwritingAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="underwriting_id",nullable = false)
    private Underwriting underwriting;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Operation operation;

    @Column(nullable = false)
    private LocalDateTime loggedAt;

    @Column(nullable = false)
    private String performedBy;

    @PrePersist
    public void prePersist() {
        loggedAt = LocalDateTime.now();
    }
}
