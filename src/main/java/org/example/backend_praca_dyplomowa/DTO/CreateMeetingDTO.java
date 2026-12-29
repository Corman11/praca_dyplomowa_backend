package org.example.backend_praca_dyplomowa.DTO;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;


@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CreateMeetingDTO {

    @Size(min =3, max = 60)
    private String name;

    @NotNull
    @FutureOrPresent(message = "Data spotkania musi być jutro")
    private LocalDateTime dateTime;

    private String description;



    private List<Long> participantIds;

    private Long trackID;
}
