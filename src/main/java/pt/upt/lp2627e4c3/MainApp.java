package pt.upt.lp2627e4c3;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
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

public class MainApp extends Application {

    private final ApiClient api = new ApiClient("http://localhost:8080");

    @Override
    public void start(Stage palco) {
        Label titulo = new Label("Gestão de espaços e equipamentos — Grupo 4");
        titulo.setStyle("-fx-font-size: 19px; -fx-font-weight: bold;");

        Label estado = new Label("API ainda não verificada");
        Button testarApi = new Button("Testar ligação à API");
        testarApi.setOnAction(evento -> {
            testarApi.setDisable(true);
            estado.setText("A ligar à API...");
            // Comunicação HTTP fora da thread JavaFX para não bloquear a janela.
            Thread tarefa = new Thread(() -> {
                try {
                    api.get("/api/reservas");
                    Platform.runLater(() -> estado.setText("API ligada com sucesso (HTTP 200)"));
                } catch (Exception erro) {
                    Platform.runLater(() -> estado.setText("Erro na ligação: " + erro.getMessage()));
                } finally {
                    Platform.runLater(() -> testarApi.setDisable(false));
                }
            }, "teste-api");
            tarefa.setDaemon(true);
            tarefa.start();
        });

        HBox topo = new HBox(18, titulo, testarApi, estado);
        topo.setPadding(new Insets(14));

        TabPane separadores = new TabPane(
                separador("Reservas — João", "Aqui ficará a lista, criação, edição, cancelamento e atrasos de reservas."),
                separador("Espaços — Pedro", "Aqui ficarão as operações de espaços e as US11/US18."),
                separador("Equipamentos — Gonçalo", "Aqui ficarão equipamentos, levantamentos e devoluções."),
                separador("Utilizadores/Avarias — Daria", "Aqui ficarão as operações de utilizadores e avarias.")
        );
        separadores.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        BorderPane raiz = new BorderPane(separadores);
        raiz.setTop(topo);
        palco.setTitle("LP2627_E4_C3 — Cliente JavaFX");
        palco.setScene(new Scene(raiz, 1000, 620));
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
