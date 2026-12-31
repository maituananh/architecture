package com.example.shop.adapters.cli;

import com.example.shop.entities.ShippingAddress;
import com.example.shop.entities.exception.ShopException;
import com.example.shop.usecases.boundary.AddOrderLineInputBoundary;
import com.example.shop.usecases.boundary.AddOrderLineInputBoundary.AddOrderLineInput;
import com.example.shop.usecases.boundary.ConfirmOrderInputBoundary;
import com.example.shop.usecases.boundary.ConfirmOrderInputBoundary.ConfirmOrderInput;
import com.example.shop.usecases.boundary.CreateOrderInputBoundary;
import com.example.shop.usecases.boundary.CreateOrderInputBoundary.CreateOrderInput;
import com.example.shop.usecases.gateway.ConcurrentModificationException;
import com.example.shop.usecases.gateway.PaymentUnavailableException;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Cửa vào dòng lệnh, ngang hàng với các controller: đọc tham số, gọi input boundary, in kết quả. */
@Component
@Profile("cli")
class ShopCommandLine implements ApplicationRunner, ExitCodeGenerator {

    private static final String USAGE =
            """
            create <email> <tên> <điện thoại> <đường> <thành phố>
            add-line <mã đơn> <sku> <số lượng>
            confirm <mã đơn> <idempotency-key> <payment-token>""";

    private final CreateOrderInputBoundary createOrder;
    private final AddOrderLineInputBoundary addOrderLine;
    private final ConfirmOrderInputBoundary confirmOrder;
    private int exitCode;

    ShopCommandLine(
            CreateOrderInputBoundary createOrder,
            AddOrderLineInputBoundary addOrderLine,
            ConfirmOrderInputBoundary confirmOrder) {
        this.createOrder = createOrder;
        this.addOrderLine = addOrderLine;
        this.confirmOrder = confirmOrder;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        try {
            System.out.println(execute(arguments.getNonOptionArgs()));
        } catch (ShopException
                | PaymentUnavailableException
                | ConcurrentModificationException
                | IllegalArgumentException e) {
            System.err.println(e.getMessage());
            exitCode = 1;
        }
    }

    @Override
    public int getExitCode() {
        return exitCode;
    }

    private String execute(List<String> args) {
        if (args.size() == 6 && args.get(0).equals("create")) {
            ShippingAddress address =
                    new ShippingAddress(args.get(2), args.get(3), args.get(4), args.get(5));
            CreateOrderInput input = new CreateOrderInput(args.get(1), address);
            return createOrder.createOrder(input).orderNumber();
        }
        if (args.size() == 4 && args.get(0).equals("add-line")) {
            int quantity = Integer.parseInt(args.get(3));
            AddOrderLineInput input = new AddOrderLineInput(args.get(1), args.get(2), quantity);
            return String.valueOf(addOrderLine.addLine(input).total());
        }
        if (args.size() == 4 && args.get(0).equals("confirm")) {
            ConfirmOrderConsolePresenter presenter = new ConfirmOrderConsolePresenter();
            confirmOrder.confirm(
                    new ConfirmOrderInput(args.get(1), args.get(2), args.get(3)), presenter);
            return presenter.text();
        }
        throw new IllegalArgumentException(USAGE);
    }
}
