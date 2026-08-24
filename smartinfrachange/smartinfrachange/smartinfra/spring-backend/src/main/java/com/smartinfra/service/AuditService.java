package com.smartinfra.service;

import com.smartinfra.dto.AuditDTO;

import java.util.List;

public interface AuditService {
    List<AuditDTO.Response> list(int limit);
}
