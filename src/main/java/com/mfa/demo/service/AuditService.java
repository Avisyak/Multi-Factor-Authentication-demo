package com.mfa.demo.service;

import com.mfa.demo.entity.AuditLog;
import com.mfa.demo.entity.User;

import java.util.List;

public interface AuditService {

    void log(User user, AuditLog.EventType eventType, String detail, String ipAddress);

    List<AuditLog> getLogsForUser(String username);
}
