package pt.upt.lp2627e4c3.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EquipamentoDTO(
        Long id,
        String codigoInventario,
        String nome,
        String categoria,
        String descricao,
        String estado
) {
}