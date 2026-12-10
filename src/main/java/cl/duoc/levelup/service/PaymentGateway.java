package cl.duoc.levelup.service;

import org.springframework.stereotype.Component;

/** Pasarela de pago simulada: la tarjeta 4000 0000 0000 0002 siempre se rechaza (como las tarjetas de prueba de Stripe). */
@Component
public class PaymentGateway {

    public static final String DECLINED_CARD = "4000000000000002";

    public record Result(boolean approved, String authorization, String message) {}

    public Result charge(String cardNumber) {
        String digits = cardNumber == null ? "" : cardNumber.replaceAll("\\D", "");
        if (digits.length() != 16) return new Result(false, null, "El número de tarjeta debe tener 16 dígitos.");
        if (DECLINED_CARD.equals(digits)) return new Result(false, null, "La tarjeta fue rechazada por el emisor.");
        String auth = "AUT-" + String.valueOf(System.currentTimeMillis()).substring(7);
        return new Result(true, auth, "Pago aprobado");
    }
}
