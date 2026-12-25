package org.example.backend_praca_dyplomowa.Services;

import lombok.AllArgsConstructor;
import org.example.backend_praca_dyplomowa.Component.JwtTokenProvider;
import org.example.backend_praca_dyplomowa.DTO.Admin.AdminMessageDTO;
import org.example.backend_praca_dyplomowa.DTO.Admin.getAllCommentsAdminDTO;
import org.example.backend_praca_dyplomowa.DTO.LoginDTO;
import org.example.backend_praca_dyplomowa.DTO.RegisterDTO;
import org.example.backend_praca_dyplomowa.DTO.Request_UserDTO;
import org.example.backend_praca_dyplomowa.DTO.Token.AuthResponseDTO;
import org.example.backend_praca_dyplomowa.Entity.AdminMessage;
import org.example.backend_praca_dyplomowa.Entity.Role;
import org.example.backend_praca_dyplomowa.Entity.TrackRating;
import org.example.backend_praca_dyplomowa.Entity.User;
import org.example.backend_praca_dyplomowa.Repositories.AdminMessageRepository;
import org.example.backend_praca_dyplomowa.Repositories.RoleRepository;
import org.example.backend_praca_dyplomowa.Repositories.TrackRatingRepository;
import org.example.backend_praca_dyplomowa.Repositories.UserRepository;
import org.hibernate.annotations.NotFound;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@AllArgsConstructor
public class AuthServiceImplement implements AuthService {

    private final JwtTokenProvider jwtTokenProvider;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final TrackRatingRepository trackRatingRepository;
    private final AdminMessageRepository adminMessageRepository;

    private AuthenticationManager authenticationManager;
    private final UserService userService;


    private final PasswordEncoder passwordEncoder;

    @Override
    public AuthResponseDTO login(LoginDTO loginDto) {

        // 1. Sprawdzenie, czy użytkownik istnieje
        User user = userRepository.findByUsernameOrEmail(
                loginDto.getUsernameOrEmail(),
                loginDto.getUsernameOrEmail()
        ).orElseThrow(() ->
                new UsernameNotFoundException("Nie znaleziono użytkownika")
        );

        // 2. Sprawdzenie zawieszenia konta
        if (Boolean.TRUE.equals(user.getAccount_suspended())) {
            throw new RuntimeException("Twoje konto zostało zawieszone.");
        }

        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                loginDto.getUsernameOrEmail(),
                loginDto.getPassword()
        ));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String accessToken = jwtTokenProvider.generateToken(authentication);
        String refreshToken = jwtTokenProvider.generateRefreshToken(authentication.getName());

        return new AuthResponseDTO(accessToken, refreshToken);
    }

    @Override
    public String register(RegisterDTO registerDTO) {
        // Implement registration logic here

        if (registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            User user = new User();
            user.setUsername(registerDTO.getUsername());
            user.setEmail(registerDTO.getEmail());
            user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));

            Role userRole = roleRepository.findByName("ROLE_USER")
                    .orElseThrow(() -> new RuntimeException("User Role not set."));
            user.getRoles().add(userRole);
            userRepository.save(user);
            return "User registered successfully";
        } else {
            throw new IllegalArgumentException("Passwords do not match");

        }
    }

    @Override
    public AuthResponseDTO refreshToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()
                || !jwtTokenProvider.validateToken(refreshToken)
                || !jwtTokenProvider.isRefreshToken(refreshToken)) {
            throw new IllegalArgumentException("Invalid refresh token");
        }

        String username = jwtTokenProvider.getUsername(refreshToken);

        User user = userRepository.findByUsernameOrEmail(username, username)
                .orElseThrow(() -> new UsernameNotFoundException("Nie znaleziono użytkownika"));

        if (Boolean.TRUE.equals(user.getAccount_suspended())) {
            throw new RuntimeException("Twoje konto zostało zawieszone.");
        }

        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .filter(role -> role != null && role.startsWith("ROLE_"))
                .toList();

        String newAccessToken = jwtTokenProvider.generateAccessToken(username, roles);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(username);

        return new AuthResponseDTO(newAccessToken, newRefreshToken);
    }

    @Override
    public List<Request_UserDTO> getAllUsers() {
        List<User> users =  userRepository.findAll();

        List<Request_UserDTO> user_request = new ArrayList<>();


        ///UZYWAC STREAM API
        for(User user: users){
            Request_UserDTO userDTO = new Request_UserDTO();
            userDTO.setId(user.getId());
            userDTO.setUsername(user.getUsername());
            userDTO.setAccoutCreationDate(user.getAccount_creationDate());
            userDTO.setEmail(user.getEmail());

            user_request.add(userDTO);
        }

        return user_request;
    }

    @Override
    public Request_UserDTO getUser(long id){
        User user = userRepository.findById(id).orElseThrow(() -> new UsernameNotFoundException("User with id " + id + " not found"));

        Request_UserDTO requestUserDTO = new Request_UserDTO();

        requestUserDTO.setId(user.getId());
        requestUserDTO.setUsername(user.getName());
        requestUserDTO.setEmail(user.getEmail());
        requestUserDTO.setAccoutCreationDate(user.getAccount_creationDate());

        return requestUserDTO;
    }

    @Override
    public void deleteUser(long id){
        User user = userRepository.findById(id).orElseThrow(() -> new UsernameNotFoundException("User with id " + id + " not found"));

        userRepository.delete(user);

    }


    @Override
    public void suspendUser(long id){
        User user = userRepository.findById(id).orElseThrow(() -> new UsernameNotFoundException("User with id " + id + " not found"));


        user.setAccount_suspended(true);
        userRepository.save(user);

    }

    @Override
    public void unsuspendUser(long id){
        User user = userRepository.findById(id).orElseThrow(() -> new UsernameNotFoundException("User with id " + id + " not found"));


        user.setAccount_suspended(true);
        userRepository.save(user);

    }

    public String updateUserRole(long id, String new_role){

        User user = userRepository.findById(id).orElseThrow(() -> new UsernameNotFoundException("User with id " + id + " not found"));

        Role role = roleRepository.findByName(new_role).orElseThrow(() -> new RuntimeException("Role not found"));

        Set<Role> roles = user.getRoles();

        roles.add(role);

        user.setRoles(roles);

        userRepository.save(user);

        return "User role updated successfully";

    }


    public void publishAdminMessage(AdminMessageDTO adminMessageDTO) {
        // Implement logic to publish an admin message
        // This could involve saving the message to a database or sending it to users
        System.out.println("Admin Message Published: " + adminMessageDTO.getTitle() + " - " + adminMessageDTO.getMessage());

        AdminMessage adminMessage = new AdminMessage();

        adminMessage.setTitle(adminMessageDTO.getTitle());
        adminMessage.setMessage(adminMessageDTO.getMessage());
        adminMessage.setDateTime(LocalDateTime.now());

        adminMessageRepository.save(adminMessage);


    }

    public List<getAllCommentsAdminDTO> getAllComments() {


        List<getAllCommentsAdminDTO> comments = trackRatingRepository.findAll()
                .stream().
                filter(trackRating ->
                        trackRating.getComment() != null && !trackRating.getComment().isEmpty()
                )
                .map(trackRating -> new getAllCommentsAdminDTO(
                        trackRating.getUser().getId(),
                        trackRating.getTrack().getId(),
                        trackRating.getUser().getUsername(),
                        trackRating.getTrack().getName(),
                        trackRating.getId(),
                        trackRating.getComment(),
                        trackRating.getCreatedAt()
                ))
                .toList();

        return comments;
    }

    public void deleteComment(long commentId) {
        TrackRating trackRating = trackRatingRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        trackRating.setComment(null);

        trackRatingRepository.save(trackRating);
    }



}







