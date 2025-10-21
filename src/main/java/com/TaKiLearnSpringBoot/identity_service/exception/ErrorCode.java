package com.TaKiLearnSpringBoot.identity_service.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
@Getter
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(9999, "Uncategotized error", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_TYPING(1001, "WRONG IN YOUR CODE", HttpStatus.BAD_REQUEST),
    USER_EXISTED(1002, "User existed", HttpStatus.BAD_REQUEST),
    USERNAME_INVALID(1003, "Username must be at least {min} characters", HttpStatus.BAD_REQUEST),
    PASSWORD_INVALID(1004, "Password must be at least {min} characters", HttpStatus.BAD_REQUEST),
    USER_NOT_EXISTED(1005, "User not existed", HttpStatus.NOT_FOUND),
    UNAUTHENTICATED(1006, "User not authenticated", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZE(1007, "You do not have permission", HttpStatus.FORBIDDEN),
    INVALID_DOB(1008, "Your age must be at least {min}", HttpStatus.BAD_REQUEST),

    NAME_NULL(2001, "Tên null", HttpStatus.BAD_REQUEST),
    NAME_EMPTY(2002, "Tên trống", HttpStatus.BAD_REQUEST),
    NAME_SHORT(2003, "Tên ngắn", HttpStatus.BAD_REQUEST),
    INVALID_NAME_CHAR(2004, "Tên chứa ký tự không hợp lệ", HttpStatus.BAD_REQUEST),
    WHITESPACE_ERROR(2005, "Khoảng trắng", HttpStatus.BAD_REQUEST),
    INVALID_EMAIL_FORMAT(2006, "Email sai định dạng", HttpStatus.BAD_REQUEST),
    EMAIL_EMPTY(2007, "Email trống", HttpStatus.BAD_REQUEST),

    ROUND_DOWN(3001, "rounded down",HttpStatus.BAD_REQUEST),
    ROUND_UP(3002, "rounded up",HttpStatus.BAD_REQUEST),

    INVALID_SHOWTIME_ID(4001, "Invalid showtime ID", HttpStatus.BAD_REQUEST),
    SHOWTIME_FULL(4002, "Showtime full", HttpStatus.BAD_REQUEST),

    TOO_MANY_SEATS_SELECTED(5001, "Too many seats selected", HttpStatus.BAD_REQUEST),
    SEAT_ALREADY_BOOKED(5002, "Seat already booked", HttpStatus.BAD_REQUEST),
    SHOWTIME_NOT_FOUND(5003, "Showtime not found", HttpStatus.NOT_FOUND),
    INVALID_SEAT_ID(5004, "Invalid seat ID", HttpStatus.BAD_REQUEST);
    ;
    private int code;
    private String message;
    private HttpStatusCode statusCode;

    ErrorCode(int code, String message, HttpStatusCode statusCode) {
        this.message = message;
        this.code = code;
        this.statusCode = statusCode;
    }

}

