package com.mfa.demo.repository;

import com.mfa.demo.entity.AuditLog;
import com.mfa.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByUserOrderByCreatedAtDesc(User user);

    List<AuditLog> findByEventTypeOrderByCreatedAtDesc(AuditLog.EventType eventType);
}
