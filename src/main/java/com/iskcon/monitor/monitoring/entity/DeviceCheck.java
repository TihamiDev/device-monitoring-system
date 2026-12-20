package com.iskcon.monitor.monitoring.entity;

import com.iskcon.monitor.device.entity.Device;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "device_checks")
public class DeviceCheck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id", nullable = false)
    private Device device;

    @Column(name = "checked_at", nullable = false)
    private LocalDateTime checkedAt;

    @Column(nullable = false)
    private boolean reachable;

    @Column(name = "response_time_ms")
    private Long responseTimeMs;

    @Column(name = "error_message", length = 500)
    private String errorMessage;

    protected DeviceCheck() {
    }

    public DeviceCheck(
            Device device,
            boolean reachable,
            Long responseTimeMs,
            String errorMessage
    ) {
        this.device = device;
        this.reachable = reachable;
        this.responseTimeMs = responseTimeMs;
        this.errorMessage = errorMessage;
    }

    @PrePersist
    protected void onCreate() {
        if (checkedAt == null) {
            checkedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Device getDevice() {
        return device;
    }

    public LocalDateTime getCheckedAt() {
        return checkedAt;
    }

    public boolean isReachable() {
        return reachable;
    }

    public Long getResponseTimeMs() {
        return responseTimeMs;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}