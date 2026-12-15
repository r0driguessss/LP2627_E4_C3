package pt.upt.lp2627e4c3.controller;

import java.util.List;

import javafx.application.Platform;
import pt.upt.lp2627e4c3.api.ReservaApi;
import pt.upt.lp2627e4c3.dto.ReservaDTO;
import pt.upt.lp2627e4c3.view.ReservaView;

public class ReservaController {

    private final ReservaView vista;
    private final ReservaApi api;

    public ReservaController(ReservaView vista, ReservaApi api) {
        this.vista = vista;
        this.api = api;
        vista.getBotaoAtualizar().setOnAction(evento -> carregarReservas());
    }

    public void carregarReservas() {
        vista.getBotaoAtualizar().setDisable(true);
        vista.mostrarErro("A carregar reservas...");

        Thread tarefa = new Thread(() -> {
            try {
                List<ReservaDTO> reservas = api.listarTodas();
                Platform.runLater(() -> vista.mostrarReservas(reservas));
            } catch (InterruptedException erro) {
                Thread.currentThread().interrupt();
                Platform.runLater(() -> vista.mostrarErro("O carregamento foi interrompido."));
            } catch (Exception erro) {
                Platform.runLater(() -> vista.mostrarErro("Erro ao carregar reservas: " + erro));
            } finally {
                Platform.runLater(() -> vista.getBotaoAtualizar().setDisable(false));
            }
        }, "listar-reservas");
        tarefa.setDaemon(true);
        tarefa.start();
    }
}
