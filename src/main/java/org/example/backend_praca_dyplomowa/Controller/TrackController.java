package org.example.backend_praca_dyplomowa.Controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.backend_praca_dyplomowa.DTO.CreateMeetingDTO;
import org.example.backend_praca_dyplomowa.DTO.GetTrackDTO;
import org.example.backend_praca_dyplomowa.DTO.TrackDataDTO;
import org.example.backend_praca_dyplomowa.Services.TrackService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/tracks")
public class TrackController {


    private final TrackService trackService;


    @PostMapping("/createTrack")
    public ResponseEntity<?> createTrack(@RequestPart("name") String name,
                                         @RequestPart("description") String description,
                                         @RequestPart("track_type") String trackType,
                                         @RequestParam("routeGeometry") String routeGeometry,
                                         @RequestPart("images") List<MultipartFile> images,
                                         HttpServletRequest request) {

        System.out.println("================================");
        System.out.println("=== CREATE TRACK CONTROLLER ===");
        System.out.println("================================");

        System.out.println("name: " + name);
        System.out.println("description: " + description);
        System.out.println("trackType: " + trackType);
        System.out.println("images: " + images.size());

        String userNick = (String) request.getAttribute("username");


        System.out.println("username z request: " + userNick);


        trackService.createTrack(name,
                description,
                trackType,
                routeGeometry,
                images,
                userNick);


        return ResponseEntity.ok().build();
    }

    @GetMapping("/getTracks")
    public ResponseEntity<List<TrackDataDTO>> getTracks() {

        System.out.println("=== GET TRACKS CONTROLLER ===");

        List<TrackDataDTO> tracks = trackService.getTracks();

        return ResponseEntity.ok(tracks);


    }

    @GetMapping("/getTrackPreview/{id}")
    public ResponseEntity<GetTrackDTO> getTrackPreview(@PathVariable Long id) {

        System.out.println("=== GET TRACK PREVIEW CONTROLLER ===");

        GetTrackDTO track = trackService.getTrackInfo(id);

        return ResponseEntity.ok(track);

    }
}