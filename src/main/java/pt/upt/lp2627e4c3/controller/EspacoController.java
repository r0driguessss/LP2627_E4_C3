package pt.upt.lp2627e4c3.controller;

import java.util.List;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import pt.upt.lp2627e4c3.api.EspacoApi;
import pt.upt.lp2627e4c3.dto.EspacoDTO;

public class EspacoController {

    @FXML private TableView<EspacoDTO> tabela;

    @FXML private TableColumn<EspacoDTO, Long> colunaId;
    @FXML private TableColumn<EspacoDTO, String> colunaNome;
    @FXML private TableColumn<EspacoDTO, String> colunaTipo;
    @FXML private TableColumn<EspacoDTO, String> colunaDescricao;
    @FXML private TableColumn<EspacoDTO, Integer> colunaLotacao;
    @FXML private TableColumn<EspacoDTO, String> colunaAbertura;
    @FXML private TableColumn<EspacoDTO, String> colunaFecho;
    @FXML private TableColumn<EspacoDTO, String> colunaEstado;

    @FXML private Button botaoAtualizar;
    @FXML private Button botaoPesquisar;
    @FXML private TextField campoId;
    @FXML private Label estado;

    private EspacoApi api;

    // Associar os dados às colunas
    @FXML
    private void initialize() {

        colunaId.setCellValueFactory(dados ->
            new ReadOnlyObjectWrapper<>(dados.getValue().id()));

        colunaNome.setCellValueFactory(dados ->
            new ReadOnlyStringWrapper(dados.getValue().nome()));

        colunaTipo.setCellValueFactory(dados ->
            new ReadOnlyStringWrapper(dados.getValue().tipo()));

        colunaDescricao.setCellValueFactory(dados ->
            new ReadOnlyStringWrapper(dados.getValue().descricao()));

        colunaLotacao.setCellValueFactory(dados ->
            new ReadOnlyObjectWrapper<>(dados.getValue().lotacaoMaxima()));

        colunaAbertura.setCellValueFactory(dados ->
            new ReadOnlyStringWrapper(dados.getValue().horaAbertura()));

        colunaFecho.setCellValueFactory(dados ->
            new ReadOnlyStringWrapper(dados.getValue().horaFecho()));

        colunaEstado.setCellValueFactory(dados ->
            new ReadOnlyStringWrapper(dados.getValue().estado()));

        tabela.setPlaceholder(
                new Label("Não existem espaços para apresentar."));
    }

    public void definirApi(EspacoApi api) {

        this.api = api;
        carregarEspacos(null);
    }

    // Atualizar a listagem
    @FXML
    private void onAtualizar() {

        campoId.clear();
        carregarEspacos(null);
    }

    // Pesquisar espaço por ID
    @FXML
    private void onPesquisar() {

        try {

            long id = Long.parseLong(campoId.getText().trim());

            if (id <= 0) {

                estado.setText("Introduza um ID positivo.");
                return;
            }

            carregarEspacos(id);

        } catch (NumberFormatException e) {

            estado.setText("Introduza um ID válido.");
        }
    }

    // Consultar a API sem bloquear a interface
    private void carregarEspacos(Long id) {

        if (api == null) {

            estado.setText("API não configurada.");
            return;
        }

        botaoAtualizar.setDisable(true);
        botaoPesquisar.setDisable(true);

        estado.setText("A carregar espaços...");

        Task<List<EspacoDTO>> tarefa = new Task<>() {

            @Override
            protected List<EspacoDTO> call() throws Exception {

                if (id == null) {
                    return api.listar();
                }

                return List.of(api.obter(id));
            }
        };

        tarefa.setOnSucceeded(evento -> {

            List<EspacoDTO> espacos = tarefa.getValue();

            tabela.setItems(
                    FXCollections.observableArrayList(espacos));

            estado.setText(
                    espacos.size() + " espaço(s) encontrado(s)");

            botaoAtualizar.setDisable(false);
            botaoPesquisar.setDisable(false);
        });

        tarefa.setOnFailed(evento -> {

            estado.setText(
                    "Erro: " + tarefa.getException().getMessage());

            botaoAtualizar.setDisable(false);
            botaoPesquisar.setDisable(false);
        });

        Thread thread = new Thread(tarefa);
        thread.setDaemon(true);
        thread.start();
    }
}