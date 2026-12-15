package pt.upt.lp2627e4c3.view;

import java.util.List;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import pt.upt.lp2627e4c3.api.ReservaApi;
import pt.upt.lp2627e4c3.controller.ReservaController;
import pt.upt.lp2627e4c3.dto.ReservaDTO;

public class ReservaView extends BorderPane {

    private final TableView<ReservaDTO> tabela = new TableView<>();
    private final Button atualizar = new Button("Atualizar reservas");
    private final Label estado = new Label("A preparar a lista...");

    public ReservaView(ReservaApi api) {
        Label titulo = new Label("Gestão de Reservas");
        titulo.setStyle("-fx-font-size: 17px; -fx-font-weight: bold;");

        HBox acoes = new HBox(12, atualizar, estado);
        VBox cabecalho = new VBox(10, titulo, acoes);
        cabecalho.setPadding(new Insets(16));
        setTop(cabecalho);

        prepararTabela();
        setCenter(tabela);
        BorderPane.setMargin(tabela, new Insets(0, 16, 16, 16));

        ReservaController controller = new ReservaController(this, api);
        controller.carregarReservas();
    }

    private void prepararTabela() {
        TableColumn<ReservaDTO, Long> id = new TableColumn<>("ID");
        id.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().id()));
        id.setPrefWidth(65);

        TableColumn<ReservaDTO, Long> utilizador = new TableColumn<>("Utilizador");
        utilizador.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().idUtilizador()));
        utilizador.setPrefWidth(100);

        TableColumn<ReservaDTO, Long> espaco = new TableColumn<>("Espaço");
        espaco.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().idEspaco()));
        espaco.setPrefWidth(90);

        TableColumn<ReservaDTO, String> equipamentos = new TableColumn<>("Equipamentos");
        equipamentos.setCellValueFactory(d -> new ReadOnlyStringWrapper(
                d.getValue().idsEquipamentos() == null
                        ? "-" : d.getValue().idsEquipamentos().toString()));
        equipamentos.setPrefWidth(145);

        TableColumn<ReservaDTO, String> inicio = new TableColumn<>("Data de início");
        inicio.setCellValueFactory(d -> new ReadOnlyStringWrapper(
                formatarData(d.getValue().dataInicio())));
        inicio.setPrefWidth(175);

        TableColumn<ReservaDTO, String> fim = new TableColumn<>("Data de fim");
        fim.setCellValueFactory(d -> new ReadOnlyStringWrapper(
                formatarData(d.getValue().dataFim())));
        fim.setPrefWidth(175);

        TableColumn<ReservaDTO, String> situacao = new TableColumn<>("Estado");
        situacao.setCellValueFactory(d -> new ReadOnlyStringWrapper(
                d.getValue().estado() == null ? "-" : d.getValue().estado()));
        situacao.setPrefWidth(165);

        tabela.getColumns().addAll(id, utilizador, espaco, equipamentos, inicio, fim, situacao);
        tabela.setPlaceholder(new Label("Não existem reservas para apresentar."));
    }

    private String formatarData(String data) {
        return data == null ? "-" : data.replace('T', ' ');
    }

    public Button getBotaoAtualizar() {
        return atualizar;
    }

    public void mostrarReservas(List<ReservaDTO> reservas) {
        tabela.getItems().setAll(reservas);
        estado.setText(reservas.size() + " reserva(s) encontrada(s)");
    }

    public void mostrarErro(String mensagem) {
        estado.setText(mensagem);
    }
}
