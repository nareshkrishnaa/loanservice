package dev.naresh.loanservice.repository;

import dev.naresh.loanservice.entity.Underwriting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UnderwritingRepository extends JpaRepository<Underwriting,Long> {
    Optional<Underwriting> findByFilePath(String filePath);
    @Query("SELECT u FROM Underwriting u WHERE u.status = 'ACTIVE'")
    Optional<Underwriting> findActiveUnderwriting();
}
