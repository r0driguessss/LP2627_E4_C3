package pt.upt.lp2627e4c3.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import pt.upt.lp2627e4c3.api.ReservaApi;
import pt.upt.lp2627e4c3.dto.ReservaDTO;
import pt.upt.lp2627e4c3.dto.ReservaPedidoDTO;

public class ReservaFormController {

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private Label tituloFormulario;
    @FXML private TextField idUtilizador;
    @FXML private TextField idEspaco;
    @FXML private TextField idsEquipamentos;
    @FXML private TextField dataInicio;
    @FXML private TextField dataFim;
    @FXML private Button botaoGuardar;
    @FXML private Button botaoCancelar;

    private ReservaApi api;
    private Runnable aposGuardar;
    private Long idReservaEdicao;

    @FXML
    private void initialize() {
        LocalDateTime inicio = LocalDateTime.now().plusDays(1)
                .withHour(10).withMinute(0).withSecond(0).withNano(0);
        dataInicio.setText(inicio.format(FORMATO));
        dataFim.setText(inicio.plusHours(2).format(FORMATO));
    }

    // Modo de criação (POST): mantém-se compatível com o commit anterior.
    public void configurar(ReservaApi api, Runnable aposCriar) {
        this.api = api;
        this.aposGuardar = aposCriar;
        this.idReservaEdicao = null;
    }

    // Modo de edição (PUT): preencher o mesmo formulário com a reserva selecionada.
    public void configurarEdicao(ReservaApi api, ReservaDTO reserva, Runnable aposEditar) {
        this.api = api;
        this.aposGuardar = aposEditar;
        this.idReservaEdicao = reserva.id();

        tituloFormulario.setText("Editar reserva #" + reserva.id());
        botaoGuardar.setText("Guardar alterações");
        idUtilizador.setText(String.valueOf(reserva.idUtilizador()));
        idEspaco.setText(reserva.idEspaco() == null ? "" : reserva.idEspaco().toString());
        idsEquipamentos.setText(reserva.idsEquipamentos() == null ? "" :
                String.join(", ", reserva.idsEquipamentos().stream()
                        .map(String::valueOf).toList()));
        // Conservar os segundos existentes (caso existam), em vez de arredondar as datas.
        dataInicio.setText(reserva.dataInicio() == null ? "" :
                reserva.dataInicio().replace('T', ' '));
        dataFim.setText(reserva.dataFim() == null ? "" :
                reserva.dataFim().replace('T', ' '));
    }

    @FXML
    private void onGuardar() {
        if (api == null) {
            mostrarErro("A ligação à API não está configurada.");
            return;
        }

        ReservaPedidoDTO pedido;
        try {
            Long utilizador = lerIdObrigatorio(idUtilizador.getText(), "utilizador");
            Long espaco = lerIdOpcional(idEspaco.getText(), "espaço");
            List<Long> equipamentos = lerEquipamentos(idsEquipamentos.getText());
            LocalDateTime inicio = lerData(dataInicio.getText(), "início");
            LocalDateTime fim = lerData(dataFim.getText(), "fim");

            if (!inicio.isBefore(fim)) {
                throw new IllegalArgumentException("A data de início tem de ser anterior à data de fim.");
            }
            if (espaco == null && equipamentos.isEmpty()) {
                throw new IllegalArgumentException("Indica um espaço ou pelo menos um equipamento.");
            }

            // Em edição, a API utiliza 0 para remover um espaço anteriormente associado.
            // Na criação, ausência de espaço é representada por null.
            Long espacoPedido = espaco;

            if (idReservaEdicao != null && espaco == null) {
                espacoPedido = 0L;
            }
            pedido = new ReservaPedidoDTO(
                    utilizador, espacoPedido, equipamentos, inicio.toString(), fim.toString());
        } catch (IllegalArgumentException erro) {
            mostrarErro(erro.getMessage());
            return;
        }

        definirOcupado(true);
        Long idParaEditar = idReservaEdicao;
        Task<ReservaDTO> tarefa = new Task<>() {
            @Override
            protected ReservaDTO call() throws Exception {
                return idParaEditar == null
                        ? api.criar(pedido)       // POST /api/reservas
                        : api.atualizar(idParaEditar, pedido); // PUT /api/reservas/{id}
            }
        };
        tarefa.setOnSucceeded(evento -> {
            ReservaDTO guardada = tarefa.getValue();
            Alert aviso = new Alert(Alert.AlertType.INFORMATION);
            aviso.setHeaderText(idParaEditar == null
                    ? "Reserva criada com sucesso" : "Reserva atualizada com sucesso");
            aviso.setContentText("ID da reserva: " + guardada.id());
            aviso.showAndWait();
            fecharJanela();
            if (aposGuardar != null) {
                aposGuardar.run();
            }
        });
        tarefa.setOnFailed(evento -> {
            definirOcupado(false);
            mostrarErro("Não foi possível guardar a reserva: " + tarefa.getException().getMessage());
        });
        Thread thread = new Thread(tarefa,
                idParaEditar == null ? "criar-reserva" : "editar-reserva");
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    private void onCancelar() {
        fecharJanela();
    }

    private void fecharJanela() {
        ((Stage) botaoCancelar.getScene().getWindow()).close();
    }

    private void definirOcupado(boolean ocupado) {
        botaoGuardar.setDisable(ocupado);
        botaoCancelar.setDisable(ocupado);
    }

    private Long lerIdObrigatorio(String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("O ID do " + campo + " é obrigatório.");
        }
        return lerIdOpcional(texto, campo);
    }

    private Long lerIdOpcional(String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            long id = Long.parseLong(texto.trim());
            if (id <= 0) {
                throw new NumberFormatException();
            }
            return id;
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException("Indica um ID válido para " + campo + ".");
        }
    }

    private List<Long> lerEquipamentos(String texto) {
        if (texto == null || texto.isBlank()) {
            return List.of();
        }
        LinkedHashSet<Long> ids = new LinkedHashSet<>();
        for (String parte : texto.split(",", -1)) {
            ids.add(lerIdObrigatorio(parte, "equipamento"));
        }
        return new ArrayList<>(ids);
    }

    private LocalDateTime lerData(String texto, String campo) {
        try {
            // Aceita AAAA-MM-DD HH:mm e também segundos/frações que venham da API.
            return LocalDateTime.parse(texto.trim().replace(' ', 'T'));
        } catch (DateTimeParseException | NullPointerException erro) {
            throw new IllegalArgumentException(
                    "Data de " + campo + " inválida. Usa AAAA-MM-DD HH:mm.");
        }
    }

    private void mostrarErro(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setHeaderText("Verifica os dados da reserva");
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }
}
