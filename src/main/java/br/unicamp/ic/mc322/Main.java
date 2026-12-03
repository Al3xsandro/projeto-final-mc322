package br.unicamp.ic.mc322;

import br.unicamp.ic.mc322.service.DadosIniciais;
import br.unicamp.ic.mc322.telas.Navegacao;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            new DadosIniciais().criarSeNecessario();
        } catch (RuntimeException e) {
            // O sistema abre mesmo sem os dados de exemplo; o erro aparece ao usar a tela.
            System.err.println("Não foi possível criar os dados de exemplo: " + e.getMessage());
        }
        Navegacao.iniciar(primaryStage);
    }
}
