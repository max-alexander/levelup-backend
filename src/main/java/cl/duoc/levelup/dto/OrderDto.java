package cl.duoc.levelup.dto;

import cl.duoc.levelup.model.PurchaseOrder;

import java.time.Instant;
import java.util.List;

public record OrderDto(Long id, String code, Long userId, String status, Instant date, CustomerDto customer, AddressDto address,
                       List<OrderItemDto> items, Integer subtotal, Integer couponDiscount, Integer total,
                       String authorization, String paymentMessage) {

    public static OrderDto from(PurchaseOrder o) {
        var c = o.getCustomer();
        return new OrderDto(o.getId(), o.getCode(), o.getUser() == null ? null : o.getUser().getId(), o.getStatus().name(), o.getDate(),
                c == null ? null : new CustomerDto(c.getName(), c.getLastName(), c.getEmail()),
                AddressDto.from(o.getAddress()), o.getItems().stream().map(OrderItemDto::from).toList(), o.getSubtotal(), o.getCouponDiscount(), o.getTotal(),
                o.getAuthorization(), o.getPaymentMessage());
    }
}
