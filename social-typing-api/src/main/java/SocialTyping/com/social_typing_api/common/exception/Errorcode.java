package SocialTyping.com.social_typing_api.common.exception;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.HttpStatus;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public enum Errorcode {
    // USER ENUM
    USER_EXISTED(1001, "User already existed",  HttpStatus.BAD_REQUEST ),
    USER_NOT_FOUND(1002, "User not found", HttpStatus.BAD_REQUEST),
    UNAUTHENTICATED(1003, "Unauthenticated", HttpStatus.UNAUTHORIZED),
    INVALID_TOKEN(1004, "Invalid token", HttpStatus.UNAUTHORIZED),


    //ROLE ENUM
    ROLE_EXISTED(2001, "ROLE_ALREADY_EXISTED", HttpStatus.BAD_REQUEST),
    ROLE_NOT_FOUND(2002, "ROLE_NOT_FOUND", HttpStatus.BAD_REQUEST),

    //SERVER
    UNCATEGORIZED_ERROR(9999, "Uncategorized error", HttpStatus.INTERNAL_SERVER_ERROR),


    ;
    Errorcode(int code, String message, HttpStatusCode statusCode ){
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }
    int code;
    String message;
    HttpStatusCode statusCode;
}
