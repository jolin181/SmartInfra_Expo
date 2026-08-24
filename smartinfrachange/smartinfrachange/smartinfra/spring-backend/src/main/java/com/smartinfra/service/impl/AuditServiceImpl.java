package com.smartinfra.service.impl;

import com.smartinfra.model.AuditLog;
import com.smartinfra.dto.AuditDTO;
import com.smartinfra.repository.AuditLogRepository;
import com.smartinfra.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    @Override
    public List<AuditDTO.Response> list(int limit) {
        // Replicate: AuditLog.find().sort({ createdAt: -1 }).limit(Math.min(limit, 100))
        int clampedLimit = Math.min(Math.max(limit, 1), 100);
        return auditLogRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, clampedLimit))
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private AuditDTO.Response toResponse(AuditLog log) {
        AuditDTO.Response r = new AuditDTO.Response();
        r.setId(log.getId());
        r.setAction(log.getAction());
        r.setPerformedBy(log.getPerformedBy());
        r.setUserId(log.getUserId());
        r.setDetails(log.getDetails());
        r.setCreatedAt(log.getCreatedAt());
        r.setUpdatedAt(log.getUpdatedAt());
        return r;
    }
}
