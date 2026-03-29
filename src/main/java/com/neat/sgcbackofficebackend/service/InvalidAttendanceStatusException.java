package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.entity.AttendanceStatus;

public class InvalidAttendanceStatusException extends RuntimeException {

    public InvalidAttendanceStatusException(AttendanceStatus current, String message) {
        super(message + " (current=" + current + ")");
    }
}
