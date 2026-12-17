package pt.upt.lp2627e4c3.controller;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.event.ActionEvent;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import pt.upt.lp2627e4c3.api.EspacoApi;
import pt.upt.lp2627e4c3.dto.EspacoDTO;
import pt.upt.lp2627e4c3.dto.EspacoPedidoDTO;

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
    @FXML private Button botaoCriar;
    @FXML private Button botaoEditar;
    @FXML private Button botaoInativar;
    @FXML private TextField campoId;
    @FXML private Label estado;

    private EspacoApi api;

    private final BooleanProperty ocupado =
            new SimpleBooleanProperty(false);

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

        botaoAtualizar.disableProperty().bind(ocupado);
        botaoPesquisar.disableProperty().bind(ocupado);
        botaoCriar.disableProperty().bind(ocupado);

        botaoEditar.disableProperty().bind(
                ocupado.or(
                    tabela.getSelectionModel()
                          .selectedItemProperty().isNull()));

        botaoInativar.disableProperty().bind(
                ocupado.or(
                    tabela.getSelectionModel()
                          .selectedItemProperty().isNull()));

        tabela.disableProperty().bind(ocupado);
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

    private void carregarEspacos(Long id) {

        carregarEspacos(id, null);
    }

    // Consultar a API sem bloquear a interface
    private void carregarEspacos(Long id, String mensagem) {

        if (api == null) {

            estado.setText("API não configurada.");
            return;
        }

        ocupado.set(true);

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
                    (mensagem == null ? "" : mensagem + " — ")
                    + espacos.size()
                    + " espaço(s) encontrado(s)");

            ocupado.set(false);
        });

        tarefa.setOnFailed(evento -> {

            estado.setText(
                    (mensagem == null ? "" : mensagem + " — ")
                    + "Erro ao consultar: "
                    + tarefa.getException().getMessage());

            ocupado.set(false);
        });

        Thread thread = new Thread(tarefa);
        thread.setDaemon(true);
        thread.start();
    }

    // Criar espaço
    @FXML
    private void onCriar() {

        abrirFormulario(null).ifPresent(pedido ->
                executarAlteracao(
                    () -> api.criar(pedido),
                    "Espaço criado com sucesso."));
    }

    // Editar espaço selecionado
    @FXML
    private void onEditar() {

        EspacoDTO selecionado =
                tabela.getSelectionModel().getSelectedItem();

        if (selecionado == null) {

            estado.setText("Selecione um espaço na tabela.");
            return;
        }

        if ("INATIVO".equals(selecionado.estado())) {

            estado.setText("Não é possível editar um espaço inativo.");
            return;
        }

        abrirFormulario(selecionado).ifPresent(pedido ->
                executarAlteracao(
                    () -> api.atualizar(selecionado.id(), pedido),
                    "Espaço atualizado com sucesso."));
    }

    // Inativar espaço selecionado
    @FXML
    private void onInativar() {

        EspacoDTO selecionado =
                tabela.getSelectionModel().getSelectedItem();

        if (selecionado == null) {

            estado.setText("Selecione um espaço na tabela.");
            return;
        }

        if ("INATIVO".equals(selecionado.estado())) {

            estado.setText("O espaço já está inativo.");
            return;
        }

        // Pedir confirmação ao utilizador
        Alert confirmacao = new Alert(
                Alert.AlertType.CONFIRMATION);

        confirmacao.initOwner(tabela.getScene().getWindow());

        confirmacao.setTitle("Inativar espaço");

        confirmacao.setHeaderText(
                "Inativar " + selecionado.nome() + "?");

        confirmacao.setContentText(
                "O espaço deixará de estar disponível para reservas.");

        ButtonType inativar = new ButtonType(
                "Inativar",
                ButtonBar.ButtonData.OK_DONE);

        confirmacao.getButtonTypes().setAll(
                inativar, ButtonType.CANCEL);

        Optional<ButtonType> resposta =
                confirmacao.showAndWait();

        // Enviar o DELETE apenas após confirmação
        if (resposta.isPresent()
                && resposta.get() == inativar) {

            executarAlteracao(
                () -> api.inativar(selecionado.id()),
                "Espaço inativado com sucesso.");
        }
    }

    // Abrir formulário de criação ou edição
    private Optional<EspacoPedidoDTO> abrirFormulario(
            EspacoDTO selecionado) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/espaco-form.fxml"));

            Parent vista = loader.load();

            EspacoFormController controlador =
                    loader.getController();

            if (selecionado != null) {
                controlador.preencher(selecionado);
            }

            Dialog<EspacoPedidoDTO> dialogo = new Dialog<>();

            dialogo.initOwner(tabela.getScene().getWindow());

            dialogo.setTitle(
                    selecionado == null
                    ? "Criar espaço"
                    : "Editar espaço");

            dialogo.getDialogPane().setContent(vista);

            ButtonType guardar = new ButtonType(
                    "Guardar",
                    ButtonBar.ButtonData.OK_DONE);

            dialogo.getDialogPane().getButtonTypes().addAll(
                    guardar, ButtonType.CANCEL);

            dialogo.getDialogPane().lookupButton(guardar)
                    .addEventFilter(ActionEvent.ACTION, evento -> {

                        if (!controlador.validar()) {
                            evento.consume();
                        }
                    });

            dialogo.setResultConverter(botao ->
                    botao == guardar
                    ? controlador.obterPedido()
                    : null);

            return dialogo.showAndWait();

        } catch (IOException e) {

            estado.setText(
                    "Erro ao abrir o formulário: " + e.getMessage());

            return Optional.empty();
        }
    }

    @FunctionalInterface
    private interface Alteracao {

        void executar() throws Exception;
    }

    // Executar alterações sem bloquear a interface
    private void executarAlteracao(
            Alteracao alteracao, String mensagemSucesso) {

        if (api == null) {

            estado.setText("API não configurada.");
            return;
        }

        ocupado.set(true);

        estado.setText("A guardar alterações...");

        Task<Void> tarefa = new Task<>() {

            @Override
            protected Void call() throws Exception {

                alteracao.executar();
                return null;
            }
        };

        tarefa.setOnSucceeded(evento -> {

            campoId.clear();
            carregarEspacos(null, mensagemSucesso);
        });

        tarefa.setOnFailed(evento -> {

            estado.setText(
                    "Erro: " + tarefa.getException().getMessage());

            ocupado.set(false);
        });

        Thread thread = new Thread(tarefa);
        thread.setDaemon(true);
        thread.start();
    }
}