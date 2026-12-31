package com.example.shop.cli;

import com.example.shop.application.OrderApplicationService;
import com.example.shop.application.OrderApplicationService.AddOrderLineCommand;
import com.example.shop.application.OrderApplicationService.ConfirmOrderCommand;
import com.example.shop.application.OrderApplicationService.ConfirmOrderResult;
import com.example.shop.application.OrderApplicationService.CreateOrderCommand;
import com.example.shop.application.PaymentUnavailableException;
import com.example.shop.domain.model.ShippingAddress;
import com.example.shop.domain.model.exception.ShopException;
import com.example.shop.domain.service.ConcurrentModificationException;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Cửa vào dòng lệnh: đọc tham số, gọi application service, in kết quả. */
@Component
@Profile("cli")
class ShopCommandLine implements ApplicationRunner, ExitCodeGenerator {

    private static final String USAGE =
            """
            create <email> <tên> <điện thoại> <đường> <thành phố>
            add-line <mã đơn> <sku> <số lượng>
            confirm <mã đơn> <idempotency-key> <payment-token>""";

    private final OrderApplicationService orders;
    private int exitCode;

    ShopCommandLine(
            OrderApplicationService orders) {
        this.orders = orders;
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
            return orders.createOrder(new CreateOrderCommand(args.get(1), address)).orderNumber();
        }
        if (args.size() == 4 && args.get(0).equals("add-line")) {
            int quantity = Integer.parseInt(args.get(3));
            AddOrderLineCommand command =
                    new AddOrderLineCommand(args.get(1), args.get(2), quantity);
            return String.valueOf(orders.addLine(command).total());
        }
        if (args.size() == 4 && args.get(0).equals("confirm")) {
            ConfirmOrderCommand command =
                    new ConfirmOrderCommand(args.get(1), args.get(2), args.get(3));
            return switch (orders.confirm(command)) {
                case ConfirmOrderResult.Confirmed confirmed -> "CONFIRMED";
                case ConfirmOrderResult.PaymentDeclined declined -> "DECLINED";
            };
        }
        throw new IllegalArgumentException(USAGE);
    }
}
