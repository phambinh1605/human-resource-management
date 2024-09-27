package com.rm.commonlibrary.enums;


import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(9999, "Uncategorized exception!", HttpStatus.INTERNAL_SERVER_ERROR),
    KEY_INVALID(1000, "Key invalid!", HttpStatus.BAD_REQUEST),
    USER_EXISTED(1002, "User existed!", HttpStatus.BAD_REQUEST),
    USERNAME_INVALID(1003, "Username must be at least {min} characters!", HttpStatus.BAD_REQUEST),
    PASSWORD_INVALID(1004, "Password must be at least {min} characters!", HttpStatus.BAD_REQUEST),
    USER_NOT_FOUND(1005, "User not found!", HttpStatus.NOT_FOUND),
    PROFILE_NOT_FOUND(1006, "Profile not found!", HttpStatus.NOT_FOUND),
    UNAUTHENTICATED(1007, "Unauthenticated! Password or username may incorrect", HttpStatus.UNAUTHORIZED),
    LOCKED(1008, "Your account has been locked!", HttpStatus.FORBIDDEN),
    UNAUTHORIZED(1009, "You do not have access permission!", HttpStatus.FORBIDDEN),
    ROLE_NOT_FOUND(1010, "Cannot found the role", HttpStatus.BAD_REQUEST),
    PROJECT_NOT_FOUND(1011, "Cannot found project", HttpStatus.BAD_REQUEST),
    DEPARTMENT_NOT_FOUND(1011, "Cannot found project", HttpStatus.BAD_REQUEST);
    ErrorCode(int code, String message, HttpStatusCode httpStatusCode){
        this.code = code;
        this.message = message;
        this.httpStatusCode = httpStatusCode;
    }
    private int code;
    private String message;
    private HttpStatusCode httpStatusCode;

}
