package com.rm.profile_service.utils;

public enum ErrorApp {
    SUCCESS(200, "msg.success"),
    BAD_REQUEST(400, "msg.bad.request"),
    BAD_REQUEST_PATH(400, "msg.bad.request.path"),
    UNAUTHORIZED(401, "msg.unauthorized"),
    FORBIDDEN(403, "msg.access.denied"),
    NOT_FOUND(404, "msg.not.found"),
    INTERNAL_SERVER(500, "msg.internal.server"),
    CURRENT_RECORD_CAN_NOT_DELETE(4025, "msg.used.deleted"),
    CURRENT_RECORD_CAN_NOT_UPDATE(4026, "msg.used.deleted");

    private final int code;
    private final String description;

    ErrorApp(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public int getCode() {
        return code;
    }
}
