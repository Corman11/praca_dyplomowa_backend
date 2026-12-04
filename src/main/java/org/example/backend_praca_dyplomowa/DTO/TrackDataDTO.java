package org.example.backend_praca_dyplomowa.DTO;


import jakarta.persistence.SequenceGenerator;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
//To w sumie nieużywane jest
public class TrackDataDTO {

    private Long id;

    private String name;

    private String creator_name;

    private String description;

    private String track_type;
}
