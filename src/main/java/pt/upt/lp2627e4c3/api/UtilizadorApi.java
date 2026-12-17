package pt.upt.lp2627e4c3.api;

import com.fasterxml.jackson.core.type.TypeReference;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

import pt.upt.lp2627e4c3.dto.UtilizadorDTO;
import pt.upt.lp2627e4c3.dto.UtilizadorPedidoDTO;

public class UtilizadorApi {

    private final ApiClient cliente;

    public UtilizadorApi(ApiClient cliente) {
        this.cliente = cliente;
    }


    public List<UtilizadorDTO> listar() throws IOException, InterruptedException {
        return cliente.getJson().readValue(
                cliente.get("/api/utilizadores"),
                new TypeReference<List<UtilizadorDTO>>() {});
    }


    public UtilizadorDTO obter(Long id) throws IOException, InterruptedException {
        return cliente.getJson().readValue(
                cliente.get("/api/utilizadores/" + id), UtilizadorDTO.class);
    }


    public UtilizadorDTO criar(UtilizadorPedidoDTO pedido) throws IOException, InterruptedException {
        return cliente.getJson().readValue(
                cliente.post("/api/utilizadores", pedido), UtilizadorDTO.class);
    }

    public Optional<UtilizadorDTO> procurarPorEmail(String email) throws IOException, InterruptedException {
        return listar().stream()
                .filter(u -> u.email().equalsIgnoreCase(email.trim()))
                .findFirst();
    }
}