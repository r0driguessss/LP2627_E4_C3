package pt.upt.lp2627e4c3;

import javafx.application.Application;
import pt.upt.lp2627e4c3.api.EquipamentoApi;
import pt.upt.lp2627e4c3.controller.EquipamentoController;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pt.upt.lp2627e4c3.api.ApiClient;
import pt.upt.lp2627e4c3.api.ReservaApi;
import pt.upt.lp2627e4c3.controller.ReservaController;

public class MainApp extends Application {

    private final ApiClient api = new ApiClient("http://localhost:8080");

    @Override
    public void start(Stage palco) throws Exception {
        Label titulo = new Label("Gestão de espaços e equipamentos — Grupo 4");
        titulo.setStyle("-fx-font-size: 19px; -fx-font-weight: bold;");

        Label estado = new Label("API ainda não verificada");
        Button testarApi = new Button("Testar ligação à API");
        testarApi.setOnAction(evento -> {
            testarApi.setDisable(true);
            estado.setText("A ligar à API...");
            Thread tarefa = new Thread(() -> {
                try {
                    api.get("/api/reservas");
                    Platform.runLater(() -> estado.setText("API ligada com sucesso (HTTP 200)"));
                } catch (Exception erro) {
                    Platform.runLater(() -> estado.setText("Erro na ligação: " + erro));
                } finally {
                    Platform.runLater(() -> testarApi.setDisable(false));
                }
            }, "teste-api");
            tarefa.setDaemon(true);
            tarefa.start();
        });

        HBox topo = new HBox(18, titulo, testarApi, estado);
        topo.setPadding(new Insets(14));

        // Carregar a interface de Reservas definida em FXML.
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/reservas.fxml"));
        Parent vistaReservas = loader.load();
        ReservaController controlador = loader.getController();
        controlador.definirApi(new ReservaApi(api));
        
        FXMLLoader loaderEquipamentos = new FXMLLoader(
                MainApp.class.getResource("/equipamentos.fxml"));

        Parent vistaEquipamentos = loaderEquipamentos.load();

        EquipamentoController controladorEquipamentos =
                loaderEquipamentos.getController();

        controladorEquipamentos.definirApi(new EquipamentoApi(api));

        TabPane separadores = new TabPane(
                new Tab("Reservas — João", vistaReservas),
                new Tab("Equipamentos — Gonçalo", vistaEquipamentos),
                separador("Espaços — Pedro", "Aqui ficarão as operações de espaços e as US11/US18."),
                separador("Utilizadores/Avarias — Daria", "Aqui ficarão as operações de utilizadores e avarias.")
        );
        separadores.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        BorderPane raiz = new BorderPane(separadores);
        raiz.setTop(topo);
        palco.setTitle("LP2627_E4_C3 — Cliente JavaFX");
        palco.setScene(new Scene(raiz, 1100, 620));
        palco.show();
    }

    private Tab separador(String nome, String descricao) {
        Label aviso = new Label(descricao);
        VBox conteudo = new VBox(12, aviso);
        conteudo.setPadding(new Insets(28));
        return new Tab(nome, conteudo);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
