package com.example.shop.adapter.cli;

import com.example.shop.application.port.in.AddOrderLineUseCase;
import com.example.shop.application.port.in.AddOrderLineUseCase.AddOrderLineCommand;
import com.example.shop.application.port.in.ConfirmOrderUseCase;
import com.example.shop.application.port.in.ConfirmOrderUseCase.ConfirmOrderCommand;
import com.example.shop.application.port.in.ConfirmOrderUseCase.ConfirmOrderResult;
import com.example.shop.application.port.in.CreateOrderUseCase;
import com.example.shop.application.port.in.CreateOrderUseCase.CreateOrderCommand;
import com.example.shop.application.port.out.ConcurrentModificationException;
import com.example.shop.application.port.out.PaymentUnavailableException;
import com.example.shop.domain.ShippingAddress;
import com.example.shop.domain.exception.ShopException;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Adapter dòng lệnh: đọc tham số, gọi port in, in kết quả. */
@Component
@Profile("cli")
class ShopCommandLine implements ApplicationRunner, ExitCodeGenerator {

    private static final String USAGE =
            """
            create <email> <tên> <điện thoại> <đường> <thành phố>
            add-line <mã đơn> <sku> <số lượng>
            confirm <mã đơn> <idempotency-key> <payment-token>""";

    private final CreateOrderUseCase createOrder;
    private final AddOrderLineUseCase addOrderLine;
    private final ConfirmOrderUseCase confirmOrder;
    private int exitCode;

    ShopCommandLine(
            CreateOrderUseCase createOrder,
            AddOrderLineUseCase addOrderLine,
            ConfirmOrderUseCase confirmOrder) {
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
            CreateOrderCommand command = new CreateOrderCommand(args.get(1), address);
            return createOrder.createOrder(command).orderNumber();
        }
        if (args.size() == 4 && args.get(0).equals("add-line")) {
            int quantity = Integer.parseInt(args.get(3));
            AddOrderLineCommand command =
                    new AddOrderLineCommand(args.get(1), args.get(2), quantity);
            return String.valueOf(addOrderLine.addLine(command).total());
        }
        if (args.size() == 4 && args.get(0).equals("confirm")) {
            ConfirmOrderCommand command =
                    new ConfirmOrderCommand(args.get(1), args.get(2), args.get(3));
            return switch (confirmOrder.confirm(command)) {
                case ConfirmOrderResult.Confirmed confirmed -> "CONFIRMED";
                case ConfirmOrderResult.PaymentDeclined declined -> "DECLINED";
            };
        }
        throw new IllegalArgumentException(USAGE);
    }
}
