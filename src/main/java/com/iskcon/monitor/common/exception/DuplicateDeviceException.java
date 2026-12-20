package com.iskcon.monitor.common.exception;

public class DuplicateDeviceException extends RuntimeException {

    public DuplicateDeviceException(String ipAddress) {
        super("A device with IP address " + ipAddress + " already exists");
    }
}