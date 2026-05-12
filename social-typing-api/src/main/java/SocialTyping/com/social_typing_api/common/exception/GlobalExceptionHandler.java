package SocialTyping.com.social_typing_api.common.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import SocialTyping.com.social_typing_api.common.dto.response.ApiResponse;

@ControllerAdvice
public class GlobalExceptionHandler {

    // Bắt các lỗi ở đáy như server các thứ
    @ExceptionHandler(value = Exception.class)
    ResponseEntity<ApiResponse> handlingException(Exception exception){
        ApiResponse<Void> apiResponse = new ApiResponse<>();
        apiResponse.setCode(Errorcode.UNCATEGORIZED_ERROR.getCode());
        apiResponse.setMessage(Errorcode.UNCATEGORIZED_ERROR.getMessage());
        return ResponseEntity
                .status(Errorcode.UNCATEGORIZED_ERROR.getStatusCode())
                .body(apiResponse);
    }

    @ExceptionHandler(value = AppException.class)
    ResponseEntity<ApiResponse> handlingRuntimeException(AppException exception){
        Errorcode errorcode = exception.getErrorcode();
        ApiResponse apiResponse =  new ApiResponse<>();
        apiResponse.setCode(errorcode.getCode());
        apiResponse.setMessage(errorcode.getMessage());
        return ResponseEntity
                .status(errorcode.getStatusCode())
                .body(apiResponse);
    }
}
