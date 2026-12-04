package org.example.backend_praca_dyplomowa.Services;


import lombok.AllArgsConstructor;
import org.example.backend_praca_dyplomowa.DTO.GetTrackDTO;
import org.example.backend_praca_dyplomowa.DTO.TrackDataDTO;
import org.example.backend_praca_dyplomowa.DTO.TrackImageDTO;
import org.example.backend_praca_dyplomowa.Entity.Track;
import org.example.backend_praca_dyplomowa.Entity.TrackImage;
import org.example.backend_praca_dyplomowa.Repositories.TrackImageRepository;
import org.example.backend_praca_dyplomowa.Repositories.TrackRepository;
import org.example.backend_praca_dyplomowa.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@AllArgsConstructor
@Service
public class TrackService {

    @Autowired
    TrackRepository trackRepository;


    private final TrackImageRepository trackImageRepository;

    public GetTrackDTO getTrackInfo(Long id){

        Track track = trackRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Track not found: " + id));

        GetTrackDTO trackDTO = new GetTrackDTO(
                track.getId(),
                track.getName(),
                track.getCreatorNickname(),
                track.getDescription(),
                track.getRating(),
                track.getLikes(),
                track.getCreation_date(),
                track.getTrack_type(),
                track.getCoordinatesRoute()
        );

        return  trackDTO;

    }


    public List<TrackDataDTO> getTracks() {
        List<Track> tracks = trackRepository.findAll();

        return tracks.stream()
                .map(track -> new TrackDataDTO(
                        track.getId(),
                        track.getName(),
                        track.getCreatorNickname(),
                        track.getDescription(),
                        track.getTrack_type()


                        )).toList();
    }

    public void createTrack(
            String name,
            String description,
            String trackType,
            String coordinates,
            List<MultipartFile> images,
            String userNickname
    ) {

        Track track = new Track();

        track.setName(name);
        track.setCreatorNickname(userNickname);
        track.setDescription(description);
        track.setTrack_type(trackType);
        track.setCoordinatesRoute(coordinates);
        track.setRating(0);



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
    }
}
