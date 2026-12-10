package cl.duoc.levelup.repository;

import cl.duoc.levelup.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByGameIdOrderByDateDesc(Long gameId);
    List<Review> findAllByOrderByDateDesc();
    boolean existsByGameIdAndUserId(Long gameId, Long userId);
    void deleteByGameId(Long gameId);
}
