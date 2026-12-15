package pt.upt.lp2627e4c3.dto;

import java.util.List;

/** JSON de entrada utilizado nos POST/PUT de reservas da API da C2. */
public record ReservaPedidoDTO(
        Long idUtilizador,
        Long idEspaco,
        List<Long> idsEquipamentos,
        String dataInicio,
        String dataFim
) { }
