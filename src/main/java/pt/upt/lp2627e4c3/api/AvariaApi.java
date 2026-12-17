package pt.upt.lp2627e4c3.api;

import com.fasterxml.jackson.core.type.TypeReference;
import java.io.IOException;
import java.util.List;

import pt.upt.lp2627e4c3.dto.AvariaDTO;
import pt.upt.lp2627e4c3.dto.AvariaPedidoDTO;
import pt.upt.lp2627e4c3.dto.ManutencaoDTO;


public class AvariaApi {

    private final ApiClient cliente;

    public AvariaApi(ApiClient cliente) {
        this.cliente = cliente;
    }


    public List<AvariaDTO> listar() throws IOException, InterruptedException {
        return cliente.getJson().readValue(
                cliente.get("/api/avarias"),
                new TypeReference<List<AvariaDTO>>() {});
    }


    public AvariaDTO registar(AvariaPedidoDTO pedido) throws IOException, InterruptedException {
        return cliente.getJson().readValue(
                cliente.post("/api/avarias", pedido), AvariaDTO.class);
    }

    public ManutencaoDTO colocarEmManutencao(Long id) throws IOException, InterruptedException {
        return cliente.getJson().readValue(
                cliente.post("/api/avarias/" + id + "/manutencao", null), ManutencaoDTO.class);
    }

    // US18 - Encerrar avaria
    public AvariaDTO encerrarAvaria(Long id) throws IOException, InterruptedException {
        return cliente.getJson().readValue(
                cliente.post("/api/avarias/" + id + "/encerramento", null), AvariaDTO.class);
    }
}