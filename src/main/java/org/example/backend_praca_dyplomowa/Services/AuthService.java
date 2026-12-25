package org.example.backend_praca_dyplomowa.Services;

import org.example.backend_praca_dyplomowa.DTO.Admin.AdminMessageDTO;
import org.example.backend_praca_dyplomowa.DTO.Admin.getAllCommentsAdminDTO;
import org.example.backend_praca_dyplomowa.DTO.LoginDTO;
import org.example.backend_praca_dyplomowa.DTO.Token.AuthResponseDTO;
import org.example.backend_praca_dyplomowa.DTO.RegisterDTO;
import org.example.backend_praca_dyplomowa.DTO.Request_UserDTO;
import org.example.backend_praca_dyplomowa.Entity.User;

import java.util.List;

public interface AuthService {
    AuthResponseDTO login(LoginDTO loginDTO);

    AuthResponseDTO refreshToken(String refreshToken);


    String register(RegisterDTO registerDTO);
    List<Request_UserDTO> getAllUsers();
    Request_UserDTO getUser(long id);
    void deleteUser(long id);
    void suspendUser(long id);
    void unsuspendUser(long id);

    String updateUserRole(long id, String new_role);

    void publishAdminMessage(AdminMessageDTO adminMessageDTO);

    List<getAllCommentsAdminDTO> getAllComments();
    void deleteComment(long commentId);
}
