package pt.upt.lp2627e4c3.api;

import com.fasterxml.jackson.core.type.TypeReference;
import java.io.IOException;
import java.util.List;

import pt.upt.lp2627e4c3.dto.EquipamentoDTO;
import pt.upt.lp2627e4c3.dto.EquipamentoPedidoDTO;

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
}