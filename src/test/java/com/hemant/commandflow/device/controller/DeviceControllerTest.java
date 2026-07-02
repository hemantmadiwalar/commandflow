package com.hemant.commandflow.device.controller;

import com.hemant.commandflow.device.dto.CreateDeviceRequest;
import com.hemant.commandflow.device.dto.DeviceResponse;
import com.hemant.commandflow.device.dto.PagedDeviceResponse;
import com.hemant.commandflow.device.dto.UpdateDeviceRequest;
import com.hemant.commandflow.device.enums.DeviceStatus;
import com.hemant.commandflow.device.enums.DeviceType;
import com.hemant.commandflow.device.service.DeviceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeviceControllerTest {

    @Mock
    private DeviceService deviceService;

    @InjectMocks
    private DeviceController deviceController;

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
    void registerDevice_shouldDelegateToService() {
        CreateDeviceRequest request = new CreateDeviceRequest();
        request.setDeviceId("dev-001");
        request.setDeviceName("Living Room TV");
        request.setDeviceType(DeviceType.SMART_TV);

        when(deviceService.registerDevice(any(CreateDeviceRequest.class))).thenReturn(deviceResponse);

        DeviceResponse response = deviceController.registerDevice(request);

        assertNotNull(response);
        assertEquals("dev-001", response.getDeviceId());
        verify(deviceService).registerDevice(request);
    }

    @Test
    void getAllDevices_shouldReturnPagedResponse() {
        Pageable pageable = PageRequest.of(0, 2, Sort.by("deviceName"));
        Page<DeviceResponse> page = new PageImpl<>(List.of(deviceResponse), pageable, 1);
        when(deviceService.getAllDevices(any(), any(), any(), any(Pageable.class))).thenReturn(page);

        PagedDeviceResponse result = deviceController.getAllDevices(0, 2, "deviceName", "asc", null, null, null);

        assertEquals(1, result.getTotalElements());
        assertEquals("dev-001", result.getContent().get(0).getDeviceId());
        verify(deviceService).getAllDevices(any(), any(), any(), any(Pageable.class));
    }

    @Test
    void getDeviceById_shouldDelegateToService() {
        when(deviceService.getDeviceById("dev-001")).thenReturn(deviceResponse);

        DeviceResponse response = deviceController.getDeviceById("dev-001");

        assertNotNull(response);
        assertEquals("dev-001", response.getDeviceId());
        verify(deviceService).getDeviceById("dev-001");
    }

    @Test
    void updateDevice_shouldDelegateToService() {
        UpdateDeviceRequest request = new UpdateDeviceRequest();
        request.setDeviceName("Updated");
        when(deviceService.updateDevice(eq("dev-001"), any(UpdateDeviceRequest.class))).thenReturn(deviceResponse);

        DeviceResponse response = deviceController.updateDevice("dev-001", request);

        assertNotNull(response);
        verify(deviceService).updateDevice("dev-001", request);
    }

    @Test
    void deleteDevice_shouldDelegateToService() {
        deviceController.deleteDevice("dev-001");

        verify(deviceService).deleteDevice("dev-001");
    }
}
