package com.example.base.service.impl;

import com.example.base.dto.DeviceInfo;
import com.example.base.entity.User;
import com.example.base.entity.UserDevices;
import com.example.base.repository.UserDeviceRepository;
import com.example.base.service.UserDeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserDeviceServiceImpl implements UserDeviceService {
    private final UserDeviceRepository userDeviceRepository;

    @Override
    public void registerUserDevice(User user, DeviceInfo deviceInfo) {
        // Early return for invalid cases
        if (user == null || deviceInfo == null ||
                deviceInfo.getFcmToken() == null ||
                deviceInfo.getFcmToken().isEmpty()) {
            return;
        }

        // Check for existing device
        userDeviceRepository.findByUserIdAndFcmToken(user.getId(), deviceInfo.getFcmToken())
                .ifPresentOrElse(
                        device -> updateDeviceIfNeeded(device, deviceInfo),
                        () -> registerNewDevice(user, deviceInfo)
                );
    }

    private void updateDeviceIfNeeded(UserDevices device, DeviceInfo deviceInfo) {
        if (!Objects.equals(device.getDeviceName(), deviceInfo.getDeviceName())) {
            device.setDeviceName(deviceInfo.getDeviceName());
            userDeviceRepository.save(device);
        }
    }

    private void registerNewDevice(User user, DeviceInfo deviceInfo) {
        UserDevices newDevice = new UserDevices();
        newDevice.setUser(user);
        newDevice.setFcmToken(deviceInfo.getFcmToken());
        newDevice.setDeviceName(deviceInfo.getDeviceName());
        userDeviceRepository.save(newDevice);
    }
}

