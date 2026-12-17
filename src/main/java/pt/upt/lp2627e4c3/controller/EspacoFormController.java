package pt.upt.lp2627e4c3.controller;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import pt.upt.lp2627e4c3.dto.EspacoDTO;
import pt.upt.lp2627e4c3.dto.EspacoPedidoDTO;

public class EspacoFormController {

    @FXML private TextField campoNome;
    @FXML private TextField campoTipo;
    @FXML private TextField campoDescricao;
    @FXML private TextField campoLotacao;
    @FXML private TextField campoAbertura;
    @FXML private TextField campoFecho;
    @FXML private Label erro;

    // Preencher o formulário com os dados do espaço
    public void preencher(EspacoDTO espaco) {

        campoNome.setText(espaco.nome());
        campoTipo.setText(espaco.tipo());

        campoDescricao.setText(
                espaco.descricao() == null
                ? ""
                : espaco.descricao());

        campoLotacao.setText(
                String.valueOf(espaco.lotacaoMaxima()));

        campoAbertura.setText(espaco.horaAbertura());
        campoFecho.setText(espaco.horaFecho());
    }

    // Validar os dados introduzidos
    public boolean validar() {

        if (campoNome.getText().isBlank()
                || campoTipo.getText().isBlank()) {

            erro.setText("O nome e o tipo são obrigatórios.");
            return false;
        }

        try {

            int lotacao = Integer.parseInt(
                    campoLotacao.getText().trim());

            if (lotacao <= 0) {

                erro.setText("A lotação deve ser superior a zero.");
                return false;
            }

        } catch (NumberFormatException e) {

            erro.setText("Introduza uma lotação válida.");
            return false;
        }

        try {

            LocalTime abertura = LocalTime.parse(
                    campoAbertura.getText().trim());

            LocalTime fecho = LocalTime.parse(
                    campoFecho.getText().trim());

            if (!abertura.isBefore(fecho)) {

                erro.setText(
                    "A hora de abertura deve ser anterior à de fecho.");

                return false;
            }

        } catch (DateTimeParseException e) {

            erro.setText("Introduza as horas no formato HH:mm.");
            return false;
        }

        erro.setText("");
        return true;
    }

    // Obter os dados do formulário
    public EspacoPedidoDTO obterPedido() {

        return new EspacoPedidoDTO(
                campoNome.getText().trim(),
                campoTipo.getText().trim(),
                campoDescricao.getText().trim(),
                Integer.parseInt(campoLotacao.getText().trim()),
                LocalTime.parse(campoAbertura.getText().trim()).toString(),
                LocalTime.parse(campoFecho.getText().trim()).toString()
        );
    }
}