
package com.iskcon.monitor.device.controller;

import com.iskcon.monitor.device.dto.DeviceRequest;
import com.iskcon.monitor.device.dto.DeviceResponse;
import com.iskcon.monitor.device.entity.DeviceType;
import com.iskcon.monitor.device.service.DeviceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DeviceController.class)
class DeviceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeviceService deviceService;

    @Test
    void shouldRegisterDeviceSuccessfully() throws Exception {

        DeviceResponse response = new DeviceResponse(
                1L, "Main Server", "192.0.2.20",
                DeviceType.SERVER, "Server Room", true,
                LocalDateTime.now(), LocalDateTime.now(), 300
        );

        when(deviceService.registerDevice(any(DeviceRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Main Server",
                                    "ipAddress": "192.0.2.20",
                                    "deviceType": "SERVER",
                                    "location": "Server Room",
                                    "monitoringEnabled": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Main Server"))
                .andExpect(jsonPath("$.ipAddress").value("192.0.2.20"))
                .andExpect(jsonPath("$.deviceType").value("SERVER"))
                .andExpect(jsonPath("$.monitoringEnabled").value(true));
    }

    @Test
    void shouldRejectDeviceWithInvalidIpAddress() throws Exception {

        mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Main Server",
                                    "ipAddress": "999.999.999.999",
                                    "deviceType": "SERVER",
                                    "location": "Server Room",
                                    "monitoringEnabled": true
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnAllDevices() throws Exception {

        DeviceResponse device1 = new DeviceResponse(
                1L, "Main Server", "192.0.2.20",
                DeviceType.SERVER, "Server Room", true,
                LocalDateTime.now(), LocalDateTime.now(), 300
        );

        DeviceResponse device2 = new DeviceResponse(
                2L, "Office Printer", "192.0.2.21",
                DeviceType.PRINTER, "Office", true,
                LocalDateTime.now(), LocalDateTime.now(), 3600
        );

        when(deviceService.getAllDevices())
                .thenReturn(List.of(device1, device2));

        mockMvc.perform(get("/api/devices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Main Server"))
                .andExpect(jsonPath("$[1].name").value("Office Printer"));

        verify(deviceService).getAllDevices();
    }

    @Test
    void shouldReturnDeviceById() throws Exception {

        DeviceResponse response = new DeviceResponse(
                1L, "Main Server", "192.0.2.20",
                DeviceType.SERVER, "Server Room", true,
                LocalDateTime.now(), LocalDateTime.now(), 300
        );

        when(deviceService.getDeviceById(1L))
                .thenReturn(response);

        mockMvc.perform(get("/api/devices/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Main Server"))
                .andExpect(jsonPath("$.deviceType").value("SERVER"));

        verify(deviceService).getDeviceById(1L);
    }

    @Test
    void shouldUpdateDeviceSuccessfully() throws Exception {

        DeviceResponse response = new DeviceResponse(
                1L, "Updated Main Server", "192.0.2.20",
                DeviceType.SERVER, "New Server Room", true,
                LocalDateTime.now(), LocalDateTime.now(), 300
        );

        when(deviceService.updateDevice(
                org.mockito.ArgumentMatchers.eq(1L),
                any(DeviceRequest.class)
        )).thenReturn(response);

        mockMvc.perform(put("/api/devices/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Updated Main Server",
                                    "ipAddress": "192.0.2.20",
                                    "deviceType": "SERVER",
                                    "location": "New Server Room",
                                    "monitoringEnabled": true,
                                    "checkIntervalSeconds": 300
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Updated Main Server"))
                .andExpect(jsonPath("$.location").value("New Server Room"));
    }
}
