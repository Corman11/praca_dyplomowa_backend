package org.example.backend_praca_dyplomowa.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TrackStartPointDTO {
    private Double latitude;
    private Double longitude;
}