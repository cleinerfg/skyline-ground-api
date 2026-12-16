package com.skylineground.shared.exception;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.UUID;

@Slf4j
@Getter
public class AppException extends RuntimeException {

    private final transient ErrorCode errorCode;

    protected AppException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public static AppException invalidJson() {
        return new AppException(ErrorCode.INVALID_JSON, "The provided JSON is invalid");
    }

    public static AppException invalidParam() {
        return new AppException(ErrorCode.INVALID_PARAM, "The provided param is invalid");
    }

    public static AppException invalidQueryParams() {
        return new AppException(ErrorCode.INVALID_QUERY_PARAMS, "The provided query params is invalid");
    }

    public static AppException validationFail() {
        return new AppException(ErrorCode.VALIDATION_FAIL, "The data provided is invalid.");
    }

    public static AppException resourceNotFound(String resource, UUID id) {
        return new AppException(ErrorCode.RESOURCE_NOT_FOUND,
                "The %s with identifier '%s' was not found".formatted(resource, id));
    }

    public static AppException resourceNotFound(
            String resource,
            String id1Name,
            UUID id1,
            String id2Name,
            UUID id2) {
        return new AppException(ErrorCode.RESOURCE_NOT_FOUND,
                "The %s with identifiers: (%s) '%s' and (%s) '%s' was not found"
                        .formatted(resource, id1Name, id1, id2Name, id2)
        );
    }

    public static AppException invalidPeriod(String startPeriod, String endPeriod) {
        return new AppException(ErrorCode.INVALID_PERIOD,
                "The period from '%s' to '%s' is not valid".formatted(startPeriod, endPeriod));
    }

    public static AppException systemIntegrity(Exception ex) {
        log.error(ex.getMessage(), ex);
        return new AppException(ErrorCode.SYSTEM_INTEGRITY_ERROR, "System Integrity Violation");
    }

    public static AppException systemIntegrity(Exception ex, String logMessage) {
        log.error(logMessage);
        return systemIntegrity(ex);
    }
}
