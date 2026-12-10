package cl.duoc.levelup.service;

import cl.duoc.levelup.dto.ReviewDto;
import cl.duoc.levelup.dto.ReviewRequest;
import cl.duoc.levelup.exception.ApiException;
import cl.duoc.levelup.model.Game;
import cl.duoc.levelup.model.Review;
import cl.duoc.levelup.model.User;
import cl.duoc.levelup.repository.GameRepository;
import cl.duoc.levelup.repository.ReviewRepository;
import cl.duoc.levelup.repository.UserRepository;
import cl.duoc.levelup.security.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviews;
    private final GameRepository games;
    private final UserRepository users;

    @Transactional(readOnly = true)
    public List<ReviewDto> find(Long gameId) {
        var list = gameId == null ? reviews.findAllByOrderByDateDesc() : reviews.findByGameIdOrderByDateDesc(gameId);
        return list.stream().map(ReviewDto::from).toList();
    }

    @Transactional
    public ReviewDto create(ReviewRequest req, AuthUser author) {
        Game game = games.findById(req.gameId()).orElseThrow(() -> ApiException.notFound("El producto"));
        User user = users.findById(author.id()).orElseThrow(() -> ApiException.unauthorized("Debes iniciar sesión."));
        if (reviews.existsByGameIdAndUserId(game.getId(), user.getId())) throw ApiException.conflict("Ya publicaste una reseña para este juego.");
        Review saved = reviews.save(Review.builder()
                .game(game).user(user).userName(displayName(user)).rating(req.rating())
                .comment(AuthService.clean(req.comment())).date(Instant.now()).build());
        return ReviewDto.from(saved);
    }

    @Transactional
    public void delete(Long id) {
        Review review = reviews.findById(id).orElseThrow(() -> ApiException.notFound("La reseña"));
        reviews.delete(review);
    }

    static String displayName(User user) {
        String last = user.getLastName() == null || user.getLastName().isBlank() ? "" : " " + user.getLastName().charAt(0) + ".";
        return (user.getName() + last).trim();
    }
}
