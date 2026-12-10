package cl.duoc.levelup;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class GameAndCategoryControllerTest extends ApiTestSupport {

    private Map<String, Object> newGame() {
        Map<String, Object> g = new HashMap<>();
        g.put("title", "Juego de Prueba");
        g.put("category", "Indie");
        g.put("platform", "Xbox");
        g.put("price", 19990);
        g.put("stock", 3);
        g.put("discount", 10);
        return g;
    }

    @Test
    void catalogoEsPublico() throws Exception {
        mvc.perform(get("/api/games")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(48)));
        mvc.perform(get("/api/games/11")).andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("The Legend of Zelda: Tears of the Kingdom"))
                .andExpect(jsonPath("$.category").value("Aventura"));
        mvc.perform(get("/api/categories")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(8)));
    }

    @Test
    void productoInexistenteResponde404() throws Exception {
        mvc.perform(get("/api/games/9999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("El producto no existe."));
    }

    @Test
    void crudDeProductoComoAdmin() throws Exception {
        String token = adminToken();
        String body = mvc.perform(bearer(withJson(post("/api/games"), newGame()), token))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").isNumber())
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(body).get("id").asLong();

        var changes = newGame();
        changes.put("stock", 50);
        mvc.perform(bearer(withJson(put("/api/games/" + id), changes), token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.stock").value(50));

        mvc.perform(bearer(delete("/api/games/" + id), token)).andExpect(status().isNoContent());
        mvc.perform(get("/api/games/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void clienteYAnonimoNoPuedenModificarProductos() throws Exception {
        mvc.perform(withJson(post("/api/games"), newGame())).andExpect(status().isUnauthorized());
        mvc.perform(bearer(withJson(post("/api/games"), newGame()), userToken())).andExpect(status().isForbidden());
        mvc.perform(bearer(delete("/api/games/1"), userToken())).andExpect(status().isForbidden());
    }

    @Test
    void validaDatosDelProducto() throws Exception {
        var invalid = newGame();
        invalid.put("price", 0);
        invalid.put("platform", "Atari");
        mvc.perform(bearer(withJson(post("/api/games"), invalid), adminToken()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.price").exists())
                .andExpect(jsonPath("$.fields.platform").exists());

        var badCategory = newGame();
        badCategory.put("category", "Inexistente");
        mvc.perform(bearer(withJson(post("/api/games"), badCategory), adminToken())).andExpect(status().isBadRequest());
    }

    @Test
    void stockCriticoDevuelveSoloProductosConCincoOMenos() throws Exception {
        mvc.perform(get("/api/games/critical")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].stock").value(0));
    }

    @Test
    void crudDeCategoriaYNoSeBorraSiTieneProductos() throws Exception {
        String token = adminToken();
        String body = mvc.perform(bearer(withJson(post("/api/categories"), Map.of("name", "Terror", "description", "Sustos")), token))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id = json.readTree(body).get("id").asLong();
        mvc.perform(bearer(withJson(put("/api/categories/" + id), Map.of("name", "Horror", "description", "Sustos")), token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Horror"));
        mvc.perform(bearer(withJson(post("/api/categories"), Map.of("name", "horror")), token)).andExpect(status().isConflict());
        mvc.perform(bearer(delete("/api/categories/" + id), token)).andExpect(status().isNoContent());

        mvc.perform(bearer(delete("/api/categories/1"), token)).andExpect(status().isConflict());
    }
}
