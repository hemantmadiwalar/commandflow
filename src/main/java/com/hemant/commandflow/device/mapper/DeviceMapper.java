package com.hemant.commandflow.device.mapper;

import com.hemant.commandflow.device.dto.CreateDeviceRequest;
import com.hemant.commandflow.device.dto.DeviceResponse;
import com.hemant.commandflow.device.entity.Device;
import org.springframework.stereotype.Component;

@Component
public class DeviceMapper {

    public Device toEntity(CreateDeviceRequest request) {
        return Device.builder()
                .deviceId(request.getDeviceId())
                .deviceName(request.getDeviceName())
                .deviceType(request.getDeviceType())
                .firmwareVersion(request.getFirmwareVersion())
                .ipAddress(request.getIpAddress())
                .build();
    }

    public DeviceResponse toResponse(Device device) {
        return DeviceResponse.builder()
                .id(device.getId())
                .deviceId(device.getDeviceId())
                .deviceName(device.getDeviceName())
                .deviceType(device.getDeviceType())
                .firmwareVersion(device.getFirmwareVersion())
                .ipAddress(device.getIpAddress())
                .status(device.getStatus())
                .createdAt(device.getCreatedAt())
                .updatedAt(device.getUpdatedAt())
                .build();
    }
}
