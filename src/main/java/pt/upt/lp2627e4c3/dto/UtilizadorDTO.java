package pt.upt.lp2627e4c3.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UtilizadorDTO(
        Long id,
        String nome,
        String email,
        String tipo,
        String estado
) { }