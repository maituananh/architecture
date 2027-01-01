package com.example.shop.controller;

import com.example.shop.error.BusinessException;
import com.example.shop.error.ErrorCode;
import com.example.shop.payment.PaymentUnavailableException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Nơi duy nhất đổi lỗi sang HTTP.
 *
 * <p>Mọi lỗi đều trả về cùng một định dạng, theo chuẩn RFC 9457 (application/problem+json).
 *
 * <p>Class mẫu của MỘT ĐỊNH DẠNG LỖI (chương 3) và TÁCH MỐI BẬN TÂM (chương 4).
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    /** Theo RFC 9457: "lỗi này không có trang mô tả riêng, xem status và detail là đủ". */
    private static final URI NO_SPECIFIC_TYPE = URI.create("about:blank");

    /** Một trường sai trong request. */
    public record InvalidField(String field, String message) {}

    @ExceptionHandler(BusinessException.class)
    public ProblemDetail handleBusinessRule(BusinessException e) {
        return problem(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(PaymentUnavailableException.class)
    public ProblemDetail handlePaymentUnavailable(PaymentUnavailableException e) {
        logger.warn("Không gọi được cổng thanh toán", e);
        return problem(
                ErrorCode.PAYMENT_UNAVAILABLE, "Cổng thanh toán đang gặp sự cố. Vui lòng thử lại.");
    }

    /**
     * Hai request cùng sửa một dữ liệu.
     *
     * <p>Mọi dữ liệu đều được kiểm tra trước khi lưu, nên ràng buộc trong database
     * (DataIntegrityViolationException) cũng chỉ bị vi phạm khi hai request chen nhau.
     */
    @ExceptionHandler({ConcurrencyFailureException.class, DataIntegrityViolationException.class})
    public ProblemDetail handleConcurrentModification(Exception e) {
        logger.warn("Hai request cùng sửa một dữ liệu", e);
        return problem(
                ErrorCode.CONCURRENT_MODIFICATION,
                "Dữ liệu vừa bị người khác thay đổi. Hãy tải lại rồi thử lại.");
    }

    /** Lỗi không lường trước: ghi đầy đủ vào log, nhưng không để lộ chi tiết cho client. */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception e) {
        logger.error("Lỗi không lường trước", e);
        return problem(ErrorCode.INTERNAL_ERROR, "Có lỗi xảy ra ở hệ thống.");
    }

    /** Cố ý không có nhánh default: thêm mã lỗi mới mà quên chọn status thì không biên dịch được. */
    private static HttpStatus statusOf(ErrorCode code) {
        return switch (code) {
            case VALIDATION_FAILED -> HttpStatus.BAD_REQUEST;
            case PAYMENT_DECLINED -> HttpStatus.PAYMENT_REQUIRED;
            case ORDER_NOT_FOUND, ORDER_LINE_NOT_FOUND, PRODUCT_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case ORDER_EMPTY,
                    ORDER_NOT_EDITABLE,
                    INVALID_ORDER_STATE,
                    QUANTITY_LIMIT_EXCEEDED,
                    PRODUCT_ALREADY_EXISTS,
                    PRODUCT_DISCONTINUED,
                    INSUFFICIENT_STOCK,
                    IDEMPOTENCY_KEY_REUSED,
                    CONCURRENT_MODIFICATION ->
                    HttpStatus.CONFLICT;
            case PAYMENT_UNAVAILABLE -> HttpStatus.BAD_GATEWAY;
            case INTERNAL_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }

    private static ProblemDetail problem(ErrorCode code, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(statusOf(code), detail);
        problem.setType(NO_SPECIFIC_TYPE);
        problem.setProperty("code", code);
        return problem;
    }

    // ----- Lỗi do chính Spring phát hiện, trước khi vào tới controller -----

    /** Request body sai: gom mọi trường sai để client sửa một lần là xong. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        List<InvalidField> invalidFields =
                e.getFieldErrors().stream()
                        .map(error -> new InvalidField(error.getField(), error.getDefaultMessage()))
                        .toList();
        return invalidRequest(invalidFields);
    }

    /** Tham số trên URL hoặc header sai. */
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException e,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        List<InvalidField> invalidFields = new ArrayList<>();
        for (ParameterValidationResult result : e.getParameterValidationResults()) {
            for (MessageSourceResolvable error : result.getResolvableErrors()) {
                String field =
                        error instanceof FieldError fieldError
                                ? fieldError.getField()
                                : result.getMethodParameter().getParameterName();
                invalidFields.add(new InvalidField(field, error.getDefaultMessage()));
            }
        }
        return invalidRequest(invalidFields);
    }

    private static ResponseEntity<Object> invalidRequest(List<InvalidField> invalidFields) {
        ProblemDetail problem =
                problem(ErrorCode.VALIDATION_FAILED, "Dữ liệu gửi lên không hợp lệ.");
        problem.setProperty("errors", invalidFields);
        return ResponseEntity.badRequest().body(problem);
    }

    /** Các lỗi còn lại của Spring (JSON hỏng, thiếu header, sai URL...): thêm code cho đủ định dạng. */
    @Override
    protected ResponseEntity<Object> createResponseEntity(
            Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (body instanceof ProblemDetail problem) {
            problem.setType(NO_SPECIFIC_TYPE);
            problem.setProperty("code", codeOf(status));
        }
        return super.createResponseEntity(body, headers, status, request);
    }

    private static String codeOf(HttpStatusCode status) {
        if (status.is5xxServerError()) {
            return ErrorCode.INTERNAL_ERROR.name();
        }
        if (status.isSameCodeAs(HttpStatus.BAD_REQUEST)) {
            return ErrorCode.VALIDATION_FAILED.name();
        }
        return HttpStatus.valueOf(status.value()).name();
    }
}
