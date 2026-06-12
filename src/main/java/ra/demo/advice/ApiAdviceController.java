package ra.demo.advice;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import ra.demo.exception.InsufficientBalanceException;
import ra.demo.model.dto.response.ApiDataResponse;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiAdviceController {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiDataResponse<Map<String, String>>> handleMethodArgument(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError fieldError : ex.getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        return new ResponseEntity<>(new ApiDataResponse<>(
                false,
                "Loi xac thuc du lieu",
                null,
                errors,
                HttpStatus.BAD_REQUEST
        ), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiDataResponse<String>> handleHttpMessage(HttpMessageNotReadableException ex) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                false,
                "Loi khong dung dinh dang du lieu",
                null,
                "Sai dinh dang ngay thang!",
                HttpStatus.BAD_REQUEST
        ), HttpStatus.BAD_REQUEST);
    }



    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiDataResponse<String>> handleIllegalArgument(IllegalArgumentException ex) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                false,
                "Du lieu khong hop le",
                null,
                ex.getMessage(),
                HttpStatus.BAD_REQUEST
        ), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiDataResponse<String>> handleIllegalState(IllegalStateException ex) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                false,
                "Xung dot du lieu",
                null,
                ex.getMessage(),
                HttpStatus.CONFLICT
        ), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<ApiDataResponse<String>> handleInsufficientBalance(InsufficientBalanceException ex) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                false,
                "Khong du so du",
                null,
                ex.getMessage(),
                HttpStatus.CONFLICT
        ), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiDataResponse<String>> handleMaxUpload(MaxUploadSizeExceededException ex) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                false,
                "File upload qua lon",
                null,
                "File eKYC khong duoc vuot qua 5MB",
                HttpStatus.BAD_REQUEST
        ), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ApiDataResponse<String>> handleMissingPart(MissingServletRequestPartException ex) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                false,
                "Thieu file upload",
                null,
                "Vui long gui kem idCardFrontFile",
                HttpStatus.BAD_REQUEST
        ), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiDataResponse<String>> handleRuntime(RuntimeException ex) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                false,
                "Loi xu ly he thong",
                null,
                ex.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR
        ), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiDataResponse<String>> handleException(Exception ex) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                false,
                "Loi he thong",
                null,
                "He thong dang gap su co, vui long thu lai sau",
                HttpStatus.INTERNAL_SERVER_ERROR
        ), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
