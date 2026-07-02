package com.hemant.commandflow.device.controller;

import com.hemant.commandflow.device.dto.CreateDeviceRequest;
import com.hemant.commandflow.device.dto.DeviceResponse;
import com.hemant.commandflow.device.dto.PagedDeviceResponse;
import com.hemant.commandflow.device.dto.UpdateDeviceRequest;
import com.hemant.commandflow.device.enums.DeviceStatus;
import com.hemant.commandflow.device.enums.DeviceType;
import com.hemant.commandflow.device.service.DeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Device API", description = "Device CRUD operations")
public class DeviceController {

    private final DeviceService deviceService;

    @Operation(summary = "Register a new device", description = "Creates a new device and returns the created resource")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Device created successfully", content = @Content(schema = @Schema(implementation = DeviceResponse.class))),
            @ApiResponse(responseCode = "409", description = "Device already exists")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeviceResponse registerDevice(@Valid @RequestBody CreateDeviceRequest request) {
        log.info("Received request to register device for deviceId={}", request.getDeviceId());
        DeviceResponse response = deviceService.registerDevice(request);
        log.info("Successfully registered device for deviceId={}", request.getDeviceId());
        return response;
    }

    @Operation(summary = "List devices", description = "Returns a paginated list of devices with optional filtering, sorting, and pagination")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Devices retrieved successfully", content = @Content(schema = @Schema(implementation = DeviceResponse.class)))
    })
    @GetMapping
    public PagedDeviceResponse getAllDevices(
            @Parameter(description = "Page number to retrieve", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page", example = "10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Field to sort by", example = "deviceName") @RequestParam(defaultValue = "deviceName") String sortBy,
            @Parameter(description = "Sort direction", example = "asc") @RequestParam(defaultValue = "asc") String direction,
            @Parameter(description = "Filter by device name") @RequestParam(required = false) String deviceName,
            @Parameter(description = "Filter by device type") @RequestParam(required = false) DeviceType deviceType,
            @Parameter(description = "Filter by device status") @RequestParam(required = false) DeviceStatus status) {

        Sort.Direction sortDirection = Sort.Direction.fromOptionalString(direction)
                .orElse(Sort.Direction.ASC);

        log.info("Received request to list devices page={}, size={}, sortBy={}, direction={}, deviceName={}, deviceType={}, status={}",
                page, size, sortBy, direction, deviceName, deviceType, status);

        Sort sort = Sort.by(sortDirection, sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<DeviceResponse> response = deviceService.getAllDevices(deviceName, deviceType, status, pageable);
        log.info("Successfully listed {} devices for page={}, size={}", response.getNumberOfElements(), page, size);
        return PagedDeviceResponse.builder()
                .content(response.getContent())
                .page(response.getNumber())
                .size(response.getSize())
                .totalElements(response.getTotalElements())
                .totalPages(response.getTotalPages())
                .first(response.isFirst())
                .last(response.isLast())
                .build();
    }

    @Operation(summary = "Get a device by ID", description = "Returns a single device by its deviceId")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Device found", content = @Content(schema = @Schema(implementation = DeviceResponse.class))),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    @GetMapping("/{deviceId}")
    public DeviceResponse getDeviceById(@Parameter(description = "Unique device identifier", example = "dev-001") @PathVariable String deviceId) {
        log.info("Received request to fetch device with deviceId={}", deviceId);
        DeviceResponse response = deviceService.getDeviceById(deviceId);
        log.info("Successfully fetched device for deviceId={}", deviceId);
        return response;
    }

    @Operation(summary = "Update an existing device", description = "Updates an existing device and returns the updated resource")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Device updated successfully", content = @Content(schema = @Schema(implementation = DeviceResponse.class))),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    @PutMapping("/{deviceId}")
    public DeviceResponse updateDevice(@Parameter(description = "Unique device identifier", example = "dev-001") @PathVariable String deviceId, @Valid @RequestBody UpdateDeviceRequest request) {
        log.info("Received request to update device for deviceId={}", deviceId);
        DeviceResponse response = deviceService.updateDevice(deviceId, request);
        log.info("Successfully updated device for deviceId={}", deviceId);
        return response;
    }

    @Operation(summary = "Delete a device", description = "Deletes a device by its deviceId")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Device deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    @DeleteMapping("/{deviceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDevice(@Parameter(description = "Unique device identifier", example = "dev-001") @PathVariable String deviceId) {
        log.info("Received request to delete device for deviceId={}", deviceId);
        deviceService.deleteDevice(deviceId);
        log.info("Successfully deleted device for deviceId={}", deviceId);
    }
}