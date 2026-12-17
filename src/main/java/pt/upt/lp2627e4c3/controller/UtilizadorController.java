package pt.upt.lp2627e4c3.controller;

import java.net.ConnectException;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import pt.upt.lp2627e4c3.api.ApiException;
import pt.upt.lp2627e4c3.api.UtilizadorApi;
import pt.upt.lp2627e4c3.dto.UtilizadorDTO;
import pt.upt.lp2627e4c3.dto.UtilizadorPedidoDTO;


public class UtilizadorController {

    @FXML private TableView<UtilizadorDTO> tabela;
    @FXML private TableColumn<UtilizadorDTO, Long> colunaId;
    @FXML private TableColumn<UtilizadorDTO, String> colunaNome;
    @FXML private TableColumn<UtilizadorDTO, String> colunaEmail;
    @FXML private TableColumn<UtilizadorDTO, String> colunaTipo;
    @FXML private TableColumn<UtilizadorDTO, String> colunaEstado;
    @FXML private TextField campoNome;
    @FXML private TextField campoEmail;
    @FXML private ComboBox<String> campoTipo;
    @FXML private Button botaoCriar;
    @FXML private Label estado;

    private UtilizadorApi api;

    @FXML
    private void initialize() {
        colunaId.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().id()));
        colunaNome.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().nome()));
        colunaEmail.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().email()));
        colunaTipo.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().tipo()));
        colunaEstado.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().estado()));
        tabela.setPlaceholder(new Label("Não existem utilizadores ativos."));

        campoTipo.getItems().addAll("CLIENTE", "ADMIN");
        campoTipo.getSelectionModel().selectFirst();
    }


    public void definirApi(UtilizadorApi api) {
        this.api = api;
        carregar();
    }

    @FXML
    private void onAtualizar() {
        carregar();
    }

    private void carregar() {
        estado.setText("A carregar utilizadores...");
        Task<List<UtilizadorDTO>> tarefa = new Task<>() {
            @Override
            protected List<UtilizadorDTO> call() throws Exception {
                return api.listar();
            }
        };
        tarefa.setOnSucceeded(e -> {
            tabela.setItems(FXCollections.observableArrayList(tarefa.getValue()));
            estado.setText(tarefa.getValue().size() + " utilizadores ativos");
        });
        tarefa.setOnFailed(e -> estado.setText(mensagemErro(tarefa.getException())));
        iniciar(tarefa, "listar-utilizadores");
    }

    @FXML
    private void onCriar() {
        String nome = campoNome.getText().trim();
        String email = campoEmail.getText().trim();
        String tipo = campoTipo.getValue();

        if (nome.isEmpty() || email.isEmpty()) {
            mostrarErro("Preencha o nome e o email.");
            return;
        }

        botaoCriar.setDisable(true);
        estado.setText("A criar utilizador...");

        Task<UtilizadorDTO> tarefa = new Task<>() {
            @Override
            protected UtilizadorDTO call() throws Exception {
                return api.criar(new UtilizadorPedidoDTO(nome, email, tipo));
            }
        };
        tarefa.setOnSucceeded(e -> {
            botaoCriar.setDisable(false);
            campoNome.clear();
            campoEmail.clear();
            estado.setText("Utilizador #" + tarefa.getValue().id() + " criado.");
            carregar();
        });
        tarefa.setOnFailed(e -> {
            botaoCriar.setDisable(false);
            estado.setText("Não foi possível criar o utilizador.");
            mostrarErro(mensagemErro(tarefa.getException()));
        });
        iniciar(tarefa, "criar-utilizador");
    }

    private void iniciar(Task<?> tarefa, String nome) {
        Thread thread = new Thread(tarefa, nome);
        thread.setDaemon(true);
        thread.start();
    }

    private void mostrarErro(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setHeaderText("Gestão de utilizadores");
        alerta.setContentText(mensagem);
        alerta.showAndWait();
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