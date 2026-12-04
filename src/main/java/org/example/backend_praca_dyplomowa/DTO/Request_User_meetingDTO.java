package org.example.backend_praca_dyplomowa.DTO;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Request_User_meetingDTO {

    Long id;
    String name;
    String email;
}
