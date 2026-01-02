package com.example.base.service;

import com.example.base.dto.DeviceInfo;
import com.example.base.entity.User;

public interface UserDeviceService {
    /**
     * Registers a user's device with the provided device information.
     * If the device is already registered, it updates the device name if necessary.
     *
     * @param user        The user to register the device for.
     * @param deviceInfo  The device information containing FCM token and optional device name.
     */
    void registerUserDevice(User user, DeviceInfo deviceInfo);

}

