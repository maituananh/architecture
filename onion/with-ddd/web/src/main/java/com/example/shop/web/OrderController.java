package com.example.shop.web;

import com.example.shop.ordering.application.OrderApplicationService.AddOrderLinesCommand;
import com.example.shop.ordering.application.OrderApplicationService.Line;
import com.example.shop.web.dto.BulkAddLinesRequest;
import java.util.List;
import com.example.shop.web.dto.AddLineRequest;
import com.example.shop.web.dto.ConfirmOrderRequest;
import com.example.shop.web.dto.CreateOrderRequest;
import com.example.shop.web.dto.PageResponse;
import com.example.shop.ordering.application.OrderApplicationService;
import com.example.shop.ordering.application.OrderApplicationService.AddOrderLineCommand;
import com.example.shop.ordering.application.OrderApplicationService.CancelOrderCommand;
import com.example.shop.ordering.application.OrderApplicationService.ConfirmOrderCommand;
import com.example.shop.ordering.application.OrderApplicationService.ConfirmOrderResult.Confirmed;
import com.example.shop.ordering.application.OrderApplicationService.ConfirmOrderResult.PaymentDeclined;
import com.example.shop.ordering.application.OrderApplicationService.CreateOrderCommand;
import com.example.shop.ordering.application.OrderApplicationService.DeliverOrderCommand;
import com.example.shop.ordering.application.OrderApplicationService.GetOrderQuery;
import com.example.shop.ordering.application.OrderApplicationService.ListOrdersQuery;
import com.example.shop.ordering.application.OrderApplicationService.RemoveOrderLineCommand;
import com.example.shop.ordering.application.OrderApplicationService.ShipOrderCommand;
import com.example.shop.ordering.application.view.OrderSummary;
import com.example.shop.ordering.application.view.OrderView;
import com.example.shop.ordering.domain.OrderStatus;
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

/** Controller chỉ biết interface application service, không biết class nào hiện thực. */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderApplicationService orders;

    public OrderController(OrderApplicationService orders) {
        this.orders = orders;
    }

    @PostMapping
    public ResponseEntity<OrderView> create(@Valid @RequestBody CreateOrderRequest request) {
        OrderView order =
                orders.createOrder(
                        new CreateOrderCommand(
                                request.customerEmail(), request.shippingAddress().toDomain()));
        return ResponseEntity.created(URI.create("/api/orders/" + order.orderNumber()))
                .body(order);
    }

    @GetMapping
    public PageResponse<OrderSummary> list(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return PageResponse.from(orders.listOrders(new ListOrdersQuery(status, page, size)));
    }

    @GetMapping("/{orderNumber}")
    public OrderView get(@PathVariable String orderNumber) {
        return orders.getOrder(new GetOrderQuery(orderNumber));
    }

    @PostMapping("/{orderNumber}/lines")
    public OrderView addLine(
            @PathVariable String orderNumber, @Valid @RequestBody AddLineRequest request) {
        return orders.addLine(
                new AddOrderLineCommand(orderNumber, request.sku(), request.quantity()));
    }

    @PostMapping("/{orderNumber}/lines/bulk")
    public OrderView addLines(
            @PathVariable String orderNumber, @Valid @RequestBody BulkAddLinesRequest request) {
        List<Line> lines =
                request.lines().stream()
                        .map(line -> new Line(line.sku(), line.quantity()))
                        .toList();
        return orders.addLines(new AddOrderLinesCommand(orderNumber, lines));
    }

    @DeleteMapping("/{orderNumber}/lines/{sku}")
    public OrderView removeLine(@PathVariable String orderNumber, @PathVariable String sku) {
        return orders.removeLine(new RemoveOrderLineCommand(orderNumber, sku));
    }

    @PostMapping("/{orderNumber}/confirm")
    public OrderView confirm(
            @PathVariable String orderNumber,
            @RequestHeader("Idempotency-Key") @NotBlank @Size(max = 100) String idempotencyKey,
            @Valid @RequestBody ConfirmOrderRequest request) {
        ConfirmOrderCommand command =
                new ConfirmOrderCommand(orderNumber, idempotencyKey, request.paymentToken());
        return switch (orders.confirm(command)) {
            case Confirmed(OrderView order) -> order;
            case PaymentDeclined(String number, String reason) ->
                    throw new PaymentDeclinedException(number, reason);
        };
    }

    @PostMapping("/{orderNumber}/ship")
    public OrderView ship(@PathVariable String orderNumber) {
        return orders.ship(new ShipOrderCommand(orderNumber));
    }

    @PostMapping("/{orderNumber}/deliver")
    public OrderView deliver(@PathVariable String orderNumber) {
        return orders.deliver(new DeliverOrderCommand(orderNumber));
    }

    @PostMapping("/{orderNumber}/cancel")
    public OrderView cancel(@PathVariable String orderNumber) {
        return orders.cancel(new CancelOrderCommand(orderNumber));
    }
}
