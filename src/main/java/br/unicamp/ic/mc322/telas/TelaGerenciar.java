package br.unicamp.ic.mc322.telas;

import br.unicamp.ic.mc322.model.Medico;
import br.unicamp.ic.mc322.model.Paciente;
import br.unicamp.ic.mc322.model.enums.OrdemMedicos;
import br.unicamp.ic.mc322.service.MedicamentoRecomendado;
import br.unicamp.ic.mc322.service.MedicoResumo;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

public class TelaGerenciar {

    private final VBox listaMedicos = new VBox(8);
    private final VBox listaPacientes = new VBox(8);
    private final VBox listaRelatorio = new VBox(8);
    private final ComboBox<OrdemMedicos> ordem = new ComboBox<>();
    private final Label erro = new Label();

    public Parent criar() {
        Label titulo = new Label("Gerenciar");
        titulo.setFont(Font.font("System", FontWeight.BOLD, 24));
        titulo.setStyle("-fx-text-fill: white;");
        VBox cabecalho = new VBox(titulo);
        cabecalho.setPadding(new Insets(18, 24, 18, 24));
        cabecalho.setStyle("-fx-background-color: #1f6feb;");

        TabPane abas = new TabPane(
            aba("Médicos", abaMedicos()),
            aba("Pacientes", abaPacientes()),
            aba("Relatório medicamentos", abaRelatorio()));
        abas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        erro.setStyle("-fx-text-fill: #b00020;");
        erro.setWrapText(true);

        Button voltar = new Button("Voltar");
        voltar.setOnAction(e -> Navegacao.irPara(new TelaInicial().criar()));
        HBox rodape = new HBox(10, erro, voltar);
        rodape.setAlignment(Pos.CENTER_RIGHT);
        rodape.setPadding(new Insets(10, 24, 16, 24));

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #eef2f7;");
        root.setTop(cabecalho);
        root.setCenter(abas);
        root.setBottom(rodape);

        atualizarTudo();
        return root;
    }

    private Tab aba(String titulo, Parent conteudo) {
        return new Tab(titulo, conteudo);
    }

    private Parent abaMedicos() {
        ordem.getItems().setAll(OrdemMedicos.values());
        ordem.setValue(OrdemMedicos.NOME);
        ordem.setOnAction(e -> atualizarMedicos());

        HBox filtro = new HBox(8, new Label("Ordenar por"), ordem);
        filtro.setAlignment(Pos.CENTER_LEFT);
        return rolavel(new VBox(10, filtro, listaMedicos));
    }

    private Parent abaPacientes() {
        return rolavel(new VBox(10, listaPacientes));
    }

    private Parent abaRelatorio() {
        Label titulo = new Label("Remédios mais recomendados");
        titulo.setFont(Font.font("System", FontWeight.BOLD, 16));
        return rolavel(new VBox(10, titulo, listaRelatorio));
    }

    private static ScrollPane rolavel(VBox conteudo) {
        conteudo.setPadding(new Insets(16));
        ScrollPane rolagem = new ScrollPane(conteudo);
        rolagem.setFitToWidth(true);
        rolagem.setStyle("-fx-background: #eef2f7; -fx-background-color: transparent;");
        return rolagem;
    }

    private void atualizarTudo() {
        atualizarMedicos();
        atualizarPacientes();
        atualizarRelatorio();
    }

    private void atualizarMedicos() {
        listaMedicos.getChildren().clear();
        try {
            List<MedicoResumo> medicos = Navegacao.gerenciamento().listarMedicos(ordem.getValue());
            if (medicos.isEmpty()) {
                listaMedicos.getChildren().add(new Label("Nenhum médico cadastrado."));
            }
            for (MedicoResumo resumo : medicos) {
                Medico medico = resumo.medico();
                String texto = texto(medico.getNome()) + " | CRM " + texto(medico.getCrm()) + " | " + resumo.atendimentosRealizados() + " atendimento(s) realizado(s)";
                listaMedicos.getChildren().add(linha(texto, "Excluir", () -> excluirMedico(medico)));
            }
        } catch (RuntimeException ex) {
            erro.setText(ex.getMessage());
        }
    }

    private void atualizarPacientes() {
        listaPacientes.getChildren().clear();
        try {
            List<Paciente> pacientes = Navegacao.gerenciamento().listarPacientes();
            if (pacientes.isEmpty()) {
                listaPacientes.getChildren().add(new Label("Nenhum paciente cadastrado."));
            }
            for (Paciente paciente : pacientes) {
                String texto = texto(paciente.getNome()) + " | " + texto(paciente.getEmail());
                listaPacientes.getChildren().add(linha(texto, "Excluir", () -> excluirPaciente(paciente)));
            }
            
        } catch (RuntimeException ex) {
            erro.setText(ex.getMessage());
        }
    }

    private void atualizarRelatorio() {
        listaRelatorio.getChildren().clear();
        try {
            List<MedicamentoRecomendado> relatorio = Navegacao.gerenciamento().relatorioMedicamentos();
            if (relatorio.isEmpty()) {
                listaRelatorio.getChildren().add(new Label("Nenhuma receita emitida ainda."));
            }
            int posicao = 1;
            for (MedicamentoRecomendado item : relatorio) {
                String texto = posicao + ". " + item.nome() + " | " + item.quantidadeReceitas() + " receita(s) | " + (item.disponivelSus() ? "Disponível no SUS" : "Não disponível no SUS");
                listaRelatorio.getChildren().add(linha(texto, null, null));
                posicao++;
            }
        } catch (RuntimeException ex) {
            erro.setText(ex.getMessage());
        }
    }

    private void excluirMedico(Medico medico) {
        if (!confirmar("Excluir o médico " + texto(medico.getNome()) + "? Os agendamentos e receitas dele também serão apagados.")) {
            return;
        }
        
        executarExclusao(() -> Navegacao.gerenciamento().excluirMedico(medico.getId()));
    }

    private void excluirPaciente(Paciente paciente) {
        if (!confirmar("Excluir o paciente " + texto(paciente.getNome()) + "? Os agendamentos e receitas dele também serão apagados.")) {
            return;
        }
        
        executarExclusao(() -> Navegacao.gerenciamento().excluirPaciente(paciente.getId()));
    }

    private void executarExclusao(Runnable exclusao) {
        try {
            exclusao.run();
            erro.setText("");
        } catch (RuntimeException ex) {
            erro.setText(ex.getMessage());
        }
        atualizarTudo();
    }

    private static boolean confirmar(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensagem, ButtonType.OK, ButtonType.CANCEL);
        alerta.setTitle("Confirmar exclusão");
        alerta.setHeaderText(null);
        return alerta.showAndWait().filter(botao -> botao == ButtonType.OK).isPresent();
    }

    private static HBox linha(String texto, String textoBotao, Runnable acao) {
        Label descricao = new Label(texto);
        descricao.setWrapText(true);
        HBox.setHgrow(descricao, Priority.ALWAYS);
        descricao.setMaxWidth(Double.MAX_VALUE);

        HBox linha = new HBox(10, descricao);
        if (textoBotao != null) {
            Button botao = new Button(textoBotao);
            botao.setOnAction(e -> acao.run());
            linha.getChildren().add(botao);
        }
        
        linha.setAlignment(Pos.CENTER_LEFT);
        linha.setPadding(new Insets(8));
        linha.setStyle("-fx-background-color: white; -fx-background-radius: 6;");
        return linha;
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }
}