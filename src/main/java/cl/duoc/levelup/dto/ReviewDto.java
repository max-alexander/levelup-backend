package cl.duoc.levelup.dto;

import cl.duoc.levelup.model.Review;

import java.time.Instant;

public record ReviewDto(Long id, Long gameId, Long userId, String userName, Integer rating, String comment, Instant date) {
    public static ReviewDto from(Review r) {
        return new ReviewDto(r.getId(), r.getGame().getId(), r.getUser().getId(), r.getUserName(), r.getRating(), r.getComment(), r.getDate());
    }
}
