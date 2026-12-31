package com.example.shop.adapters.web;

import com.example.shop.ordering.application.boundary.BulkAddOrderLinesInputBoundary;
import com.example.shop.ordering.application.boundary.BulkAddOrderLinesInputBoundary.BulkAddOrderLinesInput;
import com.example.shop.ordering.application.boundary.BulkAddOrderLinesInputBoundary.Line;
import com.example.shop.adapters.web.dto.BulkAddLinesRequest;
import java.util.List;
import com.example.shop.adapters.web.dto.AddLineRequest;
import com.example.shop.adapters.web.dto.ConfirmOrderRequest;
import com.example.shop.adapters.web.dto.CreateOrderRequest;
import com.example.shop.adapters.web.dto.OrderResponse;
import com.example.shop.adapters.web.dto.PageResponse;
import com.example.shop.ordering.application.boundary.AddOrderLineInputBoundary;
import com.example.shop.ordering.application.boundary.AddOrderLineInputBoundary.AddOrderLineInput;
import com.example.shop.ordering.application.boundary.CancelOrderInputBoundary;
import com.example.shop.ordering.application.boundary.CancelOrderInputBoundary.CancelOrderInput;
import com.example.shop.ordering.application.boundary.ConfirmOrderInputBoundary;
import com.example.shop.ordering.application.boundary.ConfirmOrderInputBoundary.ConfirmOrderInput;
import com.example.shop.ordering.application.boundary.CreateOrderInputBoundary;
import com.example.shop.ordering.application.boundary.CreateOrderInputBoundary.CreateOrderInput;
import com.example.shop.ordering.application.boundary.DeliverOrderInputBoundary;
import com.example.shop.ordering.application.boundary.DeliverOrderInputBoundary.DeliverOrderInput;
import com.example.shop.ordering.application.boundary.GetOrderInputBoundary;
import com.example.shop.ordering.application.boundary.GetOrderInputBoundary.GetOrderInput;
import com.example.shop.ordering.application.boundary.ListOrdersInputBoundary;
import com.example.shop.ordering.application.boundary.ListOrdersInputBoundary.ListOrdersInput;
import com.example.shop.ordering.application.boundary.RemoveOrderLineInputBoundary;
import com.example.shop.ordering.application.boundary.RemoveOrderLineInputBoundary.RemoveOrderLineInput;
import com.example.shop.ordering.application.boundary.ShipOrderInputBoundary;
import com.example.shop.ordering.application.boundary.ShipOrderInputBoundary.ShipOrderInput;
import com.example.shop.ordering.application.model.OrderOutput;
import com.example.shop.ordering.application.model.OrderSummaryOutput;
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
 * Mỗi use case một input boundary riêng, nên danh sách phụ thuộc ở đây khá dài. Đổi lại, nhìn vào constructor
 * là thấy hết những việc controller này làm được.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final CreateOrderInputBoundary createOrder;
    private final AddOrderLineInputBoundary addOrderLine;
    private final BulkAddOrderLinesInputBoundary bulkAddOrderLines;
    private final RemoveOrderLineInputBoundary removeOrderLine;
    private final ConfirmOrderInputBoundary confirmOrder;
    private final ShipOrderInputBoundary shipOrder;
    private final DeliverOrderInputBoundary deliverOrder;
    private final CancelOrderInputBoundary cancelOrder;
    private final GetOrderInputBoundary getOrder;
    private final ListOrdersInputBoundary listOrders;

    public OrderController(
            CreateOrderInputBoundary createOrder,
            AddOrderLineInputBoundary addOrderLine,
            BulkAddOrderLinesInputBoundary bulkAddOrderLines,
            RemoveOrderLineInputBoundary removeOrderLine,
            ConfirmOrderInputBoundary confirmOrder,
            ShipOrderInputBoundary shipOrder,
            DeliverOrderInputBoundary deliverOrder,
            CancelOrderInputBoundary cancelOrder,
            GetOrderInputBoundary getOrder,
            ListOrdersInputBoundary listOrders) {
        this.createOrder = createOrder;
        this.addOrderLine = addOrderLine;
        this.bulkAddOrderLines = bulkAddOrderLines;
        this.removeOrderLine = removeOrderLine;
        this.confirmOrder = confirmOrder;
        this.shipOrder = shipOrder;
        this.deliverOrder = deliverOrder;
        this.cancelOrder = cancelOrder;
        this.getOrder = getOrder;
        this.listOrders = listOrders;
    }

    @PostMapping
    public ResponseEntity<OrderOutput> create(@Valid @RequestBody CreateOrderRequest request) {
        OrderOutput order =
                createOrder.createOrder(
                        new CreateOrderInput(
                                request.customerEmail(), request.shippingAddress().toDomain()));
        return ResponseEntity.created(URI.create("/api/orders/" + order.orderNumber()))
                .body(order);
    }

    @GetMapping
    public PageResponse<OrderSummaryOutput> list(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return PageResponse.from(listOrders.listOrders(new ListOrdersInput(status, page, size)));
    }

    @GetMapping("/{orderNumber}")
    public OrderResponse get(@PathVariable String orderNumber) {
        GetOrderPresenter presenter = new GetOrderPresenter();
        getOrder.getOrder(new GetOrderInput(orderNumber), presenter);
        return presenter.response();
    }

    @PostMapping("/{orderNumber}/lines")
    public OrderOutput addLine(
            @PathVariable String orderNumber, @Valid @RequestBody AddLineRequest request) {
        return addOrderLine.addLine(
                new AddOrderLineInput(orderNumber, request.sku(), request.quantity()));
    }

    @PostMapping("/{orderNumber}/lines/bulk")
    public OrderOutput addLines(
            @PathVariable String orderNumber, @Valid @RequestBody BulkAddLinesRequest request) {
        List<Line> lines =
                request.lines().stream()
                        .map(line -> new Line(line.sku(), line.quantity()))
                        .toList();
        return bulkAddOrderLines.addLines(new BulkAddOrderLinesInput(orderNumber, lines));
    }

    @DeleteMapping("/{orderNumber}/lines/{sku}")
    public OrderOutput removeLine(@PathVariable String orderNumber, @PathVariable String sku) {
        return removeOrderLine.removeLine(new RemoveOrderLineInput(orderNumber, sku));
    }

    @PostMapping("/{orderNumber}/confirm")
    public OrderResponse confirm(
            @PathVariable String orderNumber,
            @RequestHeader("Idempotency-Key") @NotBlank @Size(max = 100) String idempotencyKey,
            @Valid @RequestBody ConfirmOrderRequest request) {
        ConfirmOrderPresenter presenter = new ConfirmOrderPresenter();
        confirmOrder.confirm(
                new ConfirmOrderInput(orderNumber, idempotencyKey, request.paymentToken()),
                presenter);
        return presenter.response();
    }

    @PostMapping("/{orderNumber}/ship")
    public OrderOutput ship(@PathVariable String orderNumber) {
        return shipOrder.ship(new ShipOrderInput(orderNumber));
    }

    @PostMapping("/{orderNumber}/deliver")
    public OrderOutput deliver(@PathVariable String orderNumber) {
        return deliverOrder.deliver(new DeliverOrderInput(orderNumber));
    }

    @PostMapping("/{orderNumber}/cancel")
    public OrderOutput cancel(@PathVariable String orderNumber) {
        return cancelOrder.cancel(new CancelOrderInput(orderNumber));
    }
}
