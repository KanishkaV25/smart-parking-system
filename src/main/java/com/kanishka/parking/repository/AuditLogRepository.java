package com.kanishka.parking.repository;

import com.kanishka.parking.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findAllByOrderByCreatedAtDesc();

    List<AuditLog> findTop10ByActionInOrderByCreatedAtDesc(List<String> actions);
}
