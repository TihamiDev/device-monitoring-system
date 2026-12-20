package com.iskcon.monitor.monitoring.dto;
import java.time.LocalDateTime;
import org.springframework.data.domain.PageRequest;
import java.util.List;

public record DeviceCheckResponse(
        Long checkId,
        Long deviceId,
        LocalDateTime checkedAt,
        boolean reachable,
        Long responseTimeMs,
        String errorMessage
) {}