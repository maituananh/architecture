package com.example.shop.cli;

import com.example.shop.dto.AddLineRequest;
import com.example.shop.dto.CreateOrderRequest;
import com.example.shop.dto.ShippingAddressDto;
import com.example.shop.error.BusinessException;
import com.example.shop.payment.PaymentUnavailableException;
import com.example.shop.service.ConfirmOrderResult;
import com.example.shop.service.OrderService;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Cửa vào dòng lệnh, ngang hàng với các controller: đọc tham số, gọi service, in kết quả. */
@Component
@Profile("cli")
class ShopCommandLine implements ApplicationRunner, ExitCodeGenerator {

    private static final String USAGE =
            """
            create <email> <tên> <điện thoại> <đường> <thành phố>
            add-line <mã đơn> <sku> <số lượng>
            confirm <mã đơn> <idempotency-key> <payment-token>""";

    private final OrderService orders;
    private int exitCode;

    ShopCommandLine(OrderService orders) {
        this.orders = orders;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        try {
            System.out.println(execute(arguments.getNonOptionArgs()));
        } catch (BusinessException | PaymentUnavailableException | IllegalArgumentException e) {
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
            ShippingAddressDto address =
                    new ShippingAddressDto(args.get(2), args.get(3), args.get(4), args.get(5));
            return orders.create(new CreateOrderRequest(args.get(1), address)).orderNumber();
        }
        if (args.size() == 4 && args.get(0).equals("add-line")) {
            AddLineRequest request = new AddLineRequest(args.get(2), Integer.parseInt(args.get(3)));
            return String.valueOf(orders.addLine(args.get(1), request).total());
        }
        if (args.size() == 4 && args.get(0).equals("confirm")) {
            return switch (orders.confirm(args.get(1), args.get(2), args.get(3))) {
                case ConfirmOrderResult.Confirmed confirmed -> "CONFIRMED";
                case ConfirmOrderResult.PaymentDeclined declined -> "DECLINED";
            };
        }
        throw new IllegalArgumentException(USAGE);
    }
}
