package org.example.backend_praca_dyplomowa.Controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.backend_praca_dyplomowa.DTO.CreateMeetingDTO;
import org.example.backend_praca_dyplomowa.DTO.GetTrackDTO;
import org.example.backend_praca_dyplomowa.DTO.TrackDTOs.GetTrackCommentsDTO;
import org.example.backend_praca_dyplomowa.DTO.TrackDTOs.TrackRatingDTO;
import org.example.backend_praca_dyplomowa.DTO.TrackDataDTO;
import org.example.backend_praca_dyplomowa.Services.TrackService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/tracks")
public class TrackController {


    private final TrackService trackService;


    @PostMapping("/createTrack")
    public ResponseEntity<?> createTrack(  @RequestPart("name")
                                               @NotBlank(message = "Nazwa szlaku jest wymagana")
                                               @Size(min = 3, max = 60,
                                                       message = "Nazwa musi mieć od 3 do 60 znaków")
                                               String name,

                                           @RequestPart(value = "description", required = false)
                                               @Size(max = 5000,
                                                       message = "Opis może mieć maksymalnie 500 znaków")
                                               String description,

                                           @RequestPart("track_type")
                                               @NotBlank(message = "Typ szlaku jest wymagany")
                                               String trackType,

                                           @RequestParam("routeGeometry")
                                               @NotBlank(message = "Geometria trasy jest wymagana")
                                               String routeGeometry,

                                           @RequestPart(value = "images", required = false)
                                               List<MultipartFile> images,
                                         HttpServletRequest request) {

        System.out.println("================================");
        System.out.println("=== CREATE TRACK CONTROLLER ===");
        System.out.println("================================");

        System.out.println("name: " + name);
        System.out.println("description: " + description);
        System.out.println("trackType: " + trackType);
        System.out.println("images: " + images.size());

        String userNick = (String) request.getAttribute("username");

        Long userId = Long.valueOf(
                (String) request.getAttribute("userId")
        );


        System.out.println("username z request: " + userNick);



        var createdTrack = trackService.createTrack(
                name,
                description,
                trackType,
                routeGeometry,
                images,
                userNick,
                userId
        );

        return ResponseEntity.ok(createdTrack);
    }

    @GetMapping("/getTracks")
    public ResponseEntity<Page<TrackDataDTO>> getTracks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double radius,
            @RequestParam(required = false) String trackType,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "newest") String sortBy
    ) {
        Page<TrackDataDTO> tracks = trackService.getTracks(
                page,
                size,
                latitude,
                longitude,
                radius,
                trackType,
                minRating,
                search,
                sortBy,
                null
        );

        return ResponseEntity.ok(tracks);
    }


    @GetMapping("/getMyTracks")
    public ResponseEntity<Page<TrackDataDTO>> getMyTracks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double radius,
            @RequestParam(required = false) String trackType,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "newest") String sortBy,
            HttpServletRequest request
    ) {

        Long userId = Long.valueOf(
                (String) request.getAttribute("userId")
        );


        Page<TrackDataDTO> tracks = trackService.getTracks(
                page,
                size,
                latitude,
                longitude,
                radius,
                trackType,
                minRating,
                search,
                sortBy,
                userId
        );

        return ResponseEntity.ok(tracks);
    }



    @GetMapping("/getTrackPreview/{id}")
    public ResponseEntity<GetTrackDTO> getTrackPreview(@PathVariable Long id) {

        System.out.println("=== GET TRACK PREVIEW CONTROLLER ===");

        GetTrackDTO track = trackService.getTrackInfo(id);

        return ResponseEntity.ok(track);

    }


    @PutMapping("/updateTrackRating/{trackId}")
    public ResponseEntity<?> updateTrackRating(
            @PathVariable Long trackId,
            @Valid @RequestBody TrackRatingDTO dto,
            HttpServletRequest request) {

        Long userId = Long.valueOf(
                (String) request.getAttribute("userId")
        );

        trackService.addRating(
                trackId,
                userId,
                dto.getRating(),
                dto.getComment()
        );

        return ResponseEntity.ok().build();
    }




    @GetMapping("/getComments/{trackId}")
    public ResponseEntity<List<GetTrackCommentsDTO>> getComments(@PathVariable Long trackId) {

        List<GetTrackCommentsDTO> comments = trackService.getCommentsOfTrack(trackId);

        return ResponseEntity.ok(comments);
    }






    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/deleteTrack/{id}")
    public ResponseEntity<Void> deleteTrack(@PathVariable Long id) {

        trackService.deleteTrack(id);

        return ResponseEntity.noContent().build();
    }


}