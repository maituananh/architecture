package com.example.shop.adapter.web;

import com.example.shop.adapter.web.dto.AddLineRequest;
import com.example.shop.adapter.web.dto.ConfirmOrderRequest;
import com.example.shop.adapter.web.dto.CreateOrderRequest;
import com.example.shop.adapter.web.dto.OrderResponse;
import com.example.shop.adapter.web.dto.PageResponse;
import com.example.shop.ordering.application.port.in.AddOrderLineUseCase;
import com.example.shop.ordering.application.port.in.AddOrderLineUseCase.AddOrderLineCommand;
import com.example.shop.ordering.application.port.in.CancelOrderUseCase;
import com.example.shop.ordering.application.port.in.CancelOrderUseCase.CancelOrderCommand;
import com.example.shop.ordering.application.port.in.ConfirmOrderUseCase;
import com.example.shop.ordering.application.port.in.ConfirmOrderUseCase.ConfirmOrderCommand;
import com.example.shop.ordering.application.port.in.ConfirmOrderUseCase.ConfirmOrderResult.Confirmed;
import com.example.shop.ordering.application.port.in.ConfirmOrderUseCase.ConfirmOrderResult.PaymentDeclined;
import com.example.shop.ordering.application.port.in.CreateOrderUseCase;
import com.example.shop.ordering.application.port.in.CreateOrderUseCase.CreateOrderCommand;
import com.example.shop.ordering.application.port.in.DeliverOrderUseCase;
import com.example.shop.ordering.application.port.in.DeliverOrderUseCase.DeliverOrderCommand;
import com.example.shop.ordering.application.port.in.GetOrderUseCase;
import com.example.shop.ordering.application.port.in.GetOrderUseCase.GetOrderQuery;
import com.example.shop.ordering.application.port.in.ListOrdersUseCase;
import com.example.shop.ordering.application.port.in.ListOrdersUseCase.ListOrdersQuery;
import com.example.shop.ordering.application.port.in.RemoveOrderLineUseCase;
import com.example.shop.ordering.application.port.in.RemoveOrderLineUseCase.RemoveOrderLineCommand;
import com.example.shop.ordering.application.port.in.ShipOrderUseCase;
import com.example.shop.ordering.application.port.in.ShipOrderUseCase.ShipOrderCommand;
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

/**
 * Mỗi use case một cửa vào riêng, nên danh sách phụ thuộc ở đây khá dài. Đổi lại, nhìn vào constructor
 * là thấy hết những việc controller này làm được.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final CreateOrderUseCase createOrder;
    private final AddOrderLineUseCase addOrderLine;
    private final RemoveOrderLineUseCase removeOrderLine;
    private final ConfirmOrderUseCase confirmOrder;
    private final ShipOrderUseCase shipOrder;
    private final DeliverOrderUseCase deliverOrder;
    private final CancelOrderUseCase cancelOrder;
    private final GetOrderUseCase getOrder;
    private final ListOrdersUseCase listOrders;

    public OrderController(
            CreateOrderUseCase createOrder,
            AddOrderLineUseCase addOrderLine,
            RemoveOrderLineUseCase removeOrderLine,
            ConfirmOrderUseCase confirmOrder,
            ShipOrderUseCase shipOrder,
            DeliverOrderUseCase deliverOrder,
            CancelOrderUseCase cancelOrder,
            GetOrderUseCase getOrder,
            ListOrdersUseCase listOrders) {
        this.createOrder = createOrder;
        this.addOrderLine = addOrderLine;
        this.removeOrderLine = removeOrderLine;
        this.confirmOrder = confirmOrder;
        this.shipOrder = shipOrder;
        this.deliverOrder = deliverOrder;
        this.cancelOrder = cancelOrder;
        this.getOrder = getOrder;
        this.listOrders = listOrders;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        OrderView order =
                createOrder.createOrder(
                        new CreateOrderCommand(
                                request.customerEmail(),
                                request.shippingAddress().toDomain(),
                                request.promotionCode()));
        return ResponseEntity.created(URI.create("/api/orders/" + order.orderNumber()))
                .body(OrderResponse.from(order));
    }

    @GetMapping
    public PageResponse<OrderSummary> list(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return PageResponse.from(listOrders.listOrders(new ListOrdersQuery(status, page, size)));
    }

    @GetMapping("/{orderNumber}")
    public OrderResponse get(@PathVariable String orderNumber) {
        return OrderResponse.from(getOrder.getOrder(new GetOrderQuery(orderNumber)));
    }

    @PostMapping("/{orderNumber}/lines")
    public OrderResponse addLine(
            @PathVariable String orderNumber, @Valid @RequestBody AddLineRequest request) {
        return OrderResponse.from(
                addOrderLine.addLine(
                        new AddOrderLineCommand(
                                orderNumber, request.sku(), request.quantity())));
    }

    @DeleteMapping("/{orderNumber}/lines/{sku}")
    public OrderResponse removeLine(
            @PathVariable String orderNumber, @PathVariable String sku) {
        return OrderResponse.from(
                removeOrderLine.removeLine(new RemoveOrderLineCommand(orderNumber, sku)));
    }

    @PostMapping("/{orderNumber}/confirm")
    public OrderResponse confirm(
            @PathVariable String orderNumber,
            @RequestHeader("Idempotency-Key") @NotBlank @Size(max = 100) String idempotencyKey,
            @Valid @RequestBody ConfirmOrderRequest request) {
        ConfirmOrderCommand command =
                new ConfirmOrderCommand(orderNumber, idempotencyKey, request.paymentToken());
        return switch (confirmOrder.confirm(command)) {
            case Confirmed(OrderView order) -> OrderResponse.from(order);
            case PaymentDeclined(String number, String reason) ->
                    throw new PaymentDeclinedException(number, reason);
        };
    }

    @PostMapping("/{orderNumber}/ship")
    public OrderResponse ship(@PathVariable String orderNumber) {
        return OrderResponse.from(shipOrder.ship(new ShipOrderCommand(orderNumber)));
    }

    @PostMapping("/{orderNumber}/deliver")
    public OrderResponse deliver(@PathVariable String orderNumber) {
        return OrderResponse.from(deliverOrder.deliver(new DeliverOrderCommand(orderNumber)));
    }

    @PostMapping("/{orderNumber}/cancel")
    public OrderResponse cancel(@PathVariable String orderNumber) {
        return OrderResponse.from(cancelOrder.cancel(new CancelOrderCommand(orderNumber)));
    }
}
