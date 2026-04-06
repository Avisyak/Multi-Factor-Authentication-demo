package com.mfa.demo.service.impl;

import com.mfa.demo.entity.AuditLog;
import com.mfa.demo.entity.User;
import com.mfa.demo.exception.UserNotFoundException;
import com.mfa.demo.repository.AuditLogRepository;
import com.mfa.demo.repository.UserRepository;
import com.mfa.demo.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository     userRepository;

    @Override
    @Transactional
    public void log(User user, AuditLog.EventType eventType, String detail, String ipAddress) {
        AuditLog entry = AuditLog.builder()
                .user(user)
                .eventType(eventType)
                .detail(detail)
                .ipAddress(ipAddress)
                .build();
        auditLogRepository.save(entry);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getLogsForUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + username));
        return auditLogRepository.findByUserOrderByCreatedAtDesc(user);
    }
}
