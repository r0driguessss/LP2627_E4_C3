package pt.upt.lp2627e4c3.controller;

import java.util.List;
import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Modality;
import javafx.stage.Stage;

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
    @FXML private Button botaoTodas;
    @FXML private Button botaoAtrasos;
    @FXML private Button botaoAtualizar;
    @FXML private Label filtroAtual;
    @FXML private Label estado;

    private ReservaApi api;
    private boolean aMostrarAtrasos = false;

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
        carregarReservas(false);
    }

    @FXML
    private void onCriarReserva() {
        if (api == null) {
            estado.setText("Ligação à API não configurada.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/reserva-form.fxml"));
            Parent formulario = loader.load();

            Stage janela = new Stage();
            janela.setTitle("Criar reserva");
            janela.initOwner(tabela.getScene().getWindow());
            janela.initModality(Modality.WINDOW_MODAL);
            janela.setScene(new Scene(formulario));

            ReservaFormController controlador = loader.getController();
            controlador.configurar(api, () -> carregarReservas(false));
            janela.show();
        } catch (IOException erro) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setHeaderText("Não foi possível abrir o formulário");
            alerta.setContentText(erro.getMessage());
            alerta.showAndWait();
        }
    }

    @FXML
    private void onMostrarTodas() {
        carregarReservas(false);
    }

    @FXML
    private void onMostrarAtrasos() {
        carregarReservas(true);
    }

    @FXML
    private void onAtualizar() {
        carregarReservas(aMostrarAtrasos);
    }

    private void carregarReservas(boolean apenasAtrasos) {
        if (api == null) {
            estado.setText("Ligação à API não configurada.");
            return;
        }

        definirBotoesOcupados(true);
        estado.setText(apenasAtrasos ? "A consultar devoluções em atraso..." : "A carregar reservas...");

        Task<List<ReservaDTO>> tarefa = new Task<>() {
            @Override
            protected List<ReservaDTO> call() throws Exception {
                return apenasAtrasos ? api.listarAtrasos() : api.listarTodas();
            }
        };

        tarefa.setOnSucceeded(evento -> {
            List<ReservaDTO> reservas = tarefa.getValue();
            aMostrarAtrasos = apenasAtrasos;
            tabela.setItems(FXCollections.observableArrayList(reservas));
            filtroAtual.setText(apenasAtrasos ? "A mostrar: devoluções em atraso" : "A mostrar: todas as reservas");
            tabela.setPlaceholder(new Label(apenasAtrasos
                    ? "Não existem devoluções em atraso."
                    : "Não existem reservas para apresentar."));
            estado.setText(reservas.size() + (apenasAtrasos
                    ? " devolução(ões) em atraso" : " reserva(s) encontrada(s)"));
            definirBotoesOcupados(false);
        });

        tarefa.setOnFailed(evento -> {
            estado.setText("Erro ao carregar reservas: " + tarefa.getException());
            definirBotoesOcupados(false);
        });

        Thread thread = new Thread(tarefa, "listar-reservas");
        thread.setDaemon(true);
        thread.start();
    }

    private void definirBotoesOcupados(boolean ocupado) {
        botaoTodas.setDisable(ocupado);
        botaoAtrasos.setDisable(ocupado);
        botaoAtualizar.setDisable(ocupado);
    }

    private String formatarData(String data) {
        return data == null ? "-" : data.replace('T', ' ');
    }
}
