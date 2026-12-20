
package com.iskcon.monitor.device.service;

import com.iskcon.monitor.common.exception.DeviceNotFoundException;
import com.iskcon.monitor.common.exception.DuplicateDeviceException;
import com.iskcon.monitor.device.dto.DeviceRequest;
import com.iskcon.monitor.device.dto.DeviceResponse;
import com.iskcon.monitor.device.entity.Device;
import com.iskcon.monitor.device.repository.DeviceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DeviceService {

    private final DeviceRepository deviceRepository;

    public DeviceService(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    public DeviceResponse registerDevice(DeviceRequest request) {

        if (deviceRepository.existsByIpAddress(request.ipAddress())) {
            throw new DuplicateDeviceException(request.ipAddress());
        }

        Device device = new Device();
        mapRequestToEntity(request, device);

        return mapToResponse(deviceRepository.save(device));
    }

    @Transactional(readOnly = true)
    public List<DeviceResponse> getAllDevices() {
        return deviceRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DeviceResponse getDeviceById(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new DeviceNotFoundException(id));

        return mapToResponse(device);
    }

    public DeviceResponse updateDevice(Long id, DeviceRequest request) {

        Device existingDevice = deviceRepository.findById(id)
                .orElseThrow(() -> new DeviceNotFoundException(id));

        if (!existingDevice.getIpAddress().equals(request.ipAddress())
                && deviceRepository.existsByIpAddress(request.ipAddress())) {
            throw new DuplicateDeviceException(request.ipAddress());
        }

        mapRequestToEntity(request, existingDevice);

        return mapToResponse(deviceRepository.save(existingDevice));
    }

    public void deleteDevice(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new DeviceNotFoundException(id));

        deviceRepository.delete(device);
    }

    private void mapRequestToEntity(DeviceRequest request, Device device) {
        device.setName(request.name());
        device.setIpAddress(request.ipAddress());
        device.setDeviceType(request.deviceType());
        device.setLocation(request.location());
        device.setMonitoringEnabled(request.monitoringEnabled());
        device.setCheckIntervalSeconds(
                request.checkIntervalSeconds() != null
                        ? request.checkIntervalSeconds()
                        : 3600
        );
    }

    private DeviceResponse mapToResponse(Device device) {
        return new DeviceResponse(
                device.getId(),
                device.getName(),
                device.getIpAddress(),
                device.getDeviceType(),
                device.getLocation(),
                device.isMonitoringEnabled(),
                device.getCreatedAt(),
                device.getUpdatedAt(),
                device.getCheckIntervalSeconds()
        );
    }
}
