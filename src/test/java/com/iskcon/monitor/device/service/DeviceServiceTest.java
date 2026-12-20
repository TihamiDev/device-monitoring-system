package com.iskcon.monitor.device.service;

import com.iskcon.monitor.common.exception.DeviceNotFoundException;
import com.iskcon.monitor.common.exception.DuplicateDeviceException;
import com.iskcon.monitor.device.dto.DeviceRequest;
import com.iskcon.monitor.device.entity.Device;
import com.iskcon.monitor.device.entity.DeviceType;
import com.iskcon.monitor.device.repository.DeviceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeviceServiceTest {

    @Mock
    private DeviceRepository deviceRepository;

    @InjectMocks
    private DeviceService deviceService;

    private DeviceRequest request;

    @BeforeEach
    void setUp() {
        request = new DeviceRequest(
                "Test Printer",
                "192.0.2.20",
                DeviceType.PRINTER,
                "Test Office",
                true,
                300
        );
    }

    @Test
    void registerDevice_shouldSaveDevice() {
        when(deviceRepository.existsByIpAddress(request.ipAddress()))
                .thenReturn(false);

        when(deviceRepository.save(any(Device.class)))
                .thenAnswer(invocation -> {
                    Device device = invocation.getArgument(0);
                    return device;
                });

        Device result = null;

        assertDoesNotThrow(() -> deviceService.registerDevice(request));

        verify(deviceRepository).save(any(Device.class));
    }

    @Test
    void registerDevice_shouldRejectDuplicateIp() {
        when(deviceRepository.existsByIpAddress(request.ipAddress()))
                .thenReturn(true);

        assertThrows(
                DuplicateDeviceException.class,
                () -> deviceService.registerDevice(request)
        );

        verify(deviceRepository, never()).save(any(Device.class));
    }

    @Test
    void getDeviceById_shouldThrowWhenNotFound() {
        when(deviceRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                DeviceNotFoundException.class,
                () -> deviceService.getDeviceById(99L)
        );
    }
}
