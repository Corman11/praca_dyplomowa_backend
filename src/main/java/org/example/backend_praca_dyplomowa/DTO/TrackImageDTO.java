package org.example.backend_praca_dyplomowa.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TrackImageDTO {
    private Long id;
    private String fileName;
    private String url;
}
