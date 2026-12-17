package pt.upt.lp2627e4c3.api;

import com.fasterxml.jackson.core.type.TypeReference;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import pt.upt.lp2627e4c3.dto.EquipamentoDTO;
import pt.upt.lp2627e4c3.dto.EquipamentoPedidoDTO;
import pt.upt.lp2627e4c3.dto.ReservaDTO;

public class EquipamentoApi {

    private final ApiClient cliente;

    public EquipamentoApi(ApiClient cliente) {
        this.cliente = cliente;
    }

    // Listar equipamentos
    public List<EquipamentoDTO> listar()
            throws IOException, InterruptedException {

        return cliente.getJson().readValue(
                cliente.get("/api/equipamentos"),
                new TypeReference<List<EquipamentoDTO>>() {});
    }

    // Consultar equipamento por ID
    public EquipamentoDTO obter(Long id)
            throws IOException, InterruptedException {

        return cliente.getJson().readValue(
                cliente.get("/api/equipamentos/" + id),
                EquipamentoDTO.class);
    }

    // Criar equipamento
    public EquipamentoDTO criar(EquipamentoPedidoDTO pedido)
            throws IOException, InterruptedException {

        return cliente.getJson().readValue(
                cliente.post("/api/equipamentos", pedido),
                EquipamentoDTO.class);
    }

    // Atualizar equipamento
    public EquipamentoDTO atualizar(
            Long id, EquipamentoPedidoDTO pedido)
            throws IOException, InterruptedException {

        return cliente.getJson().readValue(
                cliente.put("/api/equipamentos/" + id, pedido),
                EquipamentoDTO.class);
    }

    // Inativar equipamento
    public void inativar(Long id)
            throws IOException, InterruptedException {

        cliente.delete("/api/equipamentos/" + id);
    }

    // US12 - Registar levantamento
    public void registarLevantamento(
            Long reservaId, Long equipamentoId)
            throws IOException, InterruptedException {

        ReservaDTO reserva =
                new ReservaApi(cliente).obter(reservaId);

        if (!"ATIVA".equals(reserva.estado())) {

            throw new IllegalStateException(
                    "A reserva não está ativa.");
        }

        if (reserva.idsEquipamentos() == null
                || !reserva.idsEquipamentos()
                           .contains(equipamentoId)) {

            throw new IllegalStateException(
                    "O equipamento não pertence à reserva.");
        }

        LocalDateTime agora = LocalDateTime.now();

        LocalDateTime inicio =
                LocalDateTime.parse(reserva.dataInicio());

        LocalDateTime fim =
                LocalDateTime.parse(reserva.dataFim());

        if (agora.isBefore(inicio) || !agora.isBefore(fim)) {

            throw new IllegalStateException(
                    "O levantamento está fora do horário da reserva.");
        }

        cliente.post(
                "/api/movimentacoes/levantamento/"
                + reservaId + "/" + equipamentoId,
                null);
    }

    // US14 - Registar devolução
    public void registarDevolucao(
            Long reservaId, Long equipamentoId)
            throws IOException, InterruptedException {

        cliente.post(
                "/api/movimentacoes/devolucao/"
                + reservaId + "/" + equipamentoId,
                null);
    }
}