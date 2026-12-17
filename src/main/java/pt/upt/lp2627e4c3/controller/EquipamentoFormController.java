package pt.upt.lp2627e4c3.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import pt.upt.lp2627e4c3.dto.EquipamentoDTO;
import pt.upt.lp2627e4c3.dto.EquipamentoPedidoDTO;

public class EquipamentoFormController {

    @FXML private TextField campoCodigo;
    @FXML private TextField campoNome;
    @FXML private TextField campoCategoria;
    @FXML private TextField campoDescricao;
    @FXML private Label erro;

    // Preencher o formulário com os dados do equipamento
    public void preencher(EquipamentoDTO equipamento) {

        campoCodigo.setText(equipamento.codigoInventario());
        campoCodigo.setEditable(false);

        campoNome.setText(equipamento.nome());
        campoCategoria.setText(equipamento.categoria());

        campoDescricao.setText(
                equipamento.descricao() == null
                ? ""
                : equipamento.descricao());
    }

    // Validar campos obrigatórios
    public boolean validar() {

        if (campoCodigo.getText().isBlank()
                || campoNome.getText().isBlank()
                || campoCategoria.getText().isBlank()) {

            erro.setText(
                "O código, o nome e a categoria são obrigatórios.");

            return false;
        }

        erro.setText("");
        return true;
    }

    // Obter os dados introduzidos
    public EquipamentoPedidoDTO obterPedido() {

        return new EquipamentoPedidoDTO(
                campoCodigo.getText().trim(),
                campoNome.getText().trim(),
                campoCategoria.getText().trim(),
                campoDescricao.getText().trim());
    }
}