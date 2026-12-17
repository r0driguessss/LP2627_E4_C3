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
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.util.StringConverter;

import pt.upt.lp2627e4c3.Sessao;
import pt.upt.lp2627e4c3.api.ApiException;
import pt.upt.lp2627e4c3.api.AvariaApi;
import pt.upt.lp2627e4c3.api.EquipamentoApi;
import pt.upt.lp2627e4c3.dto.AvariaDTO;
import pt.upt.lp2627e4c3.dto.AvariaPedidoDTO;
import pt.upt.lp2627e4c3.dto.EquipamentoDTO;
import pt.upt.lp2627e4c3.dto.ManutencaoDTO;


public class AvariaController {

    @FXML private TableView<AvariaDTO> tabela;
    @FXML private TableColumn<AvariaDTO, Long> colunaId;
    @FXML private TableColumn<AvariaDTO, String> colunaRecurso;
    @FXML private TableColumn<AvariaDTO, String> colunaDescricao;
    @FXML private TableColumn<AvariaDTO, String> colunaEstado;
    @FXML private TableColumn<AvariaDTO, Long> colunaUtilizador;
    @FXML private TableColumn<AvariaDTO, String> colunaData;
    @FXML private RadioButton opcaoEquipamento;
    @FXML private RadioButton opcaoEspaco;
    @FXML private ComboBox<EquipamentoDTO> campoEquipamento;
    @FXML private TextField campoEspaco;
    @FXML private TextField campoDescricao;
    @FXML private Button botaoRegistar;
    @FXML private Button botaoManutencao;
    @FXML private Button botaoEncerrar;
    @FXML private Label estado;

    private AvariaApi api;
    private EquipamentoApi equipamentoApi;
    private boolean operacaoEmCurso;

    @FXML
    private void initialize() {
        ToggleGroup grupo = new ToggleGroup();
        opcaoEquipamento.setToggleGroup(grupo);
        opcaoEspaco.setToggleGroup(grupo);
        grupo.selectedToggleProperty().addListener((obs, antes, agora) -> alternarRecurso());
        alternarRecurso();

        campoEquipamento.setConverter(new StringConverter<>() {
            @Override
            public String toString(EquipamentoDTO e) {
                return e == null ? "" : "#" + e.id() + " " + e.nome() + " (" + e.codigoInventario() + ")";
            }

            @Override
            public EquipamentoDTO fromString(String texto) {
                return null;
            }
        });

        colunaId.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().id()));
        colunaRecurso.setCellValueFactory(d -> new ReadOnlyStringWrapper(descreverRecurso(d.getValue())));
        colunaDescricao.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().descricao()));
        colunaEstado.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().estado()));
        colunaUtilizador.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().idUtilizador()));
        colunaData.setCellValueFactory(d -> new ReadOnlyStringWrapper(formatarData(d.getValue().dataRegisto())));
        tabela.setPlaceholder(new Label("Não existem avarias registadas."));

        tabela.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, selecionada) -> atualizarBotaoManutencao());
    }


    public void definirApis(AvariaApi api, EquipamentoApi equipamentoApi) {
        this.api = api;
        this.equipamentoApi = equipamentoApi;
        carregar();
        carregarEquipamentos();
    }

    @FXML
    private void onAtualizar() {
        carregar();
        carregarEquipamentos();
    }

    private void alternarRecurso() {
        boolean equipamento = opcaoEquipamento.isSelected();
        campoEquipamento.setDisable(!equipamento);
        campoEspaco.setDisable(equipamento);
    }


    private void atualizarBotaoManutencao() {
        AvariaDTO selecionada = tabela.getSelectionModel().getSelectedItem();
        boolean podeBloquear = selecionada != null
                && "ABERTA".equals(selecionada.estado())
                && Sessao.isAdmin()
                && !operacaoEmCurso;

        botaoManutencao.setDisable(!podeBloquear);
        botaoEncerrar.setDisable(!podeBloquear);
    }


    private void carregar() {
        estado.setText("A carregar avarias...");
        Task<List<AvariaDTO>> tarefa = new Task<>() {
            @Override
            protected List<AvariaDTO> call() throws Exception {
                return api.listar();
            }
        };
        tarefa.setOnSucceeded(e -> {
            List<AvariaDTO> avarias = tarefa.getValue();

            if (!Sessao.isAdmin()) {
                Long idAtual = Sessao.getUtilizador().id();
                avarias = avarias.stream()
                        .filter(a -> idAtual.equals(a.idUtilizador()))
                        .toList();
            }
            tabela.setItems(FXCollections.observableArrayList(avarias));
            estado.setText(avarias.size() + " avarias");
            atualizarBotaoManutencao();
        });
        tarefa.setOnFailed(e -> estado.setText(mensagemErro(tarefa.getException())));
        iniciar(tarefa, "listar-avarias");
    }

    private void carregarEquipamentos() {
        Task<List<EquipamentoDTO>> tarefa = new Task<>() {
            @Override
            protected List<EquipamentoDTO> call() throws Exception {
                return equipamentoApi.listar();
            }
        };
        tarefa.setOnSucceeded(e ->
                campoEquipamento.setItems(FXCollections.observableArrayList(tarefa.getValue())));
        tarefa.setOnFailed(e -> estado.setText(mensagemErro(tarefa.getException())));
        iniciar(tarefa, "listar-equipamentos");
    }


    @FXML
    private void onRegistar() {
        String descricao = campoDescricao.getText().trim();
        if (descricao.isEmpty()) {
            mostrarErro("Indique a descrição da avaria.");
            return;
        }

        Long idEquipamento = null;
        Long idEspaco = null;

        if (opcaoEquipamento.isSelected()) {
            EquipamentoDTO escolhido = campoEquipamento.getValue();
            if (escolhido == null) {
                mostrarErro("Escolha o equipamento avariado.");
                return;
            }
            idEquipamento = escolhido.id();
        } else {
            try {
                idEspaco = Long.parseLong(campoEspaco.getText().trim());
            } catch (NumberFormatException erro) {
                mostrarErro("Indique um ID de espaço válido (número).");
                return;
            }
        }

        AvariaPedidoDTO pedido = new AvariaPedidoDTO(
                descricao, Sessao.getUtilizador().id(), idEspaco, idEquipamento);

        botaoRegistar.setDisable(true);
        estado.setText("A registar avaria...");

        Task<AvariaDTO> tarefa = new Task<>() {
            @Override
            protected AvariaDTO call() throws Exception {
                return api.registar(pedido);
            }
        };
        tarefa.setOnSucceeded(e -> {
            botaoRegistar.setDisable(false);
            campoDescricao.clear();
            AvariaDTO criada = tarefa.getValue();
            Alert sucesso = new Alert(Alert.AlertType.INFORMATION);
            sucesso.setHeaderText("Avaria registada com sucesso");
            sucesso.setContentText("Avaria #" + criada.id() + " registada com o estado " + criada.estado() + ".");
            sucesso.showAndWait();
            carregar();
        });
        tarefa.setOnFailed(e -> {
            botaoRegistar.setDisable(false);
            estado.setText("Não foi possível registar a avaria.");
            mostrarErro(mensagemErro(tarefa.getException()));
        });
        iniciar(tarefa, "registar-avaria");
    }

    @FXML
    private void onManutencao() {
        AvariaDTO selecionada = tabela.getSelectionModel().getSelectedItem();
        if (selecionada == null || !"ABERTA".equals(selecionada.estado())) {
            mostrarErro("Selecione uma avaria ABERTA.");
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Colocar em manutenção");
        confirmacao.setHeaderText("Colocar " + descreverRecurso(selecionada) + " em manutenção?");
        confirmacao.setContentText("O recurso deixa de poder ser reservado e as reservas futuras ficam EM_CONFLITO.");
        confirmacao.initOwner(tabela.getScene().getWindow());
        if (confirmacao.showAndWait().filter(b -> b == ButtonType.OK).isEmpty()) {
            return;
        }

        Long id = selecionada.id();
        operacaoEmCurso = true;
        atualizarBotaoManutencao();
        estado.setText("A colocar o recurso em manutenção...");

        Task<ManutencaoDTO> tarefa = new Task<>() {
            @Override
            protected ManutencaoDTO call() throws Exception {
                return api.colocarEmManutencao(id);
            }
        };
        tarefa.setOnSucceeded(e -> {
            ManutencaoDTO resultado = tarefa.getValue();
            List<Long> conflitos = resultado.reservasEmConflito();
            Alert sucesso = new Alert(Alert.AlertType.INFORMATION);
            sucesso.setHeaderText("Recurso em manutenção");
            sucesso.setContentText(conflitos == null || conflitos.isEmpty()
                    ? "Nenhuma reserva futura foi afetada."
                    : "Reservas sinalizadas EM_CONFLITO: " + conflitos);
            sucesso.showAndWait();
            operacaoEmCurso = false;
            atualizarBotaoManutencao();
            carregar();
            carregarEquipamentos();
        });
        tarefa.setOnFailed(e -> {
            operacaoEmCurso = false;
            atualizarBotaoManutencao();
            estado.setText("Não foi possível colocar em manutenção.");
            mostrarErro(mensagemErro(tarefa.getException()));
        });
        iniciar(tarefa, "manutencao");
    }

    // US18 - Encerrar avaria e reposição ao serviço
    @FXML
    private void onEncerrar() {
        AvariaDTO selecionada = tabela.getSelectionModel().getSelectedItem();

        if (!Sessao.isAdmin()) {
            mostrarErro("Apenas administradores podem encerrar avarias.");
            return;
        }

        if (selecionada == null || !"ABERTA".equals(selecionada.estado())) {
            mostrarErro("Selecione uma avaria ABERTA.");
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Encerrar avaria");
        confirmacao.setHeaderText("Encerrar a avaria #" + selecionada.id() + "?");
        confirmacao.setContentText(
                "O recurso poderá ser reposto ao serviço caso reúna as condições necessárias.");
        confirmacao.initOwner(tabela.getScene().getWindow());

        if (confirmacao.showAndWait().filter(b -> b == ButtonType.OK).isEmpty()) {
            return;
        }

        Long id = selecionada.id();
        operacaoEmCurso = true;
        atualizarBotaoManutencao();
        estado.setText("A encerrar avaria...");

        Task<AvariaDTO> tarefa = new Task<>() {
            @Override
            protected AvariaDTO call() throws Exception {
                return api.encerrarAvaria(id);
            }
        };

        tarefa.setOnSucceeded(e -> {
            AvariaDTO encerrada = tarefa.getValue();

            for (int i = 0; i < tabela.getItems().size(); i++) {
                if (id.equals(tabela.getItems().get(i).id())) {
                    tabela.getItems().set(i, encerrada);
                    break;
                }
            }

            Alert sucesso = new Alert(Alert.AlertType.INFORMATION);
            sucesso.setHeaderText("Avaria encerrada com sucesso");
            sucesso.setContentText("Avaria #" + encerrada.id()
                    + " com o estado " + encerrada.estado() + ".");
            sucesso.showAndWait();

            operacaoEmCurso = false;
            atualizarBotaoManutencao();
            carregar();
            carregarEquipamentos();
        });

        tarefa.setOnFailed(e -> {
            operacaoEmCurso = false;
            atualizarBotaoManutencao();
            estado.setText("Não foi possível encerrar a avaria.");
            mostrarErro(mensagemErro(tarefa.getException()));
        });

        iniciar(tarefa, "encerrar-avaria");
    }

    private String descreverRecurso(AvariaDTO a) {
        if (a.idEquipamento() != null) {
            return "Equipamento #" + a.idEquipamento();
        }
        return "Espaço #" + a.idEspaco();
    }

    private String formatarData(String data) {
        if (data == null) {
            return "-";
        }
        String texto = data.replace('T', ' ');
        return texto.length() > 16 ? texto.substring(0, 16) : texto;
    }

    private void iniciar(Task<?> tarefa, String nome) {
        Thread thread = new Thread(tarefa, nome);
        thread.setDaemon(true);
        thread.start();
    }

    private void mostrarErro(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setHeaderText("Gestão de avarias");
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
                return "Dados inválidos.";
            }
            return "Erro HTTP " + apiErro.getCodigoHttp();
        }
        return "Erro: " + erro.getMessage();
    }
}