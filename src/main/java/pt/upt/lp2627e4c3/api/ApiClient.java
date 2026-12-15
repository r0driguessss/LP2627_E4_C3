package pt.upt.lp2627e4c3.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Cliente HTTP reutilizável para os quatro módulos JavaFX do grupo. */
public class ApiClient {
    private final String enderecoBase;
    private final HttpClient cliente;
    private final ObjectMapper json;

    public ApiClient(String enderecoBase) {
        this.enderecoBase = enderecoBase.replaceAll("/+$", "");
        this.cliente = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5)).build();
        this.json = new ObjectMapper();
    }

    public ObjectMapper getJson() {
        return json;
    }

    public String get(String caminho) throws IOException, InterruptedException {
        return enviar("GET", caminho, null);
    }

    public String post(String caminho, Object dados) throws IOException, InterruptedException {
        return enviar("POST", caminho, dados);
    }

    public String put(String caminho, Object dados) throws IOException, InterruptedException {
        return enviar("PUT", caminho, dados);
    }

    public void delete(String caminho) throws IOException, InterruptedException {
        enviar("DELETE", caminho, null);
    }

    private String enviar(String metodo, String caminho, Object dados)
            throws IOException, InterruptedException {
        HttpRequest.Builder pedido = HttpRequest.newBuilder()
                .uri(URI.create(enderecoBase + caminho))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json");
        if (dados != null) {
            String corpo = serializar(dados);
            pedido.header("Content-Type", "application/json");
            pedido.method(metodo, HttpRequest.BodyPublishers.ofString(corpo));
        } else {
            pedido.method(metodo, HttpRequest.BodyPublishers.noBody());
        }
        HttpResponse<String> resposta = cliente.send(pedido.build(), HttpResponse.BodyHandlers.ofString());
        if (resposta.statusCode() < 200 || resposta.statusCode() >= 300) {
            throw new ApiException(resposta.statusCode(), resposta.body());
        }
        return resposta.body();
    }

    private String serializar(Object dados) throws JsonProcessingException {
        return json.writeValueAsString(dados);
    }
}
