package pt.upt.lp2627e4c3.api;

import com.fasterxml.jackson.core.type.TypeReference;
import java.io.IOException;
import java.util.List;

import pt.upt.lp2627e4c3.dto.EspacoDTO;
import pt.upt.lp2627e4c3.dto.EspacoPedidoDTO;

public class EspacoApi {

    private final ApiClient cliente;

    public EspacoApi(ApiClient cliente) {
        this.cliente = cliente;
    }

    // Listar todos os espaços
    public List<EspacoDTO> listar()
            throws IOException, InterruptedException {

        return cliente.getJson().readValue(
                cliente.get("/api/espacos"),
                new TypeReference<List<EspacoDTO>>() {});
    }

    // Consultar espaço por ID
    public EspacoDTO obter(Long id)
            throws IOException, InterruptedException {

        return cliente.getJson().readValue(
                cliente.get("/api/espacos/" + id),
                EspacoDTO.class);
    }

    // Criar espaço
    public EspacoDTO criar(EspacoPedidoDTO pedido)
            throws IOException, InterruptedException {

        return cliente.getJson().readValue(
                cliente.post("/api/espacos", pedido),
                EspacoDTO.class);
    }

    // Atualizar espaço
    public EspacoDTO atualizar(
            Long id, EspacoPedidoDTO pedido)
            throws IOException, InterruptedException {

        return cliente.getJson().readValue(
                cliente.put("/api/espacos/" + id, pedido),
                EspacoDTO.class);
    }

    // Inativar espaço
    public void inativar(Long id)
            throws IOException, InterruptedException {

        cliente.delete("/api/espacos/" + id);
    }
}