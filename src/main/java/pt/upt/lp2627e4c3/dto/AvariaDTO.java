package pt.upt.lp2627e4c3.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AvariaDTO(
        Long id,
        String descricao,
        String estado,
        String dataRegisto,
        String dataFecho,
        Long idUtilizador,
        Long idEspaco,
        Long idEquipamento
) { }