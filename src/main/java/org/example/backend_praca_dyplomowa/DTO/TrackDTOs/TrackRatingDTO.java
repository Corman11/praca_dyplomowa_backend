package org.example.backend_praca_dyplomowa.DTO.TrackDTOs;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TrackRatingDTO {

    @NotNull
    @Min(1)
    @Max(5)
    private Integer rating;

    @Size(max = 150, message = "Komentarz może mieć maksymalnie 150 znaków")
    private String comment;
}