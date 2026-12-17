package pt.upt.lp2627e4c3.dto;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ManutencaoDTO(
        Long idAvaria,
        String estadoRecurso,
        List<Long> reservasEmConflito
) { }