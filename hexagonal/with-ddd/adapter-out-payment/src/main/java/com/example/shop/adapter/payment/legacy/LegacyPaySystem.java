package com.example.shop.adapter.payment.legacy;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Giả lập hệ thống LegacyPay của bên ngoài. Coi như không sửa được nó.
 *
 * <p>Số tiền là chuỗi, kết quả là mã: {@code 00} thành công, {@code 51} thẻ không đủ tiền, {@code 91}
 * ngân hàng không trả lời. Gửi lại cùng {@code merchRef} thì nhận lại câu trả lời cũ.
 */
class LegacyPaySystem {

    private static final String NOT_REVERSIBLE_PREFIX = "LPX";

    private final Map<String, LegacyPayResponse> responsesByRef = new ConcurrentHashMap<>();

    LegacyPayResponse doTrx(LegacyPayRequest request) {
        if (request.cardTkn().equals("tok_error")) {
            return new LegacyPayResponse("91", null);
        }
        return responsesByRef.computeIfAbsent(request.merchRef(), ref -> decide(request.cardTkn()));
    }

    LegacyPayResponse doReversal(String trxNo, String amt) {
        String code = trxNo.startsWith(NOT_REVERSIBLE_PREFIX) ? "91" : "00";
        return new LegacyPayResponse(code, trxNo);
    }

    private static LegacyPayResponse decide(String cardTkn) {
        return switch (cardTkn) {
            case "tok_ok" -> new LegacyPayResponse("00", "LP-" + UUID.randomUUID());
            case "tok_refund_fails" ->
                    new LegacyPayResponse("00", NOT_REVERSIBLE_PREFIX + "-" + UUID.randomUUID());
            default -> new LegacyPayResponse("51", null);
        };
    }
}
