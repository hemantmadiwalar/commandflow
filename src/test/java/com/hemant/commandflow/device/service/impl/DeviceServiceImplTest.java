package com.hemant.commandflow.device.service.impl;

import com.hemant.commandflow.device.dto.CreateDeviceRequest;
import com.hemant.commandflow.device.dto.DeviceResponse;
import com.hemant.commandflow.device.dto.UpdateDeviceRequest;
import com.hemant.commandflow.device.entity.Device;
import com.hemant.commandflow.device.enums.DeviceStatus;
import com.hemant.commandflow.device.enums.DeviceType;
import com.hemant.commandflow.device.exception.DeviceAlreadyExistsException;
import com.hemant.commandflow.device.exception.DeviceNotFoundException;
import com.hemant.commandflow.device.mapper.DeviceMapper;
import com.hemant.commandflow.device.repository.DeviceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeviceServiceImplTest {

    @Mock
    private DeviceRepository deviceRepository;

    @Mock
    private DeviceMapper deviceMapper;

    @InjectMocks
    private DeviceServiceImpl deviceService;

    private CreateDeviceRequest createRequest;
    private Device device;
    private DeviceResponse deviceResponse;

    @BeforeEach
    void setUp() {
        createRequest = new CreateDeviceRequest();
        createRequest.setDeviceId("dev-001");
        createRequest.setDeviceName("Living Room TV");
        createRequest.setDeviceType(DeviceType.SMART_TV);
        createRequest.setFirmwareVersion("1.0.0");
        createRequest.setIpAddress("192.168.1.10");

        device = Device.builder()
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

        deviceResponse = DeviceResponse.builder()
                .id(1L)
                .deviceId("dev-001")
                .deviceName("Living Room TV")
                .deviceType(DeviceType.SMART_TV)
                .firmwareVersion("1.0.0")
                .ipAddress("192.168.1.10")
                .status(DeviceStatus.ONLINE)
                .createdAt(device.getCreatedAt())
                .updatedAt(device.getUpdatedAt())
                .build();
    }

    @Test
    void registerDevice_shouldSaveAndReturnResponse_whenDeviceDoesNotExist() {
        when(deviceRepository.findByDeviceId("dev-001")).thenReturn(Optional.empty());
        when(deviceMapper.toEntity(createRequest)).thenReturn(device);
        when(deviceRepository.save(any(Device.class))).thenReturn(device);
        when(deviceMapper.toResponse(device)).thenReturn(deviceResponse);

        DeviceResponse response = deviceService.registerDevice(createRequest);

        assertNotNull(response);
        assertEquals("dev-001", response.getDeviceId());
        assertEquals(DeviceStatus.ONLINE, response.getStatus());
        verify(deviceRepository).save(any(Device.class));
    }

    @Test
    void registerDevice_shouldThrow_whenDeviceAlreadyExists() {
        when(deviceRepository.findByDeviceId("dev-001")).thenReturn(Optional.of(device));

        assertThrows(DeviceAlreadyExistsException.class, () -> deviceService.registerDevice(createRequest));
    }

    @Test
    void getDeviceById_shouldReturnResponse_whenFound() {
        when(deviceRepository.findByDeviceId("dev-001")).thenReturn(Optional.of(device));
        when(deviceMapper.toResponse(device)).thenReturn(deviceResponse);

        DeviceResponse response = deviceService.getDeviceById("dev-001");

        assertNotNull(response);
        assertEquals("dev-001", response.getDeviceId());
    }

    @Test
    void getDeviceById_shouldThrow_whenMissing() {
        when(deviceRepository.findByDeviceId("missing")).thenReturn(Optional.empty());

        assertThrows(DeviceNotFoundException.class, () -> deviceService.getDeviceById("missing"));
    }

    @Test
    void getAllDevices_withPageable_shouldReturnPagedResponses() {
        Pageable pageable = PageRequest.of(0, 2, Sort.by(Sort.Direction.ASC, "deviceName"));
        Page<Device> page = new PageImpl<>(List.of(device), pageable, 1);
        when(deviceRepository.findAll(pageable)).thenReturn(page);
        when(deviceMapper.toResponse(device)).thenReturn(deviceResponse);

        Page<DeviceResponse> result = deviceService.getAllDevices(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("dev-001", result.getContent().get(0).getDeviceId());
    }

    @Test
    void getAllDevices_withFilters_shouldReturnFilteredPagedResponses() {
        Pageable pageable = PageRequest.of(0, 2);
        Page<Device> page = new PageImpl<>(List.of(device), pageable, 1);
        when(deviceRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);
        when(deviceMapper.toResponse(device)).thenReturn(deviceResponse);

        Page<DeviceResponse> result = deviceService.getAllDevices("living", DeviceType.SMART_TV, DeviceStatus.ONLINE, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("dev-001", result.getContent().get(0).getDeviceId());

        ArgumentCaptor<Specification<Device>> specificationCaptor = ArgumentCaptor.forClass(Specification.class);
        verify(deviceRepository).findAll(specificationCaptor.capture(), any(Pageable.class));
        assertNotNull(specificationCaptor.getValue());
    }

    @Test
    void updateDevice_shouldUpdateOnlyProvidedFieldsAndPersist() {
        UpdateDeviceRequest request = new UpdateDeviceRequest();
        request.setDeviceName("Updated TV");
        request.setStatus(DeviceStatus.OFFLINE);

        when(deviceRepository.findByDeviceId("dev-001")).thenReturn(Optional.of(device));
        when(deviceRepository.save(any(Device.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(deviceMapper.toResponse(any(Device.class))).thenReturn(deviceResponse);

        DeviceResponse response = deviceService.updateDevice("dev-001", request);

        assertNotNull(response);
        assertEquals("Updated TV", device.getDeviceName());
        assertEquals(DeviceStatus.OFFLINE, device.getStatus());
        verify(deviceRepository).save(any(Device.class));
    }

    @Test
    void updateDevice_shouldThrow_whenDeviceDoesNotExist() {
        UpdateDeviceRequest request = new UpdateDeviceRequest();
        when(deviceRepository.findByDeviceId("missing")).thenReturn(Optional.empty());

        assertThrows(DeviceNotFoundException.class, () -> deviceService.updateDevice("missing", request));
    }

    @Test
    void deleteDevice_shouldDeleteExistingDevice() {
        when(deviceRepository.findByDeviceId("dev-001")).thenReturn(Optional.of(device));

        deviceService.deleteDevice("dev-001");

        verify(deviceRepository).delete(device);
    }

    @Test
    void deleteDevice_shouldThrow_whenDeviceDoesNotExist() {
        when(deviceRepository.findByDeviceId("missing")).thenReturn(Optional.empty());

        assertThrows(DeviceNotFoundException.class, () -> deviceService.deleteDevice("missing"));
    }

    @Test
    void getAllDevices_withoutPageable_shouldReturnAllResponses() {
        when(deviceRepository.findAll()).thenReturn(List.of(device));
        when(deviceMapper.toResponse(device)).thenReturn(deviceResponse);

        var result = deviceService.getAllDevices();

        assertEquals(1, result.size());
        assertEquals("dev-001", result.get(0).getDeviceId());
        verify(deviceRepository).findAll();
    }
}
