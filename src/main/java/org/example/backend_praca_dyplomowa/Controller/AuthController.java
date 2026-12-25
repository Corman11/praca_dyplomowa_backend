package org.example.backend_praca_dyplomowa.Controller;

import lombok.AllArgsConstructor;
import org.example.backend_praca_dyplomowa.Component.JwtTokenProvider;
import org.example.backend_praca_dyplomowa.DTO.*;
import org.example.backend_praca_dyplomowa.DTO.Admin.AdminMessageDTO;
import org.example.backend_praca_dyplomowa.DTO.Admin.getAllCommentsAdminDTO;
import org.example.backend_praca_dyplomowa.DTO.Token.AuthResponseDTO;
import org.example.backend_praca_dyplomowa.DTO.Token.RefreshTokenRequest;
import org.example.backend_praca_dyplomowa.Entity.User;
import org.example.backend_praca_dyplomowa.Repositories.UserRepository;
import org.example.backend_praca_dyplomowa.Services.AuthService;
import org.example.backend_praca_dyplomowa.Services.TrackService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private AuthService authService;

    private TrackService trackService;

    private final JwtTokenProvider jwtTokenProvider;
    // Build Login REST API
//    @PostMapping("/login")
//    public ResponseEntity<JWTAuthResponse> login(@RequestBody LoginDTO loginDto){
//        String token = authService.login(loginDto);
//
//        JWTAuthResponse jwtAuthResponse = new JWTAuthResponse();
//        jwtAuthResponse.setAccessToken(token);
//
//        return new ResponseEntity<>(jwtAuthResponse, HttpStatus.OK);
//    }stare

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@RequestBody LoginDTO loginDto) {
        AuthResponseDTO response = authService.login(loginDto);
        return ResponseEntity.ok(response);
    }
    //Ddodac obsługe błedów runtime aby wysyłąc odpowiednie API użytkownikowi
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterDTO registerDTO){
        String response = authService.register(registerDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody RefreshTokenRequest request) {
        try {
            AuthResponseDTO response = authService.refreshToken(request.refreshToken());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException | UsernameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid refresh token");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }

    //To niedałąaa uzytkownik ma dostep
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getUsers")
    public ResponseEntity<List<Request_UserDTO>> getUsers(){
        return ResponseEntity.ok(
                authService.getAllUsers()
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getTracks")
    public ResponseEntity<List<TrackDataAdminDTO>> getTracksAdmin() {

        System.out.println("=== GET TRACKS CONTROLLER ===");

        List<TrackDataAdminDTO> tracks = trackService.getTracksAdmin();

        return ResponseEntity.ok(tracks);


    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getTracksALL")
    public ResponseEntity<List<TrackDataAdminDTO>> getTracksAdminALL() {

        System.out.println("=== GET TRACKS CONTROLLER ===");

        List<TrackDataAdminDTO> tracks = trackService.getTracksAdminALL();

        return ResponseEntity.ok(tracks);


    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{trackId}/approve")
    public ResponseEntity<?> approveTrack(@PathVariable Long trackId) {

        System.out.println("=== APPROVE TRACK CONTROLLER ===");
        System.out.println("Track ID: " + trackId);

        trackService.approveTrack(trackId);

        return ResponseEntity.ok().build();

    }


//    @PreAuthorize("hasRole('ADMIN')")
//    @GetMapping("/getUsers")
//    public ResponseEntity<List<Request_UserDTO>> getSpecificUsers(){
//        return ResponseEntity.ok(
//                authService.getAllUsers()
//        );
//    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getUser/{id}")
    public ResponseEntity<Request_UserDTO> getUser(@PathVariable long id){
        return ResponseEntity.ok(
                authService.getUser(id)
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/deleteUser/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable long id){
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));

        // Usunięcie powiązań użytkownika z rolami
        user.getRoles().clear();

        authService.deleteUser(id);

        return new ResponseEntity<>("Data deleted successfully", HttpStatus.OK);

    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/suspendUser/{id}")
    public ResponseEntity<String> suspendUser(@PathVariable long id){


        authService.suspendUser(id);

        return new ResponseEntity<>("User suspended successfully", HttpStatus.OK);

    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/unsuspendUser/{id}")
    public ResponseEntity<String> unsuspendUser(@PathVariable long id){


        authService.unsuspendUser(id);

        return new ResponseEntity<>("User unsuspended successfully", HttpStatus.OK);

    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/getUser/updateRole/{id}")
    public ResponseEntity<String> updateUserRole(@PathVariable long id, @RequestParam String newRole) {
        String response = authService.updateUserRole(id, newRole);
        return new ResponseEntity<>(response, HttpStatus.OK);




    }


    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/publishMessage")
    public ResponseEntity<?> publishAdminMessage(@RequestBody AdminMessageDTO adminMessageDTO) {
        authService.publishAdminMessage(adminMessageDTO);
        return ResponseEntity.ok().build();
    }


    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getAllComments")
    public ResponseEntity<List<getAllCommentsAdminDTO>> getAllComments() {

        return ResponseEntity.ok(authService.getAllComments());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/deleteComment/{commentId}")
    public ResponseEntity<?> deleteComment(@PathVariable Long commentId) {
        authService.deleteComment(commentId);
        return ResponseEntity.ok().build();
    }
//
//    @PreAuthorize("hasRole('ADMIN')")
//    @GetMapping("/getUsers")
//    public ResponseEntity<List<Request_UserDTO>> getUsers(){
//        return ResponseEntity.ok(
//                authService.getAllUsers()
//        );
//    }

}