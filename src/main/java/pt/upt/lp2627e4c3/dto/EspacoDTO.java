package pt.upt.lp2627e4c3.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EspacoDTO(
        Long id,
        String nome,
        String tipo,
        String descricao,
        Integer lotacaoMaxima,
        String horaAbertura,
        String horaFecho,
        String estado
) {
}