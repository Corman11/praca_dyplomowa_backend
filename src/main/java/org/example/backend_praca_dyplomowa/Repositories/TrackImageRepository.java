package org.example.backend_praca_dyplomowa.Repositories;

import org.example.backend_praca_dyplomowa.Entity.TrackImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrackImageRepository
        extends JpaRepository<TrackImage, Long> {


List<TrackImage> findByTrackId(Long trackId);


}