package cl.duoc.levelup.repository;

import cl.duoc.levelup.model.Game;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameRepository extends JpaRepository<Game, Long> {
    List<Game> findByCategoryId(Long categoryId);
    long countByCategoryId(Long categoryId);
    List<Game> findByStockLessThanEqualOrderByStockAsc(int stock);
}
