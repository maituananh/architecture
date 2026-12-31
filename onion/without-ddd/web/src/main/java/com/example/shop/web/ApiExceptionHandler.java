package com.example.shop.web;

import com.example.shop.domain.service.ConcurrentModificationException;
import com.example.shop.application.PaymentUnavailableException;
import com.example.shop.domain.model.exception.IdempotencyKeyReusedException;
import com.example.shop.domain.model.exception.InsufficientStockException;
import com.example.shop.domain.model.exception.InvalidOrderStateException;
import com.example.shop.domain.model.exception.OrderEmptyException;
import com.example.shop.domain.model.exception.OrderLineNotFoundException;
import com.example.shop.domain.model.exception.OrderNotEditableException;
import com.example.shop.domain.model.exception.OrderNotFoundException;
import com.example.shop.domain.model.exception.ProductAlreadyExistsException;
import com.example.shop.domain.model.exception.ProductDiscontinuedException;
import com.example.shop.domain.model.exception.ProductNotFoundException;
import com.example.shop.domain.model.exception.OrderTotalLimitExceededException;
import com.example.shop.domain.model.exception.QuantityLimitExceededException;
import com.example.shop.domain.model.exception.ShopException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import org.springframework.context.MessageSourceResolvable;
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
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    /** Theo RFC 9457: "lỗi này không có trang mô tả riêng, xem status và detail là đủ". */
    private static final URI NO_SPECIFIC_TYPE = URI.create("about:blank");

    /** Một trường sai trong request. */
    public record InvalidField(String field, String message) {}

    @ExceptionHandler(ShopException.class)
    public ProblemDetail handleBusinessRule(ShopException e) {
        return problem(codeOf(e), e.getMessage());
    }

    @ExceptionHandler(PaymentDeclinedException.class)
    ProblemDetail handlePaymentDeclined(PaymentDeclinedException e) {
        return problem(ErrorCode.PAYMENT_DECLINED, e.getMessage());
    }

    @ExceptionHandler(PaymentUnavailableException.class)
    public ProblemDetail handlePaymentUnavailable(PaymentUnavailableException e) {
        logger.warn("Không gọi được cổng thanh toán", e);
        return problem(
                ErrorCode.PAYMENT_UNAVAILABLE, "Cổng thanh toán đang gặp sự cố. Vui lòng thử lại.");
    }

    /** Hai request cùng sửa một dữ liệu. */
    @ExceptionHandler(ConcurrentModificationException.class)
    public ProblemDetail handleConcurrentModification(ConcurrentModificationException e) {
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

    /**
     * Cố ý không có nhánh default. {@link ShopException} là sealed, nên thêm lỗi nghiệp vụ mới mà quên
     * chọn mã thì không biên dịch được.
     */
    private static ErrorCode codeOf(ShopException exception) {
        return switch (exception) {
            case IdempotencyKeyReusedException e -> ErrorCode.IDEMPOTENCY_KEY_REUSED;
            case InsufficientStockException e -> ErrorCode.INSUFFICIENT_STOCK;
            case InvalidOrderStateException e -> ErrorCode.INVALID_ORDER_STATE;
            case OrderEmptyException e -> ErrorCode.ORDER_EMPTY;
            case OrderLineNotFoundException e -> ErrorCode.ORDER_LINE_NOT_FOUND;
            case OrderNotEditableException e -> ErrorCode.ORDER_NOT_EDITABLE;
            case OrderNotFoundException e -> ErrorCode.ORDER_NOT_FOUND;
            case ProductAlreadyExistsException e -> ErrorCode.PRODUCT_ALREADY_EXISTS;
            case ProductDiscontinuedException e -> ErrorCode.PRODUCT_DISCONTINUED;
            case ProductNotFoundException e -> ErrorCode.PRODUCT_NOT_FOUND;
            case QuantityLimitExceededException e -> ErrorCode.QUANTITY_LIMIT_EXCEEDED;
            case OrderTotalLimitExceededException e -> ErrorCode.ORDER_TOTAL_LIMIT_EXCEEDED;
        };
    }

    private static ProblemDetail problem(ErrorCode code, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(code.status(), detail);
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
