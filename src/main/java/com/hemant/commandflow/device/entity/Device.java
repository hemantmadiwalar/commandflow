package com.hemant.commandflow.device.entity;

import com.hemant.commandflow.device.enums.DeviceStatus;
import com.hemant.commandflow.device.enums.DeviceType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "devices")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String deviceId;

    @Column(nullable = false)
    private String deviceName;

    @Enumerated(EnumType.STRING)
    private DeviceType deviceType;

    private String firmwareVersion;

    private String ipAddress;

    @Enumerated(EnumType.STRING)
    private DeviceStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}