package org.example.backend_praca_dyplomowa.DTO.Route;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class RouteRequestDTO {
    private List<List<Double>> coordinates;
}