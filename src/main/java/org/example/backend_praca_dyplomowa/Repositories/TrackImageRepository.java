package org.example.backend_praca_dyplomowa.Repositories;

import org.example.backend_praca_dyplomowa.Entity.TrackImage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrackImageRepository
        extends JpaRepository<TrackImage, Long> {
}