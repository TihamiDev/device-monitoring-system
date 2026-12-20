
package com.iskcon.monitor.monitoring.repository;

import com.iskcon.monitor.monitoring.entity.DeviceCheck;
import org.springframework.data.jpa.repository.JpaRepository;
import com.iskcon.monitor.device.entity.Device;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface DeviceCheckRepository
        extends JpaRepository<DeviceCheck, Long> {

    @Query(value = """
            SELECT d.*
            FROM devices d
            LEFT JOIN (
                SELECT device_id, MAX(checked_at) AS last_checked_at
                FROM device_checks
                GROUP BY device_id
            ) latest ON latest.device_id = d.id
            WHERE d.monitoring_enabled = TRUE
              AND (
                  latest.last_checked_at IS NULL
                  OR latest.last_checked_at <=
                     CURRENT_TIMESTAMP -
                     (d.check_interval_seconds * INTERVAL '1 second')
              )
            """, nativeQuery = true)
    List<Device> findDevicesDueForCheck();

    List<DeviceCheck> findByDeviceIdOrderByCheckedAtDesc(
            Long deviceId,
            Pageable pageable
    );
}
