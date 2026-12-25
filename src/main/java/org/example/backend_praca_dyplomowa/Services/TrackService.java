package org.example.backend_praca_dyplomowa.Services;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.example.backend_praca_dyplomowa.DTO.*;
import org.example.backend_praca_dyplomowa.DTO.TrackDTOs.GetTrackCommentsDTO;
import org.example.backend_praca_dyplomowa.Entity.*;
import org.example.backend_praca_dyplomowa.Repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.*;

@AllArgsConstructor
@Service
public class TrackService {

    @Autowired
    TrackRepository trackRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    TrackRatingRepository trackRatingRepository;

    @Autowired
    MeetingRepository meetingRepository;


    private final TrackImageRepository trackImageRepository;



    public GetTrackDTO getTrackInfo(Long id){

        Track track = trackRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Track not found: " + id));

        List<TrackImageDTO> images = trackImageRepository
                .findByTrackId(id)
                .stream()
                .map(image -> new TrackImageDTO(
                        image.getId(),
                        image.getFileName(),
                        "/images/tracks/" + id + "/" + image.getFileName()
                ))
                .toList();

        GetTrackDTO trackDTO = new GetTrackDTO(
                track.getId(),
                track.getName(),
                track.getCreatorNickname(),
                track.getDescription(),
                track.getRating(),
                track.getLikes(),
                track.getCreationDate(),
                track.getTrack_type(),
                track.getCoordinatesRoute(),
                images,
                track.getContent_approved_by_admin()
        );

        return  trackDTO;

    }

    private TrackDataDTO mapToDTO(Track track) {
        return new TrackDataDTO(
                track.getId(),
                track.getName(),
                track.getCreatorNickname(),
                track.getDescription(),
                track.getTrack_type(),
                track.getRating()
        );
    }

    private double calculateDistanceKm(
            double lat1,
            double lon1,
            double lat2,
            double lon2
    ) {
        final double earthRadius = 6371.0;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a)
        );

        return earthRadius * c;
    }

    private TrackStartPointDTO getStartPoint(Track track) {
        try {
            if (track.getCoordinatesRoute() == null) {
                return null;
            }

            JsonNode geometry = new ObjectMapper().readTree(
                    track.getCoordinatesRoute()
            );

            JsonNode coordinates = geometry.get("coordinates");

            if (coordinates == null
                    || !coordinates.isArray()
                    || coordinates.isEmpty()) {
                return null;
            }

            JsonNode firstPoint = coordinates.get(0);

            if (!firstPoint.isArray() || firstPoint.size() < 2) {
                return null;
            }

            // GeoJSON: [longitude, latitude]
            double longitude = firstPoint.get(0).asDouble();
            double latitude = firstPoint.get(1).asDouble();

            if (!Double.isFinite(latitude) || !Double.isFinite(longitude)
                    || latitude < -90 || latitude > 90
                    || longitude < -180 || longitude > 180) {
                return null;
            }

            return new TrackStartPointDTO(latitude, longitude);

        } catch (Exception e) {
            return null;
        }
    }

    public Page<TrackDataDTO> getTracks(
            int page,
            int size,
            Double latitude,
            Double longitude,
            Double radius,
            String trackType,
            Double minRating,
            String search,
            String sortBy,
            Long creatorId
    ) {
        if (page < 0 || size <= 0 || size > 100) {
            throw new IllegalArgumentException(
                    "Nieprawidłowe parametry paginacji."
            );
        }

        // Walidacja lokalizacji
        boolean hasLocation = latitude != null || longitude != null;

        if (hasLocation && (latitude == null || longitude == null)) {
            throw new IllegalArgumentException(
                    "Należy podać zarówno latitude, jak i longitude."
            );
        }

        if (hasLocation &&
                (latitude < -90 || latitude > 90 ||
                        longitude < -180 || longitude > 180)) {
            throw new IllegalArgumentException(
                    "Nieprawidłowe współrzędne."
            );
        }

        double searchRadius = radius != null ? radius : 20.0;

        if (hasLocation &&
                (!Double.isFinite(searchRadius) ||
                        searchRadius <= 0 || searchRadius > 500)) {
            throw new IllegalArgumentException(
                    "Nieprawidłowy promień wyszukiwania."
            );
        }

        if (minRating != null &&
                (!Double.isFinite(minRating) ||
                        minRating < 0 || minRating > 5)) {
            throw new IllegalArgumentException(
                    "Ocena musi być w zakresie od 0 do 5."
            );
        }

        // Pobieramy szlaki

        List<Track> matchingTracks = trackRepository.findAll()
                .stream()
                .filter(track ->
                        creatorId == null ||
                                track.getCreatorId().equals(creatorId)
                )
                // FILTR TYPU
                .filter(track ->
                        trackType == null ||
                                trackType.isBlank() ||
                                track.getTrack_type().equalsIgnoreCase(trackType)
                )

                // FILTR OCENY
                .filter(track ->
                        minRating == null ||
                                track.getRating() >= minRating
                )

                // WYSZUKIWANIE PO NAZWIE
                .filter(track ->
                        search == null ||
                                search.isBlank() ||
                                (track.getName() != null &&
                                        track.getName().toLowerCase()
                                                .contains(search.trim().toLowerCase()))
                )

                .toList();

        // FILTR LOKALIZACJI
        List<TrackDistance> tracksWithDistance = new ArrayList<>();

        for (Track track : matchingTracks) {

            if (hasLocation) {
                TrackStartPointDTO startPoint = getStartPoint(track);

                if (startPoint == null) {
                    continue;
                }

                double distance = calculateDistanceKm(
                        latitude,
                        longitude,
                        startPoint.getLatitude(),
                        startPoint.getLongitude()
                );

                if (distance > searchRadius) {
                    continue;
                }

                tracksWithDistance.add(
                        new TrackDistance(track, distance)
                );

            } else {
                tracksWithDistance.add(
                        new TrackDistance(track, 0)
                );
            }
        }

        // SORTOWANIE
        Comparator<TrackDistance> comparator;

        if (hasLocation) {
            // Przy wyszukiwaniu w pobliżu najpierw najbliższe szlaki
            comparator = Comparator.comparingDouble(
                    TrackDistance::getDistance
            );
        } else {
            switch (sortBy == null ? "newest" : sortBy) {

                case "rating":
                    comparator = Comparator.comparing(
                            (TrackDistance item) ->
                                    item.getTrack().getRating(),
                            Comparator.nullsLast(
                                    Comparator.reverseOrder()
                            )
                    );
                    break;

                case "popular":
                    comparator = Comparator.comparing(
                            (TrackDistance item) ->
                                    item.getTrack().getLikes(),
                            Comparator.nullsLast(
                                    Comparator.reverseOrder()
                            )
                    );
                    break;

                case "newest":
                default:
                    comparator = Comparator.comparing(
                            (TrackDistance item) ->
                                    item.getTrack().getCreationDate(),
                            Comparator.nullsLast(
                                    Comparator.reverseOrder()
                            )
                    );
                    break;
            }
        }

        tracksWithDistance.sort(comparator);

        // PAGINACJA PO FILTROWANIU
        Pageable pageable = PageRequest.of(page, size);

        int start = (int) pageable.getOffset();

        if (start >= tracksWithDistance.size()) {
            return new PageImpl<>(
                    Collections.emptyList(),
                    pageable,
                    tracksWithDistance.size()
            );
        }

        int end = Math.min(
                start + size,
                tracksWithDistance.size()
        );

        List<TrackDataDTO> content = tracksWithDistance
                .subList(start, end)
                .stream()
                .map(item -> mapToDTO(item.getTrack()))
                .toList();

        return new PageImpl<>(
                content,
                pageable,
                tracksWithDistance.size()
        );
    }
    public List<TrackDataAdminDTO> getTracksAdmin() {
        List<Track> tracks = trackRepository.findAll();

        return tracks.stream()
                .map(track -> new TrackDataAdminDTO(
                        track.getId(),
                        track.getName(),
                        track.getCreatorNickname(),
                        track.getDescription(),
                        track.getTrack_type(),
                        track.getContent_approved_by_admin(),
                        track.getImages().stream()
                                .map(image -> new TrackImageDTO(
                                        image.getId(),
                                        image.getFileName(),
                                        "/images/tracks/" + track.getId() + "/" + image.getFileName()
                                ))
                                .toList()
                ))
                .toList();
    }

    public List<TrackDataAdminDTO> getTracksAdminALL() {
        List<Track> tracks = trackRepository.findAll();

        return tracks.stream()
                .map(track -> new TrackDataAdminDTO(
                        track.getId(),
                        track.getName(),
                        track.getCreatorNickname(),
                        track.getDescription(),
                        track.getTrack_type(),
                        track.getContent_approved_by_admin(),
                        track.getImages().stream()
                                .map(image -> new TrackImageDTO(
                                        image.getId(),
                                        image.getFileName(),
                                        "/images/tracks/" + track.getId() + "/" + image.getFileName()
                                ))
                                .toList()
                ))
                .toList();
    }



    private void validateTrackType(String trackType) {

        List<String> allowedTypes = List.of(
                "ROWEROWY",
                "MTB",
                "SZOSOWY",
                "GRAVEL"
        );

        if (!allowedTypes.contains(trackType)) {
            throw new IllegalArgumentException(
                    "Nieprawidłowy typ szlaku"
            );
        }
    }


    private void validateImages(List<MultipartFile> images) {

        if (images == null || images.isEmpty()) {
            return;
        }

        if (images.size() > 5) {
            throw new IllegalArgumentException(
                    "Można dodać maksymalnie 5 zdjęć"
            );
        }

        List<String> allowedTypes = List.of(
                "image/jpeg",
                "image/png",
                "image/webp"
        );

        long maxSize = 5 * 1024 * 1024;

        for (MultipartFile image : images) {

            if (image.isEmpty()) {
                throw new IllegalArgumentException(
                        "Przesłano pusty plik"
                );
            }

            if (!allowedTypes.contains(image.getContentType())) {
                throw new IllegalArgumentException(
                        "Niedozwolony format zdjęcia"
                );
            }

            if (image.getSize() > maxSize) {
                throw new IllegalArgumentException(
                        "Zdjęcie przekracza limit 5 MB"
                );
            }
        }
    }

    public Track createTrack(
            String name,
            String description,
            String trackType,
            String coordinates,
            List<MultipartFile> images,
            String userNickname,
            Long creatorId
    ) {

        Track track = new Track();

        validateImages(images);
        validateTrackType(trackType);

        track.setName(name);
        track.setCreatorNickname(userNickname);
        track.setDescription(description);
        track.setTrack_type(trackType);
        track.setCoordinatesRoute(coordinates);
        track.setRating(0);
        track.setCreatorId(creatorId);



        Track savedTrack = trackRepository.save(track);

        Path trackDirectory = Paths.get(
                "images",
                "tracks",
                savedTrack.getId().toString()
        );

        try {
            Files.createDirectories(trackDirectory);

            for (MultipartFile image : images) {

                if (image.isEmpty()) {
                    continue;
                }

                String originalFileName =
                        image.getOriginalFilename();

                String extension = "";

                if (originalFileName != null &&
                        originalFileName.contains(".")) {

                    extension = originalFileName.substring(
                            originalFileName.lastIndexOf(".")
                    );
                }

                String fileName =
                        UUID.randomUUID() + extension;

                Path filePath =
                        trackDirectory.resolve(fileName);

                Files.copy(
                        image.getInputStream(),
                        filePath,
                        StandardCopyOption.REPLACE_EXISTING
                );

                TrackImage trackImage = new TrackImage();

                trackImage.setFileName(fileName);

                trackImage.setFilePath(
                        filePath.toString()
                );

                trackImage.setTrack(savedTrack);

                trackImageRepository.save(trackImage);
            }

        } catch (IOException e) {
            throw new RuntimeException(
                    "Nie udało się zapisać zdjęć",
                    e
            );
        }


    return savedTrack;
    }

    public void addRating(Long trackId, Long userId, Integer rating, String comment) {

        if (rating == null || rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Ocena musi być od 1 do 5");
        }

        Track track = trackRepository.findById(trackId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono szlaku"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika"));

        TrackRating trackRating = trackRatingRepository
                .findByTrackIdAndUserId(trackId, userId)
                .orElseGet(TrackRating::new);

        trackRating.setTrack(track);
        trackRating.setUser(user);
        trackRating.setRating(rating);
        trackRating.setComment(comment);
        trackRating.setCreatedAt(LocalDateTime.now());

        trackRatingRepository.save(trackRating);

        float averageRating = trackRatingRepository.calculateAverageRating(trackId);
        long ratingCount = trackRatingRepository.countByTrackId(trackId);

        track.setRating(averageRating);
        track.setRatingCount((int) ratingCount);

        trackRepository.save(track);
    }



    public void approveTrack(Long trackId) {
        Track track = trackRepository.findById(trackId)
                .orElseThrow(() -> new IllegalArgumentException("nie znaleziono szlaku"));

        track.setContent_approved_by_admin(true);
        trackRepository.save(track);
    }

    @Transactional
    public void deleteTrack(Long id) {

        Track track = trackRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Nie znaleziono szlaku"
                        )
                );

        // Zachowujemy spotkania
        for (Meeting meeting : track.getMeetings()) {

            meeting.setTrack(null);
            meeting.setTrackDeletedByAdmin(true);

            meetingRepository.save(meeting);
        }

        meetingRepository.flush();

        // Usuwamy zdjęcia z dysku
        deleteTrackImages(id);

// Usuwamy rekordy ocen
        trackRatingRepository.deleteAll(track.getRatings());

// Usuwamy szlak i rekordy zdjęć
        trackRepository.delete(track);
    }


    private void deleteTrackImages(Long trackId) {

        Path trackDirectory = Paths.get(
                "images",
                "tracks",
                trackId.toString()
        );

        if (!Files.exists(trackDirectory)) {
            return;
        }

        try (var paths = Files.walk(trackDirectory)) {

            paths.sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException e) {
                            throw new RuntimeException(
                                    "Nie udało się usunąć pliku: " + path,
                                    e
                            );
                        }
                    });

        } catch (IOException e) {
            throw new RuntimeException(
                    "Nie udało się usunąć katalogu zdjęć szlaku: " + trackId,
                    e
            );
        }
    }



    public List<GetTrackCommentsDTO> getCommentsOfTrack(Long trackId) {
        Track track = trackRepository.findById(trackId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono szlaku"));

        return track.getRatings().stream()
                .filter(rating -> rating.getComment() != null
                        && !rating.getComment().isBlank())
                .sorted(Comparator.comparing(
                        rating -> rating.getCreatedAt(),
                        Comparator.nullsLast(Comparator.reverseOrder())
                ))
                .map(rating -> new GetTrackCommentsDTO(
                        rating.getUser().getUsername(),
                        rating.getComment(),
                        rating.getCreatedAt(),
                        rating.getRating()
                ))
                .toList();
    }











    @AllArgsConstructor
    @Getter
    private static class TrackDistance {

        private Track track;
        private double distance;
    }


}
