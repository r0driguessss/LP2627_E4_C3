package pt.upt.lp2627e4c3.dto;

public record AvariaPedidoDTO(
        String descricao,
        Long idUtilizador,
        Long idEspaco,
        Long idEquipamento
) { }