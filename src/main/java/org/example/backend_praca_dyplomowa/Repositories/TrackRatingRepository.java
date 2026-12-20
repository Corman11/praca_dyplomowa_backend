package org.example.backend_praca_dyplomowa.Repositories;

import org.example.backend_praca_dyplomowa.Entity.TrackRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TrackRatingRepository
        extends JpaRepository<TrackRating, Long> {

    @Query("""
        SELECT AVG(r.rating)
        FROM TrackRating r
        WHERE r.track.id = :trackId
    """)
    float calculateAverageRating(Long trackId);

    long countByTrackId(Long trackId);

    Optional<TrackRating> findByTrackIdAndUserId(
            Long trackId,
            Long userId
    );
}