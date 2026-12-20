package com.iskcon.monitor.device.repository;

import com.iskcon.monitor.device.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DeviceRepository extends JpaRepository<Device, Long> {

    boolean existsByIpAddress(String ipAddress);

    Optional<Device> findByIpAddress(String ipAddress);
}