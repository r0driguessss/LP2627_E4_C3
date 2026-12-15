package pt.upt.lp2627e4c3.dto;

import java.util.List;

/** Campos JSON recebidos no GET /api/reservas, conforme a API da C2. */
public record ReservaDTO(
        Long id,
        String dataInicio,
        String dataFim,
        String estado,
        String motivoCancelamento,
        Long idUtilizador,
        Long idEspaco,
        List<Long> idsEquipamentos
) { }
