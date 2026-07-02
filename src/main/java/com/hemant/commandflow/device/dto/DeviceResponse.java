package com.hemant.commandflow.device.dto;

import com.hemant.commandflow.device.enums.DeviceStatus;
import com.hemant.commandflow.device.enums.DeviceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceResponse {

    private Long id;
    private String deviceId;
    private String deviceName;
    private DeviceType deviceType;
    private String firmwareVersion;
    private String ipAddress;
    private DeviceStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
