package cl.duoc.levelup.config;

import cl.duoc.levelup.model.*;
import cl.duoc.levelup.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Carga los datos iniciales (resources/seed/seed.json, los mismos de la entrega 2) solo si la BD está vacía.
 * Las contraseñas se guardan cifradas con BCrypt.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categories;
    private final GameRepository games;
    private final UserRepository users;
    private final OrderRepository orders;
    private final ReviewRepository reviews;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (categories.count() > 0) return;
        JsonNode seed;
        try (InputStream in = new ClassPathResource("seed/seed.json").getInputStream()) {
            seed = objectMapper.readTree(in);
        }

        Map<String, Category> categoryByName = new HashMap<>();
        for (JsonNode c : seed.get("categories")) {
            Category saved = categories.save(Category.builder()
                    .name(c.get("name").asText()).description(c.get("description").asText()).icon(c.get("icon").asText()).build());
            categoryByName.put(saved.getName(), saved);
        }

        Map<Long, Game> gameBySeedId = new HashMap<>();
        for (JsonNode g : seed.get("games")) {
            Game saved = games.save(Game.builder()
                    .title(g.get("title").asText()).category(categoryByName.get(g.get("category").asText()))
                    .platform(g.get("platform").asText()).price(g.get("price").asInt()).stock(g.get("stock").asInt())
                    .rating(g.get("rating").asDouble()).description(g.get("description").asText()).image(g.get("image").asText())
                    .featured(g.get("featured").asBoolean()).discount(g.get("discount").asInt()).source(g.get("source").asText())
                    .build());
            gameBySeedId.put(g.get("id").asLong(), saved);
        }

        Map<Long, User> userBySeedId = new HashMap<>();
        for (JsonNode u : seed.get("users")) {
            User saved = users.save(User.builder()
                    .name(u.get("name").asText()).lastName(u.get("lastName").asText()).email(u.get("email").asText())
                    .password(passwordEncoder.encode(u.get("password").asText())).role(Role.valueOf(u.get("role").asText()))
                    .address(address(u.get("address"))).build());
            userBySeedId.put(u.get("id").asLong(), saved);
        }

        for (JsonNode o : seed.get("orders")) {
            PurchaseOrder order = PurchaseOrder.builder()
                    .code(o.get("code").asText()).user(userBySeedId.get(o.get("userId").asLong()))
                    .status(OrderStatus.valueOf(o.get("status").asText())).date(Instant.parse(o.get("date").asText()))
                    .customer(new Customer(o.at("/customer/name").asText(), o.at("/customer/lastName").asText(), o.at("/customer/email").asText()))
                    .address(address(o.get("address")))
                    .subtotal(o.get("subtotal").asInt()).couponDiscount(o.get("couponDiscount").asInt()).total(o.get("total").asInt())
                    .authorization(o.get("authorization").asText()).paymentMessage("Pago aprobado").build();
            for (JsonNode i : o.get("items")) {
                order.getItems().add(new OrderItem(gameBySeedId.get(i.get("id").asLong()).getId(), i.get("title").asText(),
                        i.get("image").asText(), i.get("platform").asText(), i.get("price").asInt(), i.get("quantity").asInt()));
            }
            orders.save(order);
        }

        for (JsonNode r : seed.get("reviews")) {
            reviews.save(Review.builder()
                    .game(gameBySeedId.get(r.get("gameId").asLong())).user(userBySeedId.get(r.get("userId").asLong()))
                    .userName(r.get("userName").asText()).rating(r.get("rating").asInt()).comment(r.get("comment").asText())
                    .date(Instant.parse(r.get("date").asText())).build());
        }
        log.info("Datos iniciales cargados: {} categorías, {} productos, {} usuarios", categories.count(), games.count(), users.count());
    }

    private Address address(JsonNode a) {
        return new Address(a.path("street").asText(""), a.path("apartment").asText(""), a.path("region").asText(""),
                a.path("comuna").asText(""), a.path("notes").asText(""));
    }
}
