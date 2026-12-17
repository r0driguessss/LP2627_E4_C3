package pt.upt.lp2627e4c3.dto;

public record EspacoPedidoDTO(
        String nome,
        String tipo,
        String descricao,
        int lotacaoMaxima,
        String horaAbertura,
        String horaFecho
) {
}