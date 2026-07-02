package com.hemant.commandflow.device.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hemant.commandflow.device.dto.CreateDeviceRequest;
import com.hemant.commandflow.device.dto.DeviceResponse;
import com.hemant.commandflow.device.dto.UpdateDeviceRequest;
import com.hemant.commandflow.device.enums.DeviceStatus;
import com.hemant.commandflow.device.enums.DeviceType;
import com.hemant.commandflow.device.exception.DeviceAlreadyExistsException;
import com.hemant.commandflow.device.exception.DeviceNotFoundException;
import com.hemant.commandflow.device.service.DeviceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DeviceController.class)
@Import(com.hemant.commandflow.device.config.GlobalExceptionHandler.class)
class DeviceControllerMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private DeviceService deviceService;

    private DeviceResponse deviceResponse;

    @BeforeEach
    void setUp() {
        deviceResponse = DeviceResponse.builder()
                .id(1L)
                .deviceId("dev-001")
                .deviceName("Living Room TV")
                .deviceType(DeviceType.SMART_TV)
                .firmwareVersion("1.0.0")
                .ipAddress("192.168.1.10")
                .status(DeviceStatus.ONLINE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void postRegisterDevice_shouldReturnCreatedDevice() throws Exception {
        CreateDeviceRequest request = new CreateDeviceRequest();
        request.setDeviceId("dev-001");
        request.setDeviceName("Living Room TV");
        request.setDeviceType(DeviceType.SMART_TV);
        request.setFirmwareVersion("1.0.0");
        request.setIpAddress("192.168.1.10");

        when(deviceService.registerDevice(any(CreateDeviceRequest.class))).thenReturn(deviceResponse);

        mockMvc.perform(post("/api/v1/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.deviceId").value("dev-001"))
                .andExpect(jsonPath("$.deviceName").value("Living Room TV"));

        verify(deviceService, times(1)).registerDevice(any(CreateDeviceRequest.class));
    }

    @Test
    void postRegisterDevice_shouldReturnBadRequest_whenValidationFails() throws Exception {
        CreateDeviceRequest request = new CreateDeviceRequest();
        request.setDeviceId("");

        mockMvc.perform(post("/api/v1/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(deviceService, times(0)).registerDevice(any(CreateDeviceRequest.class));
    }

    @Test
    void postRegisterDevice_shouldReturnConflict_whenDeviceAlreadyExists() throws Exception {
        CreateDeviceRequest request = new CreateDeviceRequest();
        request.setDeviceId("dev-001");
        request.setDeviceName("Living Room TV");
        request.setDeviceType(DeviceType.SMART_TV);
        request.setFirmwareVersion("1.0.0");
        request.setIpAddress("192.168.1.10");

        when(deviceService.registerDevice(any(CreateDeviceRequest.class)))
                .thenThrow(new DeviceAlreadyExistsException("Device already exists"));

        mockMvc.perform(post("/api/v1/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Device already exists"));
    }

    @Test
    void getDevices_shouldReturnPagedDeviceList() throws Exception {
        when(deviceService.getAllDevices(any(), any(), any(), any(Pageable.class)))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(List.of(deviceResponse), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/v1/devices")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "deviceName")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].deviceId").value("dev-001"));

        verify(deviceService, times(1)).getAllDevices(any(), any(), any(), any(Pageable.class));
    }

    @Test
    void getDeviceById_shouldReturnDevice() throws Exception {
        when(deviceService.getDeviceById("dev-001")).thenReturn(deviceResponse);

        mockMvc.perform(get("/api/v1/devices/dev-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deviceId").value("dev-001"));

        verify(deviceService, times(1)).getDeviceById("dev-001");
    }

    @Test
    void getDeviceById_shouldReturnNotFound_whenMissing() throws Exception {
        when(deviceService.getDeviceById("missing")).thenThrow(new DeviceNotFoundException("Device not found"));

        mockMvc.perform(get("/api/v1/devices/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Device not found"));
    }

    @Test
    void putUpdateDevice_shouldReturnUpdatedDevice() throws Exception {
        UpdateDeviceRequest request = new UpdateDeviceRequest();
        request.setDeviceName("Updated TV");
        request.setStatus(DeviceStatus.OFFLINE);

        when(deviceService.updateDevice(eq("dev-001"), any(UpdateDeviceRequest.class))).thenReturn(deviceResponse);

        mockMvc.perform(put("/api/v1/devices/dev-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deviceId").value("dev-001"));

        verify(deviceService, times(1)).updateDevice(eq("dev-001"), any(UpdateDeviceRequest.class));
    }

    @Test
    void deleteDevice_shouldReturnNoContent() throws Exception {
        doNothing().when(deviceService).deleteDevice("dev-001");

        mockMvc.perform(delete("/api/v1/devices/dev-001"))
                .andExpect(status().isNoContent());

        verify(deviceService, times(1)).deleteDevice("dev-001");
    }
}
