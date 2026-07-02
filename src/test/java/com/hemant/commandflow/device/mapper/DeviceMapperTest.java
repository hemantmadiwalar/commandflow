package com.hemant.commandflow.device.mapper;

import com.hemant.commandflow.device.dto.CreateDeviceRequest;
import com.hemant.commandflow.device.dto.DeviceResponse;
import com.hemant.commandflow.device.entity.Device;
import com.hemant.commandflow.device.enums.DeviceStatus;
import com.hemant.commandflow.device.enums.DeviceType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class DeviceMapperTest {

    private final DeviceMapper deviceMapper = new DeviceMapper();

    @Test
    void toEntity_mapsCreateRequestToDevice() {
        CreateDeviceRequest request = new CreateDeviceRequest();
        request.setDeviceId("dev-001");
        request.setDeviceName("Sensor-1");
        request.setDeviceType(DeviceType.SMART_TV);
        request.setFirmwareVersion("1.0.0");
        request.setIpAddress("192.168.1.10");

        Device device = deviceMapper.toEntity(request);

        assertNotNull(device);
        assertEquals("dev-001", device.getDeviceId());
        assertEquals("Sensor-1", device.getDeviceName());
        assertEquals(DeviceType.SMART_TV, device.getDeviceType());
        assertEquals("1.0.0", device.getFirmwareVersion());
        assertEquals("192.168.1.10", device.getIpAddress());
    }

    @Test
    void toResponse_mapsDeviceToResponse() {
        Device device = Device.builder()
                .id(1L)
                .deviceId("dev-002")
                .deviceName("Hub")
                .deviceType(DeviceType.ROUTER)
                .firmwareVersion("2.0.0")
                .ipAddress("10.0.0.2")
                .status(DeviceStatus.ONLINE)
                .build();

        DeviceResponse response = deviceMapper.toResponse(device);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("dev-002", response.getDeviceId());
        assertEquals("Hub", response.getDeviceName());
        assertEquals(DeviceType.ROUTER, response.getDeviceType());
        assertEquals(DeviceStatus.ONLINE, response.getStatus());
    }
}
