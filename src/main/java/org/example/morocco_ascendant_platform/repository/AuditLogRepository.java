package org.example.morocco_ascendant_platform.repository;

import org.example.morocco_ascendant_platform.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}
