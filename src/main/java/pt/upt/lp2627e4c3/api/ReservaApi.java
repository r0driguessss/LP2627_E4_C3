package pt.upt.lp2627e4c3.api;

import com.fasterxml.jackson.core.type.TypeReference;
import java.io.IOException;
import java.util.List;
import pt.upt.lp2627e4c3.dto.ReservaDTO;
import pt.upt.lp2627e4c3.dto.ReservaPedidoDTO;

/** Camada de integração HTTP da área de Reservas — João. */

public class ReservaApi {

    private final ApiClient cliente;

    public ReservaApi(ApiClient cliente) {

        this.cliente = cliente;

    }

    public List<ReservaDTO> listarAtivas() throws IOException, InterruptedException {

        return cliente.getJson().readValue(cliente.get("/api/reservas"), new TypeReference<List<ReservaDTO>>() {});

    }

    public List<ReservaDTO> listarTodas() throws IOException, InterruptedException {

        return cliente.getJson().readValue(cliente.get("/api/reservas/todas"), new TypeReference<List<ReservaDTO>>() {});

    }

    public ReservaDTO obter(Long id) throws IOException, InterruptedException {

        return cliente.getJson().readValue(cliente.get("/api/reservas/" + id), ReservaDTO.class);

    }

    public ReservaDTO criar(ReservaPedidoDTO pedido) throws IOException, InterruptedException {

        return cliente.getJson().readValue(cliente.post("/api/reservas", pedido), ReservaDTO.class);

    }

    public ReservaDTO atualizar(Long id, ReservaPedidoDTO pedido) throws IOException, InterruptedException {

        return cliente.getJson().readValue(cliente.put("/api/reservas/" + id, pedido), ReservaDTO.class);

    }

    public void cancelar(Long id) throws IOException, InterruptedException {

        cliente.delete("/api/reservas/" + id);

    }

    public List<ReservaDTO> listarAtrasos() throws IOException, InterruptedException {

        return cliente.getJson().readValue(cliente.get("/api/reservas/atrasos"), new TypeReference<List<ReservaDTO>>() {});

    }

    // US11 - Anular reserva por não comparência — Pedro
    public ReservaDTO anularPorNaoComparencia(Long id) throws IOException, InterruptedException {

        return cliente.getJson().readValue(
                cliente.post("/api/reservas/" + id + "/nao-comparencia", null),
                ReservaDTO.class);

    }

}