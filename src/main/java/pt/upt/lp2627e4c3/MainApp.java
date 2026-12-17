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

import java.io.IOException;
import javafx.scene.control.Alert;
import pt.upt.lp2627e4c3.api.UtilizadorApi;
import pt.upt.lp2627e4c3.controller.LoginController;
import pt.upt.lp2627e4c3.dto.UtilizadorDTO;
import pt.upt.lp2627e4c3.api.AvariaApi;
import pt.upt.lp2627e4c3.controller.AvariaController;
import pt.upt.lp2627e4c3.controller.UtilizadorController;

public class MainApp extends Application {

    private final ApiClient api = new ApiClient("http://localhost:8080");

    private Stage palco;

    @Override
    public void start(Stage palco) throws Exception {
        this.palco = palco;
        palco.setTitle("LP2627_E4_C3 — Cliente JavaFX");
        mostrarLogin();
        palco.show();
    }

    private void mostrarLogin() throws IOException {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/login.fxml"));
        Parent vistaLogin = loader.load();
        LoginController controlador = loader.getController();
        controlador.configurar(new UtilizadorApi(api), this::entrar);
        palco.setScene(new Scene(vistaLogin, 1100, 620));
    }

    private void entrar(UtilizadorDTO utilizador) {
        Sessao.iniciar(utilizador);
        try {
            mostrarPrincipal();
        } catch (IOException erro) {
            new Alert(Alert.AlertType.ERROR, "Erro ao abrir a aplicação: " + erro.getMessage()).showAndWait();
        }
    }

    private void sair() {
        Sessao.terminar();
        try {
            mostrarLogin();
        } catch (IOException erro) {
            new Alert(Alert.AlertType.ERROR, "Erro ao voltar ao login: " + erro.getMessage()).showAndWait();
        }
    }

    private void mostrarPrincipal() throws IOException {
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

        UtilizadorDTO atual = Sessao.getUtilizador();
        Label sessao = new Label("Sessão: " + atual.nome() + " (" + atual.tipo() + ")");
        Button botaoSair = new Button("Sair");
        botaoSair.setOnAction(evento -> sair());

        HBox topo = new HBox(18, titulo, testarApi, estado, sessao, botaoSair);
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

        FXMLLoader loaderUtilizadores = new FXMLLoader(MainApp.class.getResource("/utilizadores.fxml"));
        Parent vistaUtilizadores = loaderUtilizadores.load();
        UtilizadorController controladorUtilizadores = loaderUtilizadores.getController();
        controladorUtilizadores.definirApi(new UtilizadorApi(api));

        FXMLLoader loaderAvarias = new FXMLLoader(MainApp.class.getResource("/avarias.fxml"));
        Parent vistaAvarias = loaderAvarias.load();
        AvariaController controladorAvarias = loaderAvarias.getController();
        controladorAvarias.definirApis(new AvariaApi(api), new EquipamentoApi(api));

        TabPane separadores = new TabPane(
                new Tab("Reservas — João", vistaReservas),
                new Tab("Equipamentos — Gonçalo", vistaEquipamentos),
                separador("Espaços — Pedro", "Aqui ficarão as operações de espaços e as US11/US18."),
                new Tab("Avarias — Daria", vistaAvarias)
        );

        if (Sessao.isAdmin()) {
            separadores.getTabs().add(3, new Tab("Utilizadores — Daria", vistaUtilizadores));
        }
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
