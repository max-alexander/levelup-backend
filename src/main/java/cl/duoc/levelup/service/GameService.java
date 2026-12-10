package cl.duoc.levelup.service;

import cl.duoc.levelup.dto.GameDto;
import cl.duoc.levelup.exception.ApiException;
import cl.duoc.levelup.model.Category;
import cl.duoc.levelup.model.Game;
import cl.duoc.levelup.repository.CategoryRepository;
import cl.duoc.levelup.repository.GameRepository;
import cl.duoc.levelup.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GameService {

    public static final int CRITICAL_STOCK = 5;

    private final GameRepository games;
    private final CategoryRepository categories;
    private final ReviewRepository reviews;

    public List<GameDto> findAll() {
        return games.findAll().stream().map(GameDto::from).toList();
    }

    public GameDto findById(Long id) {
        return GameDto.from(get(id));
    }

    public List<GameDto> findCritical() {
        return games.findByStockLessThanEqualOrderByStockAsc(CRITICAL_STOCK).stream().map(GameDto::from).toList();
    }

    @Transactional
    public GameDto create(GameDto dto) {
        Game game = new Game();
        apply(game, dto);
        game.setSource(dto.source() == null ? "local" : dto.source());
        return GameDto.from(games.save(game));
    }

    @Transactional
    public GameDto update(Long id, GameDto dto) {
        Game game = get(id);
        apply(game, dto);
        if (dto.source() != null) game.setSource(dto.source());
        return GameDto.from(game);
    }

    @Transactional
    public void delete(Long id) {
        Game game = get(id);
        reviews.deleteByGameId(id);
        games.delete(game);
    }

    private void apply(Game game, GameDto dto) {
        Category category = categories.findByNameIgnoreCase(dto.category().trim())
                .orElseThrow(() -> ApiException.badRequest("La categoría '" + dto.category() + "' no existe."));
        game.setTitle(dto.title().trim());
        game.setCategory(category);
        game.setPlatform(dto.platform());
        game.setPrice(dto.price());
        game.setStock(dto.stock());
        game.setRating(dto.rating() == null ? 0.0 : dto.rating());
        game.setDescription(dto.description());
        game.setImage(dto.image());
        game.setFeatured(Boolean.TRUE.equals(dto.featured()));
        game.setDiscount(dto.discount() == null ? 0 : dto.discount());
    }

    Game get(Long id) {
        return games.findById(id).orElseThrow(() -> ApiException.notFound("El producto"));
    }
}
