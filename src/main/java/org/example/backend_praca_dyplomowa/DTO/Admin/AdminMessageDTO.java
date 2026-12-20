package org.example.backend_praca_dyplomowa.DTO.Admin;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class AdminMessageDTO {
    String title;
    String message;
    LocalDateTime time;
}
