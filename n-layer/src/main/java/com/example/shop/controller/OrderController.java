package com.example.shop.controller;

import com.example.shop.dto.AddLineRequest;
import com.example.shop.dto.ConfirmOrderRequest;
import com.example.shop.dto.CreateOrderRequest;
import com.example.shop.dto.OrderResponse;
import com.example.shop.dto.OrderSummaryResponse;
import com.example.shop.dto.PageResponse;
import com.example.shop.entity.OrderStatus;
import com.example.shop.error.BusinessException;
import com.example.shop.error.ErrorCode;
import com.example.shop.service.ConfirmOrderResult.Confirmed;
import com.example.shop.service.ConfirmOrderResult.PaymentDeclined;
import com.example.shop.service.ConfirmOrderService;
import com.example.shop.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    private final ConfirmOrderService confirmOrderService;

    public OrderController(OrderService orderService, ConfirmOrderService confirmOrderService) {
        this.orderService = orderService;
        this.confirmOrderService = confirmOrderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        OrderResponse order = orderService.create(request);
        return ResponseEntity.created(URI.create("/api/orders/" + order.orderNumber())).body(order);
    }

    @GetMapping
    public PageResponse<OrderSummaryResponse> list(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return orderService.list(status, page, size);
    }

    @GetMapping("/{orderNumber}")
    public OrderResponse get(@PathVariable String orderNumber) {
        return orderService.get(orderNumber);
    }

    @PostMapping("/{orderNumber}/lines")
    public OrderResponse addLine(
            @PathVariable String orderNumber, @Valid @RequestBody AddLineRequest request) {
        return orderService.addLine(orderNumber, request);
    }

    @DeleteMapping("/{orderNumber}/lines/{sku}")
    public OrderResponse removeLine(@PathVariable String orderNumber, @PathVariable String sku) {
        return orderService.removeLine(orderNumber, sku);
    }

    @PostMapping("/{orderNumber}/confirm")
    public OrderResponse confirm(
            @PathVariable String orderNumber,
            @RequestHeader("Idempotency-Key") @NotBlank @Size(max = 100) String idempotencyKey,
            @Valid @RequestBody ConfirmOrderRequest request) {
        return switch (confirmOrderService.confirm(
                orderNumber, idempotencyKey, request.paymentToken())) {
            case Confirmed(OrderResponse order) -> order;
            // Tới đây transaction đã commit, nên ném exception không làm mất PAYMENT_FAILED.
            case PaymentDeclined(String number, String reason) ->
                    throw new BusinessException(
                            ErrorCode.PAYMENT_DECLINED,
                            "Đơn " + number + " chưa thanh toán được: " + reason);
        };
    }

    @PostMapping("/{orderNumber}/ship")
    public OrderResponse ship(@PathVariable String orderNumber) {
        return orderService.ship(orderNumber);
    }

    @PostMapping("/{orderNumber}/deliver")
    public OrderResponse deliver(@PathVariable String orderNumber) {
        return orderService.deliver(orderNumber);
    }

    @PostMapping("/{orderNumber}/cancel")
    public OrderResponse cancel(@PathVariable String orderNumber) {
        return orderService.cancel(orderNumber);
    }
}
