package cl.duoc.levelup.service;

import cl.duoc.levelup.dto.CheckoutRequest;
import cl.duoc.levelup.dto.OrderDto;
import cl.duoc.levelup.exception.ApiException;
import cl.duoc.levelup.model.*;
import cl.duoc.levelup.repository.GameRepository;
import cl.duoc.levelup.repository.OrderRepository;
import cl.duoc.levelup.repository.UserRepository;
import cl.duoc.levelup.security.AuthUser;
import cl.duoc.levelup.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Checkout: valida stock, calcula totales con los precios de la BD (no los del cliente),
 * cobra en la pasarela simulada, registra la orden y descuenta stock si el pago fue aprobado.
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    public static final Map<String, Double> COUPONS = Map.of("LEVEL10", 0.10);

    private final OrderRepository orders;
    private final GameRepository games;
    private final UserRepository users;
    private final PaymentGateway paymentGateway;

    @Transactional
    public OrderDto checkout(CheckoutRequest req) {
        List<OrderItem> items = new ArrayList<>();
        for (var line : req.cart()) {
            Game game = games.findById(line.id()).orElseThrow(() -> ApiException.badRequest("Uno de los productos ya no está disponible."));
            if (game.getStock() < line.quantity()) {
                throw ApiException.conflict(game.getTitle() + " no tiene stock suficiente (quedan " + game.getStock() + ").");
            }
            items.add(new OrderItem(game.getId(), game.getTitle(), game.getImage(), game.getPlatform(), game.finalPrice(), line.quantity()));
        }
        int subtotal = items.stream().mapToInt(i -> i.getPrice() * i.getQuantity()).sum();
        double rate = req.coupon() == null ? 0 : COUPONS.getOrDefault(req.coupon().trim().toUpperCase(), 0.0);
        int couponDiscount = (int) Math.round(subtotal * rate);

        PaymentGateway.Result payment = paymentGateway.charge(req.payment().cardNumber());
        User user = CurrentUser.get().flatMap(u -> users.findById(u.id())).orElse(null);

        PurchaseOrder order = req.retryOrderId() == null ? null : orders.findById(req.retryOrderId())
                .filter(o -> o.getStatus() == OrderStatus.rechazada && canSee(o, CurrentUser.get().orElse(null), null))
                .orElse(null);
        if (order == null) {
            order = new PurchaseOrder();
            order.setCode("LV-" + String.valueOf(System.currentTimeMillis()).substring(5));
        }
        order.setUser(user);
        order.setCustomer(new Customer(req.customer().name().trim(), req.customer().lastName().trim(), req.customer().email().trim().toLowerCase()));
        order.setAddress(req.address().toEntity());
        order.getItems().clear();
        order.getItems().addAll(items);
        order.setSubtotal(subtotal);
        order.setCouponDiscount(couponDiscount);
        order.setTotal(subtotal - couponDiscount);
        order.setStatus(payment.approved() ? OrderStatus.pagada : OrderStatus.rechazada);
        order.setDate(Instant.now());
        order.setAuthorization(payment.authorization());
        order.setPaymentMessage(payment.message());

        if (payment.approved()) {
            items.forEach(item -> {
                Game game = games.findById(item.getGameId()).orElseThrow();
                game.setStock(game.getStock() - item.getQuantity());
            });
        }
        return OrderDto.from(orders.save(order));
    }

    public List<OrderDto> findAll() {
        return orders.findAllByOrderByDateDesc().stream().map(OrderDto::from).toList();
    }

    public List<OrderDto> findByUser(Long userId) {
        return orders.findByUserIdOrderByDateDesc(userId).stream().map(OrderDto::from).toList();
    }

    /** Admin ve todas; un usuario solo las suyas; una orden de invitado se ve con su código. */
    @Transactional(readOnly = true)
    public OrderDto findVisible(Long id, String code) {
        PurchaseOrder order = orders.findById(id).orElseThrow(() -> ApiException.notFound("La orden"));
        if (!canSee(order, CurrentUser.get().orElse(null), code)) throw ApiException.notFound("La orden");
        return OrderDto.from(order);
    }

    @Transactional
    public OrderDto updateStatus(Long id, String status) {
        PurchaseOrder order = orders.findById(id).orElseThrow(() -> ApiException.notFound("La orden"));
        order.setStatus(OrderStatus.valueOf(status));
        return OrderDto.from(order);
    }

    @Transactional
    public void delete(Long id) {
        PurchaseOrder order = orders.findById(id).orElseThrow(() -> ApiException.notFound("La orden"));
        orders.delete(order);
    }

    private boolean canSee(PurchaseOrder order, AuthUser viewer, String code) {
        if (viewer != null && viewer.isAdmin()) return true;
        if (order.getUser() != null) return viewer != null && order.getUser().getId().equals(viewer.id());
        return code != null && code.equals(order.getCode());
    }
}
