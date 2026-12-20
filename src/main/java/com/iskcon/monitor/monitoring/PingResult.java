package com.iskcon.monitor.monitoring;

public record PingResult(
        boolean reachable,
        Long responseTimeMs
) {}