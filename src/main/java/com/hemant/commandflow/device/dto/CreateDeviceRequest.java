package com.hemant.commandflow.device.dto;

import com.hemant.commandflow.device.enums.DeviceType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateDeviceRequest {
    @NotBlank
    private String deviceId;
    
    @NotBlank
    private String deviceName;

    @NotNull
    private DeviceType deviceType;

    @NotBlank
    private String firmwareVersion;

    @NotBlank
    private String ipAddress;
}