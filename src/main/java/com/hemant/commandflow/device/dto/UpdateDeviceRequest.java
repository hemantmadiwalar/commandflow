package com.hemant.commandflow.device.dto;

import com.hemant.commandflow.device.enums.DeviceStatus;
import lombok.Data;

@Data
public class UpdateDeviceRequest {

    private String deviceName;
    private String firmwareVersion;
    private DeviceStatus status;
}
