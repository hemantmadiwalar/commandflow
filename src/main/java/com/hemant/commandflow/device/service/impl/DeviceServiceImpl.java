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
import com.hemant.commandflow.device.service.DeviceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@Slf4j
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepository deviceRepository;
    private final DeviceMapper deviceMapper;

    public DeviceServiceImpl(DeviceRepository deviceRepository, DeviceMapper deviceMapper) {
        this.deviceRepository = deviceRepository;
        this.deviceMapper = deviceMapper;
    }

    @Override
    public DeviceResponse registerDevice(CreateDeviceRequest request) {
        log.info("Registering device with deviceId={}", request.getDeviceId());

        deviceRepository.findByDeviceId(request.getDeviceId())
                .ifPresent(existing -> {
                    log.warn("Duplicate device registration attempt for deviceId={}", request.getDeviceId());
                    throw new DeviceAlreadyExistsException(
                            "Device with deviceId " + request.getDeviceId() + " already exists");
                });

        LocalDateTime now = LocalDateTime.now();

        Device device = deviceMapper.toEntity(request);
        device.setStatus(DeviceStatus.ONLINE);
        device.setCreatedAt(now);
        device.setUpdatedAt(now);

        Device savedDevice = deviceRepository.save(device);
        log.info("Device registered successfully with deviceId={}", savedDevice.getDeviceId());

        return deviceMapper.toResponse(savedDevice);
    }

    @Override
    public List<DeviceResponse> getAllDevices() {
        List<DeviceResponse> devices = deviceRepository.findAll().stream()
                .map(deviceMapper::toResponse)
                .toList();
        log.info("Successfully retrieved {} devices", devices.size());
        return devices;
    }

    @Override
    public Page<DeviceResponse> getAllDevices(Pageable pageable) {
        log.debug("Fetching paged devices with pageable={}", pageable);
        Page<DeviceResponse> devices = deviceRepository.findAll(pageable)
                .map(deviceMapper::toResponse);
        log.info("Successfully retrieved paged devices pageNumber={}, pageSize={}, totalElements={}",
                pageable.getPageNumber(), pageable.getPageSize(), devices.getTotalElements());
        return devices;
    }

    @Override
    public Page<DeviceResponse> getAllDevices(String deviceName, DeviceType deviceType, DeviceStatus status, Pageable pageable) {
        Specification<Device> specification = Specification.unrestricted();

        if (deviceName != null && !deviceName.isBlank()) {
            String pattern = "%" + deviceName.toLowerCase(Locale.ROOT) + "%";
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("deviceName")), pattern));
        }

        if (deviceType != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("deviceType"), deviceType));
        }

        if (status != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("status"), status));
        }

        log.debug("Fetching filtered devices with filters deviceName={}, deviceType={}, status={}, pageable={}",
                deviceName, deviceType, status, pageable);
        Page<DeviceResponse> devices = deviceRepository.findAll(specification, pageable)
                .map(deviceMapper::toResponse);
        log.info("Successfully retrieved filtered devices pageNumber={}, pageSize={}, totalElements={}",
                pageable.getPageNumber(), pageable.getPageSize(), devices.getTotalElements());
        return devices;
    }

    @Override
    public DeviceResponse getDeviceById(String deviceId) {
        log.info("Fetching device with deviceId={}", deviceId);
        Device device = deviceRepository.findByDeviceId(deviceId)
                .orElseThrow(() -> {
                    log.warn("Device not found for deviceId={}", deviceId);
                    return new DeviceNotFoundException("Device not found with deviceId: " + deviceId);
                });

        return deviceMapper.toResponse(device);
    }

    @Override
    public DeviceResponse updateDevice(String deviceId, UpdateDeviceRequest request) {
        log.info("Updating device with deviceId={}", deviceId);
        Device existingDevice = deviceRepository.findByDeviceId(deviceId)
                .orElseThrow(() -> {
                    log.warn("Attempted update for missing device deviceId={}", deviceId);
                    return new DeviceNotFoundException("Device not found with deviceId: " + deviceId);
                });

        if (request.getDeviceName() != null && !request.getDeviceName().isBlank()) {
            existingDevice.setDeviceName(request.getDeviceName());
        }

        if (request.getFirmwareVersion() != null && !request.getFirmwareVersion().isBlank()) {
            existingDevice.setFirmwareVersion(request.getFirmwareVersion());
        }

        if (request.getStatus() != null) {
            existingDevice.setStatus(request.getStatus());
        }

        existingDevice.setUpdatedAt(LocalDateTime.now());

        Device updatedDevice = deviceRepository.save(existingDevice);
        log.info("Device updated successfully with deviceId={}", updatedDevice.getDeviceId());
        return deviceMapper.toResponse(updatedDevice);
    }

    @Override
    public void deleteDevice(String deviceId) {
        log.info("Deleting device with deviceId={}", deviceId);
        Device existingDevice = deviceRepository.findByDeviceId(deviceId)
                .orElseThrow(() -> {
                    log.warn("Attempted delete for missing device deviceId={}", deviceId);
                    return new DeviceNotFoundException("Device not found with deviceId: " + deviceId);
                });

        deviceRepository.delete(existingDevice);
        log.info("Device deleted successfully with deviceId={}", deviceId);
    }
}