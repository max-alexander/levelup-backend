package cl.duoc.levelup;

import cl.duoc.levelup.repository.GameRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class OrderControllerTest extends ApiTestSupport {

    @Autowired GameRepository games;

    private Map<String, Object> checkout(long gameId, int qty, String card, String coupon) {
        return Map.of(
                "cart", List.of(Map.of("id", gameId, "quantity", qty)),
                "coupon", coupon,
                "customer", Map.of("name", "Ana", "lastName", "Rojas", "email", "ana@duoc.cl"),
                "address", Map.of("street", "Av. Siempre Viva 742", "region", "Región Metropolitana", "comuna", "Ñuñoa"),
                "payment", Map.of("cardNumber", card));
    }

    @Test
    void compraAprobadaDescuentaStockYAplicaCupon() throws Exception {
        int before = games.findById(13L).orElseThrow().getStock();
        mvc.perform(withJson(post("/api/orders/checkout"), checkout(13, 2, "4111 1111 1111 1111", "LEVEL10")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("pagada"))
                .andExpect(jsonPath("$.subtotal").value(109980))
                .andExpect(jsonPath("$.couponDiscount").value(10998))
                .andExpect(jsonPath("$.total").value(98982))
                .andExpect(jsonPath("$.items[0].id").value(13));
        assertThat(games.findById(13L).orElseThrow().getStock()).isEqualTo(before - 2);
    }

    @Test
    void elPrecioSeCalculaEnElBackendConElDescuentoDeOferta() throws Exception {
        // Juego 2 cuesta 64990 con 15% de descuento => 55242
        mvc.perform(withJson(post("/api/orders/checkout"), checkout(2, 1, "4111111111111111", "")))
                .andExpect(jsonPath("$.items[0].price").value(55242));
    }

    @Test
    void tarjetaRechazadaNoDescuentaStock() throws Exception {
        int before = games.findById(1L).orElseThrow().getStock();
        mvc.perform(withJson(post("/api/orders/checkout"), checkout(1, 1, "4000 0000 0000 0002", "")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("rechazada"))
                .andExpect(jsonPath("$.paymentMessage").value("La tarjeta fue rechazada por el emisor."));
        assertThat(games.findById(1L).orElseThrow().getStock()).isEqualTo(before);
    }

    @Test
    void sinStockSuficienteResponde409() throws Exception {
        mvc.perform(withJson(post("/api/orders/checkout"), checkout(9, 1, "4111111111111111", "")))
                .andExpect(status().isConflict());
    }

    @Test
    void carritoVacioResponde400() throws Exception {
        var body = Map.of("cart", List.of(), "customer", Map.of("name", "A", "lastName", "B", "email", "a@b.cl"),
                "address", Map.of("region", "RM", "comuna", "X"), "payment", Map.of("cardNumber", "4111111111111111"));
        mvc.perform(withJson(post("/api/orders/checkout"), body))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("El carrito está vacío."));
    }

    @Test
    void clienteConSesionVeSusComprasYNoLasDeOtros() throws Exception {
        String user = userToken();
        mvc.perform(bearer(get("/api/orders/mine"), user)).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)));
        String body = mvc.perform(bearer(withJson(post("/api/orders/checkout"), checkout(13, 1, "4111111111111111", "")), adminToken()))
                .andReturn().getResponse().getContentAsString();
        long adminOrder = json.readTree(body).get("id").asLong();
        mvc.perform(bearer(get("/api/orders/" + adminOrder), user)).andExpect(status().isNotFound());
    }

    @Test
    void ordenDeInvitadoSeVeSoloConSuCodigo() throws Exception {
        String body = mvc.perform(withJson(post("/api/orders/checkout"), checkout(13, 1, "4111111111111111", "")))
                .andReturn().getResponse().getContentAsString();
        var order = json.readTree(body);
        mvc.perform(get("/api/orders/" + order.get("id").asLong())).andExpect(status().isNotFound());
        mvc.perform(get("/api/orders/" + order.get("id").asLong()).param("code", order.get("code").asText()))
                .andExpect(status().isOk());
    }

    @Test
    void adminListaYCambiaEstado() throws Exception {
        String admin = adminToken();
        mvc.perform(bearer(get("/api/orders"), admin)).andExpect(status().isOk());
        mvc.perform(bearer(get("/api/orders"), userToken())).andExpect(status().isForbidden());
        mvc.perform(bearer(withJson(patch("/api/orders/1/status"), Map.of("status", "enviada")), admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("enviada"));
        mvc.perform(bearer(withJson(patch("/api/orders/1/status"), Map.of("status", "perdida")), admin))
                .andExpect(status().isBadRequest());
    }
}
