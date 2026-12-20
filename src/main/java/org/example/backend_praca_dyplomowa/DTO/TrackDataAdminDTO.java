package org.example.backend_praca_dyplomowa.DTO;


import jakarta.persistence.SequenceGenerator;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class TrackDataAdminDTO {

    private Long id;
    private String name;
    private String creator_name;
    private String description;
    private String track_type;

    private Boolean contentApprovedByAdmin;

    private List<TrackImageDTO> images;


}
