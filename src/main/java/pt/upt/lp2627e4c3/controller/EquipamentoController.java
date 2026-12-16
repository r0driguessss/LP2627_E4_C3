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

import pt.upt.lp2627e4c3.api.EquipamentoApi;
import pt.upt.lp2627e4c3.dto.EquipamentoDTO;

public class EquipamentoController {

    @FXML private TableView<EquipamentoDTO> tabela;

    @FXML private TableColumn<EquipamentoDTO, Long> colunaId;
    @FXML private TableColumn<EquipamentoDTO, String> colunaCodigo;
    @FXML private TableColumn<EquipamentoDTO, String> colunaNome;
    @FXML private TableColumn<EquipamentoDTO, String> colunaCategoria;
    @FXML private TableColumn<EquipamentoDTO, String> colunaDescricao;
    @FXML private TableColumn<EquipamentoDTO, String> colunaEstado;

    @FXML private Button botaoAtualizar;
    @FXML private Button botaoPesquisar;
    @FXML private TextField campoId;
    @FXML private Label estado;

    private EquipamentoApi api;

    // Associar os dados às colunas da tabela
    @FXML
    private void initialize() {

        colunaId.setCellValueFactory(dados ->new ReadOnlyObjectWrapper<>(dados.getValue().id()));

        colunaCodigo.setCellValueFactory(dados ->new ReadOnlyStringWrapper(dados.getValue().codigoInventario()));

        colunaNome.setCellValueFactory(dados ->new ReadOnlyStringWrapper(dados.getValue().nome()));

        colunaCategoria.setCellValueFactory(dados ->new ReadOnlyStringWrapper(dados.getValue().categoria()));

        colunaDescricao.setCellValueFactory(dados ->new ReadOnlyStringWrapper(dados.getValue().descricao()));

        colunaEstado.setCellValueFactory(dados ->new ReadOnlyStringWrapper(dados.getValue().estado()));

        tabela.setPlaceholder(new Label("Não existem equipamentos para apresentar."));
    }

    public void definirApi(EquipamentoApi api) {
        this.api = api;
        carregarEquipamentos(null);
    }

    @FXML
    private void onAtualizar() {
        campoId.clear();
        carregarEquipamentos(null);
    }

    @FXML
    private void onPesquisar() {

        try {
            long id = Long.parseLong(campoId.getText().trim());

            if (id <= 0) {
                estado.setText("Introduza um ID positivo.");
                return;
            }

            carregarEquipamentos(id);

        } catch (NumberFormatException e) {
            estado.setText("Introduza um ID válido.");
        }
    }

    // Consultar a API sem bloquear a interface
    private void carregarEquipamentos(Long id) {

        if (api == null) {
            estado.setText("API não configurada.");
            return;
        }

        botaoAtualizar.setDisable(true);
        botaoPesquisar.setDisable(true);

        estado.setText("A carregar equipamentos...");

        Task<List<EquipamentoDTO>> tarefa = new Task<>() {

            @Override
            protected List<EquipamentoDTO> call() throws Exception {

                if (id == null) {
                    return api.listar();
                }

                return List.of(api.obter(id));
            }
        };

        tarefa.setOnSucceeded(evento -> {

            List<EquipamentoDTO> equipamentos = tarefa.getValue();

            tabela.setItems(
                    FXCollections.observableArrayList(equipamentos));

            estado.setText(
                    equipamentos.size() + " equipamento(s) encontrado(s)");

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