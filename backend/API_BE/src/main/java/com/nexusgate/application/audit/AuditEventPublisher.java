package com.nexusgate.application.audit;

import com.nexusgate.domain.audit.AuditLog;

public interface AuditEventPublisher {

	void publish(AuditLog auditLog);
}
