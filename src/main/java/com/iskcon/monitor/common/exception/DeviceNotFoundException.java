package com.iskcon.monitor.common.exception;

public class DeviceNotFoundException extends RuntimeException {

    public DeviceNotFoundException(Long id) {
        super("Device not found with ID: " + id);
    }
}