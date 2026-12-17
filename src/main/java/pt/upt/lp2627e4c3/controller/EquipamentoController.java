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

import pt.upt.lp2627e4c3.api.EquipamentoApi;
import pt.upt.lp2627e4c3.dto.EquipamentoDTO;
import pt.upt.lp2627e4c3.dto.EquipamentoPedidoDTO;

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
    @FXML private Button botaoCriar;
    @FXML private Button botaoEditar;
    @FXML private Button botaoInativar;
    @FXML private TextField campoId;
    @FXML private Label estado;

    private EquipamentoApi api;

    private final BooleanProperty ocupado =
            new SimpleBooleanProperty(false);

    @FXML
    private void initialize() {

        colunaId.setCellValueFactory(dados ->
            new ReadOnlyObjectWrapper<>(dados.getValue().id()));

        colunaCodigo.setCellValueFactory(dados ->
            new ReadOnlyStringWrapper(dados.getValue().codigoInventario()));

        colunaNome.setCellValueFactory(dados ->
            new ReadOnlyStringWrapper(dados.getValue().nome()));

        colunaCategoria.setCellValueFactory(dados ->
            new ReadOnlyStringWrapper(dados.getValue().categoria()));

        colunaDescricao.setCellValueFactory(dados ->
            new ReadOnlyStringWrapper(dados.getValue().descricao()));

        colunaEstado.setCellValueFactory(dados ->
            new ReadOnlyStringWrapper(dados.getValue().estado()));

        tabela.setPlaceholder(
            new Label("Não existem equipamentos para apresentar."));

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

    private void carregarEquipamentos(Long id) {
        carregarEquipamentos(id, null);
    }

    private void carregarEquipamentos(Long id, String mensagem) {

        if (api == null) {
            estado.setText("API não configurada.");
            return;
        }

        ocupado.set(true);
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
                (mensagem == null ? "" : mensagem + " — ")
                + equipamentos.size()
                + " equipamento(s) encontrado(s)");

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

    // Criar um novo equipamento
    @FXML
    private void onCriar() {

        abrirFormulario(null).ifPresent(pedido ->
                executarAlteracao(
                    () -> api.criar(pedido),
                    "Equipamento criado com sucesso."));
    }

    // Editar equipamento selecionado
    @FXML
    private void onEditar() {

        EquipamentoDTO selecionado =
                tabela.getSelectionModel().getSelectedItem();

        if (selecionado == null) {

            estado.setText("Selecione um equipamento na tabela.");
            return;
        }

        abrirFormulario(selecionado).ifPresent(pedido ->
                executarAlteracao(
                    () -> api.atualizar(selecionado.id(), pedido),
                    "Equipamento atualizado com sucesso."));
    }

    // Inativar equipamento selecionado
    @FXML
    private void onInativar() {

        EquipamentoDTO selecionado =
                tabela.getSelectionModel().getSelectedItem();

        if (selecionado == null) {

            estado.setText("Selecione um equipamento na tabela.");
            return;
        }

        // Verificar se o equipamento já está inativo
        if ("INATIVO".equals(selecionado.estado())) {

            estado.setText("O equipamento já está inativo.");
            return;
        }

        // Impedir a inativação de equipamentos em utilização
        if ("EM_USO".equals(selecionado.estado())
                || "LEVANTADO".equals(selecionado.estado())) {

            estado.setText(
                "O equipamento está em utilização.");

            return;
        }

        // Caixa de confirmação
        Alert confirmacao = new Alert(
                Alert.AlertType.CONFIRMATION);

        confirmacao.initOwner(tabela.getScene().getWindow());

        confirmacao.setTitle("Inativar equipamento");

        confirmacao.setHeaderText(
                "Inativar " + selecionado.nome() + "?");

        confirmacao.setContentText(
                "O equipamento deixará de aparecer na listagem ativa.");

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
                "Equipamento inativado com sucesso.");
        }
    }

    // Abrir formulário de criação ou edição
    private Optional<EquipamentoPedidoDTO> abrirFormulario(
            EquipamentoDTO selecionado) {

        try {

            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/equipamento-form.fxml"));

            Parent vista = loader.load();

            EquipamentoFormController controlador =
                    loader.getController();

            if (selecionado != null) {
                controlador.preencher(selecionado);
            }

            Dialog<EquipamentoPedidoDTO> dialogo = new Dialog<>();

            dialogo.initOwner(tabela.getScene().getWindow());

            dialogo.setTitle(
                selecionado == null
                ? "Criar equipamento"
                : "Editar equipamento");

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
            carregarEquipamentos(null, mensagemSucesso);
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