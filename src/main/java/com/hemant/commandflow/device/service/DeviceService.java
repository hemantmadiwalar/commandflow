package com.hemant.commandflow.device.service;

import com.hemant.commandflow.device.dto.CreateDeviceRequest;
import com.hemant.commandflow.device.dto.DeviceResponse;
import com.hemant.commandflow.device.dto.UpdateDeviceRequest;
import com.hemant.commandflow.device.enums.DeviceStatus;
import com.hemant.commandflow.device.enums.DeviceType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface DeviceService {

    DeviceResponse registerDevice(CreateDeviceRequest request);

    List<DeviceResponse> getAllDevices();

    Page<DeviceResponse> getAllDevices(Pageable pageable);

    Page<DeviceResponse> getAllDevices(String deviceName, DeviceType deviceType, DeviceStatus status, Pageable pageable);

    DeviceResponse getDeviceById(String deviceId);

    DeviceResponse updateDevice(String deviceId, UpdateDeviceRequest request);

    void deleteDevice(String deviceId);

}