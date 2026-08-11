package dev.naresh.loanservice.repository;

import dev.naresh.loanservice.entity.UnderwritingAudit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UnderwritingAuditRepository extends JpaRepository<UnderwritingAudit,Long> {
}
