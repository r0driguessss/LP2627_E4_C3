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
import pt.upt.lp2627e4c3.api.ReservaApi;
import pt.upt.lp2627e4c3.dto.ReservaDTO;

public class ReservaController {

    @FXML private TableView<ReservaDTO> tabela;
    @FXML private TableColumn<ReservaDTO, Long> colunaId;
    @FXML private TableColumn<ReservaDTO, Long> colunaUtilizador;
    @FXML private TableColumn<ReservaDTO, Long> colunaEspaco;
    @FXML private TableColumn<ReservaDTO, String> colunaEquipamentos;
    @FXML private TableColumn<ReservaDTO, String> colunaInicio;
    @FXML private TableColumn<ReservaDTO, String> colunaFim;
    @FXML private TableColumn<ReservaDTO, String> colunaEstado;
    @FXML private Button botaoAtualizar;
    @FXML private Label estado;

    private ReservaApi api;

    @FXML
    private void initialize() {
        colunaId.setCellValueFactory(dados ->
                new ReadOnlyObjectWrapper<>(dados.getValue().id()));
        colunaUtilizador.setCellValueFactory(dados ->
                new ReadOnlyObjectWrapper<>(dados.getValue().idUtilizador()));
        colunaEspaco.setCellValueFactory(dados ->
                new ReadOnlyObjectWrapper<>(dados.getValue().idEspaco()));
        colunaEquipamentos.setCellValueFactory(dados ->
                new ReadOnlyStringWrapper(dados.getValue().idsEquipamentos() == null
                        ? "-" : dados.getValue().idsEquipamentos().toString()));
        colunaInicio.setCellValueFactory(dados ->
                new ReadOnlyStringWrapper(formatarData(dados.getValue().dataInicio())));
        colunaFim.setCellValueFactory(dados ->
                new ReadOnlyStringWrapper(formatarData(dados.getValue().dataFim())));
        colunaEstado.setCellValueFactory(dados ->
                new ReadOnlyStringWrapper(dados.getValue().estado() == null
                        ? "-" : dados.getValue().estado()));

        tabela.setPlaceholder(new Label("Não existem reservas para apresentar."));
    }

    // O MainApp fornece o cliente da API após carregar o FXML.
    public void definirApi(ReservaApi api) {
        this.api = api;
        carregarReservas();
    }

    @FXML
    private void onAtualizar() {
        carregarReservas();
    }

    private void carregarReservas() {
        if (api == null) {
            estado.setText("Ligação à API não configurada.");
            return;
        }

        botaoAtualizar.setDisable(true);
        estado.setText("A carregar reservas...");

        Task<List<ReservaDTO>> tarefa = new Task<>() {
            @Override
            protected List<ReservaDTO> call() throws Exception {
                return api.listarTodas();
            }
        };

        tarefa.setOnSucceeded(evento -> {
            List<ReservaDTO> reservas = tarefa.getValue();
            tabela.setItems(FXCollections.observableArrayList(reservas));
            estado.setText(reservas.size() + " reserva(s) encontrada(s)");
            botaoAtualizar.setDisable(false);
        });

        tarefa.setOnFailed(evento -> {
            estado.setText("Erro ao carregar reservas: " + tarefa.getException());
            botaoAtualizar.setDisable(false);
        });

        Thread thread = new Thread(tarefa, "listar-reservas");
        thread.setDaemon(true);
        thread.start();
    }

    private String formatarData(String data) {
        return data == null ? "-" : data.replace('T', ' ');
    }
}
