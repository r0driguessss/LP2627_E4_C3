package pt.upt.lp2627e4c3.controller;

import java.util.List;
import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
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

import pt.upt.lp2627e4c3.Sessao;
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

    @FXML private Button botaoEditar;
    @FXML private Button botaoCancelarReserva;
    @FXML private Button botaoNaoComparencia;
    @FXML private Button botaoTodas;
    @FXML private Button botaoAtrasos;
    @FXML private Button botaoAtualizar;
    @FXML private Label filtroAtual;
    @FXML private Label estado;

    private ReservaApi api;

    private boolean aMostrarAtrasos = false;
    private boolean ocupado = false;

    @FXML
    private void initialize() {

        colunaId.setCellValueFactory(dados ->
                new ReadOnlyObjectWrapper<>(dados.getValue().id()));

        colunaUtilizador.setCellValueFactory(dados ->
                new ReadOnlyObjectWrapper<>(dados.getValue().idUtilizador()));

        colunaEspaco.setCellValueFactory(dados ->
                new ReadOnlyObjectWrapper<>(dados.getValue().idEspaco()));

        colunaEquipamentos.setCellValueFactory(dados ->
                new ReadOnlyStringWrapper(
                        dados.getValue().idsEquipamentos() == null
                        ? "-"
                        : dados.getValue().idsEquipamentos().toString()));

        colunaInicio.setCellValueFactory(dados ->
                new ReadOnlyStringWrapper(
                        formatarData(dados.getValue().dataInicio())));

        colunaFim.setCellValueFactory(dados ->
                new ReadOnlyStringWrapper(
                        formatarData(dados.getValue().dataFim())));

        colunaEstado.setCellValueFactory(dados ->
                new ReadOnlyStringWrapper(
                        dados.getValue().estado() == null
                        ? "-"
                        : dados.getValue().estado()));

        tabela.setPlaceholder(
                new Label("Não existem reservas para apresentar."));

        atualizarAcoesSelecionada();

        tabela.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, selecionada) ->
                        atualizarAcoesSelecionada());
    }

    public void definirApi(ReservaApi api) {

        this.api = api;
        carregarReservas(false);
    }

    @FXML
    private void onCriarReserva() {

        abrirFormulario(null);
    }

    @FXML
    private void onEditarReserva() {

        ReservaDTO selecionada =
                tabela.getSelectionModel().getSelectedItem();

        if (selecionada == null
                || !"ATIVA".equals(selecionada.estado())) {

            mostrarErro("Seleciona uma reserva ATIVA para editar.");
            return;
        }

        abrirFormulario(selecionada);
    }

    @FXML
    private void onCancelarReserva() {

        if (api == null) {

            mostrarErro("Ligação à API não configurada.");
            return;
        }

        ReservaDTO selecionada =
                tabela.getSelectionModel().getSelectedItem();

        if (selecionada == null
                || !"ATIVA".equals(selecionada.estado())) {

            mostrarErro("Seleciona uma reserva ATIVA para cancelar.");
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacao.setTitle("Cancelar reserva");

        confirmacao.setHeaderText(
                "Cancelar a reserva #" + selecionada.id() + "?");

        confirmacao.setContentText(
                "Esta operação altera o estado da reserva para CANCELADA.");

        confirmacao.initOwner(tabela.getScene().getWindow());

        if (confirmacao.showAndWait()
                .filter(botao -> botao == ButtonType.OK).isEmpty()) {

            return;
        }

        Long id = selecionada.id();

        definirBotoesOcupados(true);

        estado.setText("A cancelar reserva #" + id + "...");

        Task<Void> tarefa = new Task<>() {

            @Override
            protected Void call() throws Exception {

                api.cancelar(id);
                return null;
            }
        };

        tarefa.setOnSucceeded(evento -> {

            carregarReservas(false);

            Alert sucesso = new Alert(Alert.AlertType.INFORMATION);

            sucesso.setHeaderText("Reserva cancelada com sucesso");

            sucesso.setContentText(
                    "Reserva #" + id + " cancelada.");

            sucesso.showAndWait();
        });

        tarefa.setOnFailed(evento -> {

            definirBotoesOcupados(false);

            estado.setText(
                    "Não foi possível cancelar a reserva #" + id + ".");

            mostrarErro(
                    "Erro ao cancelar: "
                    + tarefa.getException().getMessage());
        });

        Thread thread = new Thread(tarefa, "cancelar-reserva");
        thread.setDaemon(true);
        thread.start();
    }

    // US11 - Anular reserva por não comparência
    @FXML
    private void onNaoComparencia() {

        if (api == null) {

            mostrarErro("Ligação à API não configurada.");
            return;
        }

        if (!Sessao.isAdmin()) {

            mostrarErro(
                "Apenas um administrador pode anular por não comparência.");

            return;
        }

        ReservaDTO selecionada =
                tabela.getSelectionModel().getSelectedItem();

        if (selecionada == null
                || !"ATIVA".equals(selecionada.estado())) {

            mostrarErro("Seleciona uma reserva ATIVA.");
            return;
        }

        Alert confirmacao = new Alert(
                Alert.AlertType.CONFIRMATION);

        confirmacao.initOwner(tabela.getScene().getWindow());

        confirmacao.setTitle("Anulação por não comparência");

        confirmacao.setHeaderText(
                "Anular a reserva #" + selecionada.id() + "?");

        confirmacao.setContentText(
                "Confirma que o cliente não compareceu?");

        if (confirmacao.showAndWait()
                .filter(botao -> botao == ButtonType.OK).isEmpty()) {

            return;
        }

        Long id = selecionada.id();

        definirBotoesOcupados(true);

        estado.setText(
                "A anular reserva por não comparência...");

        Task<ReservaDTO> tarefa = new Task<>() {

            @Override
            protected ReservaDTO call() throws Exception {

                return api.anularPorNaoComparencia(id);
            }
        };

        tarefa.setOnSucceeded(evento -> {

            ReservaDTO reserva = tarefa.getValue();

            carregarReservas(false);

            Alert sucesso = new Alert(
                    Alert.AlertType.INFORMATION);

            sucesso.setTitle("US11");

            sucesso.setHeaderText(
                    "Reserva anulada com sucesso");

            sucesso.setContentText(
                    "Reserva #" + reserva.id()
                    + "\nEstado: " + reserva.estado()
                    + "\nMotivo: " + reserva.motivoCancelamento());

            sucesso.showAndWait();
        });

        tarefa.setOnFailed(evento -> {

            definirBotoesOcupados(false);

            estado.setText(
                    "Não foi possível anular a reserva.");

            mostrarErro(
                    "Erro ao anular por não comparência: "
                    + tarefa.getException().getMessage());
        });

        Thread thread = new Thread(tarefa, "nao-comparencia");
        thread.setDaemon(true);
        thread.start();
    }

    private void atualizarAcoesSelecionada() {

        ReservaDTO selecionada =
                tabela.getSelectionModel().getSelectedItem();

        boolean ativa = selecionada != null
                && "ATIVA".equals(selecionada.estado());

        botaoEditar.setDisable(ocupado || !ativa);

        botaoCancelarReserva.setDisable(ocupado || !ativa);

        botaoNaoComparencia.setDisable(
                ocupado || !ativa || !Sessao.isAdmin());
    }

    private void abrirFormulario(ReservaDTO reserva) {

        if (api == null) {

            estado.setText("Ligação à API não configurada.");
            return;
        }

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/reserva-form.fxml"));

            Parent formulario = loader.load();

            Stage janela = new Stage();

            janela.setTitle(
                    reserva == null
                    ? "Criar reserva"
                    : "Editar reserva #" + reserva.id());

            janela.initOwner(tabela.getScene().getWindow());

            janela.initModality(Modality.WINDOW_MODAL);

            janela.setScene(new Scene(formulario));

            ReservaFormController controlador =
                    loader.getController();

            if (reserva == null) {

                controlador.configurar(
                        api, () -> carregarReservas(false));

            } else {

                controlador.configurarEdicao(
                        api, reserva, () -> carregarReservas(false));
            }

            janela.show();

        } catch (IOException erro) {

            mostrarErro(
                    "Não foi possível abrir o formulário: "
                    + erro.getMessage());
        }
    }

    private void mostrarErro(String mensagem) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setHeaderText("Gestão de reservas");

        alerta.setContentText(mensagem);

        alerta.showAndWait();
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

        estado.setText(apenasAtrasos
                ? "A consultar devoluções em atraso..."
                : "A carregar reservas...");

        Task<List<ReservaDTO>> tarefa = new Task<>() {

            @Override
            protected List<ReservaDTO> call() throws Exception {

                return apenasAtrasos
                        ? api.listarAtrasos()
                        : api.listarTodas();
            }
        };

        tarefa.setOnSucceeded(evento -> {

            List<ReservaDTO> reservas = tarefa.getValue();

            aMostrarAtrasos = apenasAtrasos;

            tabela.setItems(
                    FXCollections.observableArrayList(reservas));

            filtroAtual.setText(apenasAtrasos
                    ? "A mostrar: devoluções em atraso"
                    : "A mostrar: todas as reservas");

            tabela.setPlaceholder(new Label(apenasAtrasos
                    ? "Não existem devoluções em atraso."
                    : "Não existem reservas para apresentar."));

            estado.setText(reservas.size() + (apenasAtrasos
                    ? " devolução(ões) em atraso"
                    : " reserva(s) encontrada(s)"));

            definirBotoesOcupados(false);
        });

        tarefa.setOnFailed(evento -> {

            estado.setText(
                    "Erro ao carregar reservas: "
                    + tarefa.getException());

            definirBotoesOcupados(false);
        });

        Thread thread = new Thread(tarefa, "listar-reservas");
        thread.setDaemon(true);
        thread.start();
    }

    private void definirBotoesOcupados(boolean ocupado) {

        this.ocupado = ocupado;

        botaoTodas.setDisable(ocupado);
        botaoAtrasos.setDisable(ocupado);
        botaoAtualizar.setDisable(ocupado);

        atualizarAcoesSelecionada();
    }

    private String formatarData(String data) {

        return data == null ? "-" : data.replace('T', ' ');
    }
}