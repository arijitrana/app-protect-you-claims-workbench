package com.protectyou.claimsworkbench.exception;

import com.protectyou.claimsworkbench.dto.ExceptionResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.springframework.http.HttpStatus.*;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ExceptionResponseDto<String>> handleAccessDeniedException(AccessDeniedException ex) {
        ExceptionResponseDto<String> responseDto =
                ExceptionResponseDto.<String>builder()
                        .error("Authorization Required")
                        .message(ex.getMessage())
                        .timestamp(LocalDateTime.now(ZoneId.systemDefault()))
                        .build();
        return ResponseEntity.status(FORBIDDEN).body(responseDto);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ExceptionResponseDto<String>> handleBadCredentialsException(BadCredentialsException ex) {
        ExceptionResponseDto<String> responseDto =
                ExceptionResponseDto.<String>builder()
                        .error("Authentication Failed")
                        .message(ex.getMessage())
                        .timestamp(LocalDateTime.now(ZoneId.systemDefault()))
                        .build();
        return ResponseEntity.status(UNAUTHORIZED).body(responseDto);
    }

    /**
     * Handles BindException for validation errors
     * This method captures validation errors thrown by the @Valid annotation
     *
     * @param ex the exception containing validation errors
     * @return a ResponseEntity with a list of error messages
     */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<ExceptionResponseDto<List<String>>> handleBindException(BindException ex) {
        ExceptionResponseDto<List<String>> responseDto =
                ExceptionResponseDto.<List<String>>builder()
                        .error("Validation Error")
                        .message(ex.getBindingResult()
                                .getAllErrors()
                                .stream()
                                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                                .toList())
                        .timestamp(LocalDateTime.now(ZoneId.systemDefault()))
                        .build();
        return ResponseEntity.badRequest().body(responseDto);
    }

    /**
     * Handles a change based on data that is no longer current
     */
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ExceptionResponseDto<String>> handleConflictException(ConflictException ex) {
        ExceptionResponseDto<String> responseDto =
                ExceptionResponseDto.<String>builder()
                        .error("Conflict")
                        .message(ex.getMessage())
                        .timestamp(LocalDateTime.now(ZoneId.systemDefault()))
                        .build();
        return ResponseEntity.status(CONFLICT).body(responseDto);
    }

    /**
     * Handles two users saving the same record at the same moment
     */
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ExceptionResponseDto<String>> handleOptimisticLockingFailure(ObjectOptimisticLockingFailureException ex) {
        ExceptionResponseDto<String> responseDto =
                ExceptionResponseDto.<String>builder()
                        .error("Conflict")
                        .message("This record was changed by someone else. Reload it and try again.")
                        .timestamp(LocalDateTime.now(ZoneId.systemDefault()))
                        .build();
        return ResponseEntity.status(CONFLICT).body(responseDto);
    }

    /**
     * Handles uploads above spring.servlet.multipart.max-file-size
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ExceptionResponseDto<String>> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException ex) {
        ExceptionResponseDto<String> responseDto =
                ExceptionResponseDto.<String>builder()
                        .error("File Too Large")
                        .message("The file is larger than 10 MB")
                        .timestamp(LocalDateTime.now(ZoneId.systemDefault()))
                        .build();
        return ResponseEntity.status(CONTENT_TOO_LARGE).body(responseDto);
    }

    /**
     * Handles an upload without a file
     */
    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ExceptionResponseDto<String>> handleMissingServletRequestPartException(MissingServletRequestPartException ex) {
        ExceptionResponseDto<String> responseDto =
                ExceptionResponseDto.<String>builder()
                        .error("Invalid Arguments")
                        .message("'%s' is required".formatted(ex.getRequestPartName()))
                        .timestamp(LocalDateTime.now(ZoneId.systemDefault()))
                        .build();
        return ResponseEntity.badRequest().body(responseDto);
    }

    /**
     * Handles features that are not built yet
     */
    @ExceptionHandler(UnsupportedOperationException.class)
    public ResponseEntity<ExceptionResponseDto<String>> handleUnsupportedOperationException(
            UnsupportedOperationException ex) {
        ExceptionResponseDto<String> responseDto =
                ExceptionResponseDto.<String>builder()
                        .error("Not Implemented")
                        .message(ex.getMessage())
                        .timestamp(LocalDateTime.now(ZoneId.systemDefault()))
                        .build();
        return ResponseEntity.status(NOT_IMPLEMENTED).body(responseDto);
    }

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ExceptionResponseDto<String>> handleCustomException(CustomException ex) {
        ExceptionResponseDto<String> responseDto =
                ExceptionResponseDto.<String>builder()
                        .error("Invalid Arguments")
                        .message(ex.getMessage())
                        .timestamp(LocalDateTime.now(ZoneId.systemDefault()))
                        .build();
        return ResponseEntity.badRequest().body(responseDto);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionResponseDto<String>> handleException(Exception ex) {
        log.info("{}", ex.getMessage(), ex);
        ExceptionResponseDto<String> responseDto =
                ExceptionResponseDto.<String>builder()
                        .error("General Error")
                        .message("Facing issues while processing your request")
                        .timestamp(LocalDateTime.now(ZoneId.systemDefault()))
                        .build();
        return ResponseEntity.status(INTERNAL_SERVER_ERROR).body(responseDto);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ExceptionResponseDto<String>> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex) {
        ExceptionResponseDto<String> responseDto =
                ExceptionResponseDto.<String>builder()
                        .error("Http Message Not Readable")
                        .message(ex.getMessage())
                        .timestamp(LocalDateTime.now(ZoneId.systemDefault()))
                        .build();
        return ResponseEntity.badRequest().body(responseDto);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ExceptionResponseDto<String>> handleHttpRequestMethodNotSupportedException(
            HttpRequestMethodNotSupportedException ex) {
        ExceptionResponseDto<String> responseDto =
                ExceptionResponseDto.<String>builder()
                        .error("Http Request Not Supported")
                        .message(ex.getMessage())
                        .timestamp(LocalDateTime.now(ZoneId.systemDefault()))
                        .build();
        return ResponseEntity.badRequest().body(responseDto);
    }

    /**
     * Handles request values of the wrong type, such as an unknown claim status
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ExceptionResponseDto<String>> handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException ex) {
        ExceptionResponseDto<String> responseDto =
                ExceptionResponseDto.<String>builder()
                        .error("Invalid Arguments")
                        .message("Invalid value for '%s'".formatted(ex.getName()))
                        .timestamp(LocalDateTime.now(ZoneId.systemDefault()))
                        .build();
        return ResponseEntity.badRequest().body(responseDto);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ExceptionResponseDto<String>> handleNotFoundException(NotFoundException ex) {
        ExceptionResponseDto<String> responseDto =
                ExceptionResponseDto.<String>builder()
                        .error("Not Found")
                        .message(ex.getMessage())
                        .timestamp(LocalDateTime.now(ZoneId.systemDefault()))
                        .build();
        return ResponseEntity.status(NOT_FOUND).body(responseDto);
    }

}
