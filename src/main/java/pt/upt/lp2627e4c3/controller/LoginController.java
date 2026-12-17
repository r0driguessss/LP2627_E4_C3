package pt.upt.lp2627e4c3.controller;

import java.net.ConnectException;
import java.util.Optional;
import java.util.function.Consumer;

import com.fasterxml.jackson.databind.ObjectMapper;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import pt.upt.lp2627e4c3.api.ApiException;
import pt.upt.lp2627e4c3.api.UtilizadorApi;
import pt.upt.lp2627e4c3.dto.UtilizadorDTO;
import pt.upt.lp2627e4c3.dto.UtilizadorPedidoDTO;


public class LoginController {

    @FXML private TextField campoEmailEntrar;
    @FXML private TextField campoNome;
    @FXML private TextField campoEmailRegisto;
    @FXML private ComboBox<String> campoTipo;
    @FXML private Button botaoEntrar;
    @FXML private Button botaoRegistar;
    @FXML private Label mensagem;

    private UtilizadorApi api;
    private Consumer<UtilizadorDTO> aoEntrar;

    @FXML
    private void initialize() {
        campoTipo.getItems().addAll("CLIENTE", "ADMIN");
        campoTipo.getSelectionModel().selectFirst();
    }


    public void configurar(UtilizadorApi api, Consumer<UtilizadorDTO> aoEntrar) {
        this.api = api;
        this.aoEntrar = aoEntrar;
    }


    @FXML
    private void onEntrar() {
        String email = campoEmailEntrar.getText().trim();
        if (email.isEmpty()) {
            mensagem.setText("Indique o email.");
            return;
        }

        definirOcupado(true);
        mensagem.setText("A verificar...");

        Task<Optional<UtilizadorDTO>> tarefa = new Task<>() {
            @Override
            protected Optional<UtilizadorDTO> call() throws Exception {
                return api.procurarPorEmail(email);
            }
        };
        tarefa.setOnSucceeded(evento -> {
            definirOcupado(false);
            Optional<UtilizadorDTO> resultado = tarefa.getValue();
            if (resultado.isPresent()) {
                mensagem.setText("");
                aoEntrar.accept(resultado.get());
            } else {
                mensagem.setText("Email não encontrado ou utilizador inativo.");
            }
        });
        tarefa.setOnFailed(evento -> {
            definirOcupado(false);
            mensagem.setText(mensagemErro(tarefa.getException()));
        });
        iniciar(tarefa, "login");
    }


    @FXML
    private void onRegistar() {
        String nome = campoNome.getText().trim();
        String email = campoEmailRegisto.getText().trim();
        String tipo = campoTipo.getValue();

        if (nome.isEmpty() || email.isEmpty()) {
            mensagem.setText("Preencha o nome e o email.");
            return;
        }

        definirOcupado(true);
        mensagem.setText("A registar...");

        Task<UtilizadorDTO> tarefa = new Task<>() {
            @Override
            protected UtilizadorDTO call() throws Exception {
                return api.criar(new UtilizadorPedidoDTO(nome, email, tipo));
            }
        };
        tarefa.setOnSucceeded(evento -> {
            definirOcupado(false);
            mensagem.setText("");
            aoEntrar.accept(tarefa.getValue());
        });
        tarefa.setOnFailed(evento -> {
            definirOcupado(false);
            mensagem.setText(mensagemErro(tarefa.getException()));
        });
        iniciar(tarefa, "registo");
    }

    private void definirOcupado(boolean ocupado) {
        botaoEntrar.setDisable(ocupado);
        botaoRegistar.setDisable(ocupado);
    }

    private void iniciar(Task<?> tarefa, String nome) {
        Thread thread = new Thread(tarefa, nome);
        thread.setDaemon(true);
        thread.start();
    }


    private String mensagemErro(Throwable erro) {
        if (erro instanceof ConnectException) {
            return "Não foi possível ligar à API. Está a correr?";
        }
        if (erro instanceof ApiException apiErro) {
            String texto = apiErro.getMessage();
            int inicio = texto.indexOf('{');
            if (inicio >= 0) {
                try {
                    String detalhe = new ObjectMapper().readTree(texto.substring(inicio))
                            .path("erro").asText("");
                    if (!detalhe.isEmpty()) {
                        return detalhe;
                    }
                } catch (Exception ignorado) {

                }
            }
            if (apiErro.getCodigoHttp() == 400) {
                return "Dados inválidos. Verifique o nome e o email.";
            }
            return "Erro HTTP " + apiErro.getCodigoHttp();
        }
        return "Erro: " + erro.getMessage();
    }
}