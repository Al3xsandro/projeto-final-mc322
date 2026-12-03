package br.unicamp.ic.mc322.telas;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;

import br.unicamp.ic.mc322.model.Agendamento;
import br.unicamp.ic.mc322.model.HorarioDisponivel;
import br.unicamp.ic.mc322.model.Medico;
import br.unicamp.ic.mc322.model.enums.StatusAgendamento;
import br.unicamp.ic.mc322.model.enums.TipoAgendamento;
import br.unicamp.ic.mc322.model.Medicamento;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.CheckBox;

public class PainelMedico {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final Medico medico;

    public PainelMedico(Medico medico) {
        this.medico = medico;
    }

    public Parent criar() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #eef2f7;");
        root.setTop(cabecalho());

        HBox colunas = new HBox(20, colunaAgenda(), colunaAgendamentos());
        colunas.setPadding(new Insets(20));
        colunas.setAlignment(Pos.TOP_LEFT);

        ScrollPane rolagem = new ScrollPane(colunas);
        rolagem.setFitToWidth(true);
        rolagem.setStyle("-fx-background: #eef2f7; -fx-background-color: transparent;");
        root.setCenter(rolagem);
        root.setBottom(rodape());
        return root;
    }

    private VBox cabecalho() {
        Medico atual = medicoAtual();
        Label nome = new Label("Dr(a). " + texto(atual.getNome()));
        nome.setFont(Font.font("System", FontWeight.BOLD, 24));
        nome.setStyle("-fx-text-fill: white;");
        Label dados = new Label("CRM: " + texto(atual.getCrm()) + "   |   " + texto(atual.getEmail()) + "   |   " + texto(atual.getTelefone()));
        dados.setStyle("-fx-text-fill: white;");
        Label biografia = new Label(texto(atual.getBiografia()));
        biografia.setStyle("-fx-text-fill: white;");
        biografia.setWrapText(true);

        Button editar = new Button("Editar perfil");
        editar.setOnAction(e -> editarPerfil());

        Button excluir = new Button("Excluir conta");
        excluir.setOnAction(e -> excluirConta());

        VBox cabecalho = new VBox(4, nome, dados, biografia, new HBox(8, editar, excluir));
        cabecalho.setPadding(new Insets(18, 24, 18, 24));
        cabecalho.setStyle("-fx-background-color: #1f6feb;");
        return cabecalho;
    }

    private void editarPerfil() {
        Medico atual = medicoAtual();

        TextField nome = new TextField(texto(atual.getNome()));
        TextField email = new TextField(texto(atual.getEmail()));
        TextField telefone = new TextField(texto(atual.getTelefone()));
        TextField crm = new TextField(texto(atual.getCrm()));
        TextArea biografia = new TextArea(texto(atual.getBiografia()));
        biografia.setPrefRowCount(3);
        Label erro = erro();

        GridPane formulario = new GridPane();
        formulario.setHgap(8);
        formulario.setVgap(8);
        formulario.setPadding(new Insets(16));
        formulario.addRow(0, new Label("Nome"), nome);
        formulario.addRow(1, new Label("E-mail"), email);
        formulario.addRow(2, new Label("Telefone"), telefone);
        formulario.addRow(3, new Label("CRM"), crm);
        formulario.addRow(4, new Label("Biografia"), biografia);
        formulario.add(erro, 0, 5, 2, 1);

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Editar perfil");
        dialogo.getDialogPane().setContent(formulario);
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);


        Button ok = (Button) dialogo.getDialogPane().lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, evento -> {
            try {
                atual.setNome(nome.getText().trim());
                atual.setEmail(email.getText().trim());
                atual.setTelefone(telefone.getText().trim());
                atual.setCrm(crm.getText().trim());
                atual.setBiografia(biografia.getText().trim());
                Navegacao.medicoService().atualizarPerfil(atual);
            } catch (RuntimeException ex) {
                erro.setText(ex.getMessage());
                evento.consume();
            }
        });

        if (dialogo.showAndWait().filter(botao -> botao == ButtonType.OK).isPresent()) {
            recarregar();
        }
    }

        private void excluirConta() {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
            "Excluir sua conta? Seus agendamentos e receitas também serão apagados.",
            ButtonType.OK, ButtonType.CANCEL);
        
        alerta.setTitle("Excluir conta");
        alerta.setHeaderText(null);
        
        if (alerta.showAndWait().filter(botao -> botao == ButtonType.OK).isEmpty()) {
            return;
        }
        try {
            Navegacao.medicoService().excluir(medico.getId());
            Navegacao.irPara(new TelaInicial().criar());
        } catch (RuntimeException ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage(), ButtonType.OK).showAndWait();
        }
    }

    private void concluirComReceita(Agendamento agendamento) {
        List<Medicamento> medicamentos = new ArrayList<>();

        TextField nome = new TextField();
        nome.setPromptText("Nome do remédio");
        TextField instrucoes = new TextField();
        instrucoes.setPromptText("Instruções de uso (opcional)");
        CheckBox sus = new CheckBox("Disponível no SUS");
        VBox lista = new VBox(4);
        ScrollPane rolagem = new ScrollPane(lista);
        rolagem.setFitToWidth(true);
        rolagem.setPrefHeight(120);
        rolagem.setMinHeight(120);
        Label erro = erro();

        Button adicionar = new Button("Adicionar remédio");
        adicionar.setOnAction(e -> {
            if (nome.getText().isBlank()) {
                erro.setText("Informe o nome do remédio.");
                return;
            }
            medicamentos.add(new Medicamento(nome.getText().trim(), instrucoes.getText().trim(), sus.isSelected()));
            nome.clear();
            instrucoes.clear();
            sus.setSelected(false);
            erro.setText("");
            mostrarMedicamentos(lista, medicamentos);
        });

        VBox formulario = new VBox(8,
            new Label("Receita: adicione os remédios prescritos (opcional)"),
            nome, instrucoes, sus, adicionar, rolagem, erro);
        formulario.setPadding(new Insets(16));
        formulario.setPrefWidth(420);

        ButtonType confirmar = new ButtonType("Concluir", ButtonBar.ButtonData.OK_DONE);
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Concluir atendimento");
        dialogo.setResizable(true);
        dialogo.getDialogPane().setContent(formulario);
        dialogo.getDialogPane().getButtonTypes().addAll(confirmar, ButtonType.CANCEL);

        Button ok = (Button) dialogo.getDialogPane().lookupButton(confirmar);
        ok.addEventFilter(ActionEvent.ACTION, evento -> {
            try {
                if (!nome.getText().isBlank()) {
                    throw new IllegalArgumentException("Clique em \"Adicionar remédio\" ou limpe o campo do nome.");
                }
                Navegacao.agendamentoService().registrarRealizacao(agendamento.getId(), medicamentos);
            } catch (RuntimeException ex) {
                erro.setText(ex.getMessage());
                evento.consume();
            }
        });

        if (dialogo.showAndWait().filter(botao -> botao == confirmar).isPresent()) {
            recarregar();
        }
    }

    private static void mostrarMedicamentos(VBox lista, List<Medicamento> medicamentos) {
        lista.getChildren().clear();
        for (Medicamento medicamento : medicamentos) {
            Label descricao = new Label(descrever(medicamento));
            descricao.setWrapText(true);
            Button remover = new Button("Remover");
            remover.setOnAction(e -> {
                medicamentos.remove(medicamento);
                mostrarMedicamentos(lista, medicamentos);
            });
            HBox linha = new HBox(8, descricao, remover);
            linha.setAlignment(Pos.CENTER_LEFT);
            lista.getChildren().add(linha);
        }
    }

    private static String descrever(Medicamento medicamento) {
        String instrucoes = medicamento.getInstrucoes() == null || medicamento.getInstrucoes().isBlank()
                ? "" : " - " + medicamento.getInstrucoes();
        return medicamento.getNome() + instrucoes + (medicamento.estaDisponivelNoSus() ? " (SUS)" : "");
    }

    private VBox colunaAgenda() {
        Label titulo = titulo("Agenda");

        Label erro = erro();
        VBox horarios = new VBox(6);
        List<HorarioDisponivel> lista = Navegacao.agendaService().listarHorariosDisponiveis(medico);
        if (lista.isEmpty()) {
            horarios.getChildren().add(new Label("Nenhum horário cadastrado."));
        }
        for (HorarioDisponivel horario : lista) {
            Label descricao = new Label(descrever(horario));
            Button remover = new Button("Remover");
            remover.setOnAction(e -> {
                try {
                    Navegacao.agendaService().removerHorarioDisponivel(medico, horario.getId());
                    recarregar();
                } catch (RuntimeException ex) {
                    erro.setText(ex.getMessage());
                }
            });
            HBox linha = new HBox(10, descricao, remover);
            linha.setAlignment(Pos.CENTER_LEFT);
            horarios.getChildren().add(linha);
        }

        ComboBox<DayOfWeek> dia = new ComboBox<>();
        dia.getItems().addAll(DayOfWeek.values());
        dia.setPromptText("Dia da semana");
        ComboBox<LocalTime> inicio = comboHorario("Início");
        ComboBox<LocalTime> fim = comboHorario("Fim");

        Button adicionar = new Button("Adicionar horário");
        adicionar.setOnAction(e -> {
            try {
                if (dia.getValue() == null) {
                    throw new IllegalArgumentException("Selecione o dia da semana.");
                }
                if (inicio.getValue() == null || fim.getValue() == null) {
                    throw new IllegalArgumentException("Selecione o horário inicial e final.");
                }
                if (!fim.getValue().isAfter(inicio.getValue())) {
                    throw new IllegalArgumentException("O horário final deve ser maior que o inicial.");
                }
                
                Navegacao.agendaService().adicionarHorarioDisponivel(medico, new HorarioDisponivel(null, dia.getValue(), inicio.getValue(), fim.getValue(), true));
                recarregar();
            
            } catch (RuntimeException ex) {
                erro.setText(ex.getMessage());
            }
        });

        HBox formulario = new HBox(8, dia, inicio, fim, adicionar);
        formulario.setAlignment(Pos.CENTER_LEFT);

        VBox coluna = new VBox(10, titulo, horarios, formulario, erro);
        coluna.setPrefWidth(480);
        return coluna;
    }

    private static ComboBox<LocalTime> comboHorario(String prompt) {
        ComboBox<LocalTime> combo = new ComboBox<>();
        for (int hora = 0; hora < 24; hora++) {
            combo.getItems().add(LocalTime.of(hora, 0));
            combo.getItems().add(LocalTime.of(hora, 30));
        }
        combo.setPromptText(prompt);
        return combo;
    }

    private VBox colunaAgendamentos() {
        Label erro = erro();
        VBox coluna = new VBox(16, secaoPendentes(erro), secaoConfirmados(erro), secaoHistorico(erro), erro);
        coluna.setPrefWidth(440);
        return coluna;
    }

    private VBox secaoPendentes(Label erro) {
        VBox secao = new VBox(8, titulo("Solicitações pendentes"));
        List<Agendamento> pendencias = Navegacao.agendamentoService().listarSolicitacoesPendentes(medico);
        if (pendencias.isEmpty()) {
            secao.getChildren().add(new Label("Nenhuma solicitação pendente."));
        }
        for (Agendamento agendamento : pendencias) {
            
            Button confirmar = botaoAcao("Confirmar", erro, () -> Navegacao.agendamentoService().confirmarAgendamento(agendamento.getId()));
            Button recusar = botaoAcao("Recusar", erro, () -> Navegacao.agendamentoService().recusarAgendamento(agendamento.getId()));
            
            secao.getChildren().add(cartao(agendamento, false, confirmar, recusar));
        }
        return secao;
    }

    private VBox secaoConfirmados(Label erro) {
        VBox secao = new VBox(8, titulo("Agendamentos confirmados"));
        List<Agendamento> confirmados = Navegacao.agendamentoService().listarConfirmados(medico);
        if (confirmados.isEmpty()) {
            secao.getChildren().add(new Label("Nenhum agendamento confirmado."));
        }
        for (Agendamento agendamento : confirmados) {
            
            Button concluir = new Button("Concluir");
            concluir.setOnAction(e -> concluirComReceita(agendamento));

            Button cancelar = botaoAcao("Cancelar", erro, () -> Navegacao.agendamentoService().cancelarPeloMedico(agendamento.getId()));
            
            secao.getChildren().add(cartao(agendamento, false, concluir, cancelar));
        }
        return secao;
    }

    private VBox secaoHistorico(Label erro) {
        VBox secao = new VBox(8, titulo("Histórico de atendimentos"));
        List<Agendamento> historico = Navegacao.agendaService().listarHistoricoAtendimentos(medico);
        
        if (historico.isEmpty()) {
            secao.getChildren().add(new Label("Nenhum atendimento no histórico."));
        }
        
        for (Agendamento agendamento : historico) {
            if (agendamento.getStatus() == StatusAgendamento.RECUSADO) {
                Button reabrir = botaoAcao("Reabrir", erro, () -> Navegacao.agendamentoService().reabrirAgendamento(agendamento.getId()));
                secao.getChildren().add(cartao(agendamento, true, reabrir));
            } else {
                secao.getChildren().add(cartao(agendamento, true));
            }
        }
        
        return secao;
    }

    private HBox rodape() {
        Button sair = new Button("Sair");
        sair.setOnAction(e -> Navegacao.irPara(new TelaInicial().criar()));
        HBox rodape = new HBox(sair);
        rodape.setAlignment(Pos.CENTER_RIGHT);
        rodape.setPadding(new Insets(10, 24, 16, 24));
        return rodape;
    }

    /** Botão que executa a ação, recarrega o painel e mostra a mensagem de erro se algo falhar. */
    private Button botaoAcao(String texto, Label erro, Runnable acao) {
        Button botao = new Button(texto);
        botao.setOnAction(e -> {
            try {
                acao.run();
                recarregar();
            } catch (RuntimeException ex) {
                erro.setText(ex.getMessage());
            }
        });
        return botao;
    }

    private static VBox cartao(Agendamento agendamento, boolean comStatus, Button... botoes) {
        String texto = descrever(agendamento);
        if (comStatus && agendamento.getStatus() != null) {
            texto += " | " + agendamento.getStatus().name();
        }
        Label descricao = new Label(texto);
        descricao.setWrapText(true);

        VBox item = new VBox(6, descricao);
        if (botoes.length > 0) {
            item.getChildren().add(new HBox(8, botoes));
        }
        item.setPadding(new Insets(8));
        item.setStyle("-fx-background-color: white; -fx-background-radius: 6;");
        return item;
    }

    private void recarregar() {
        Medico atual = Navegacao.medicoService().buscarPorId(medico.getId());
        Navegacao.irPara(new PainelMedico(atual != null ? atual : medico).criar());
    }

    private Medico medicoAtual() {
        Medico atual = Navegacao.medicoService().buscarPorId(medico.getId());
        return atual != null ? atual : medico;
    }

    private static String descrever(HorarioDisponivel horario) {
        String dia = horario.getDiaDaSemana() == null ? "" : horario.getDiaDaSemana().toString();
        String inicio = horario.getHoraInicio() == null ? "" : horario.getHoraInicio().toString();
        String fim = horario.getHoraFim() == null ? "" : horario.getHoraFim().toString();
        return dia + "  " + inicio + " - " + fim + (horario.estaDisponivel() ? "" : " (indisponível)");
    }

    private static String descrever(Agendamento agendamento) {
        String paciente = agendamento.getPaciente() == null ? "Paciente" : texto(agendamento.getPaciente().getNome());
        String tipo = agendamento.getTipo() == TipoAgendamento.EXAME ? "Exame" : "Consulta";
        String exame = agendamento.getExame() == null ? "" : " - " + texto(agendamento.getExame().getNome());
        String quando = agendamento.getDataHora() == null ? "" : agendamento.getDataHora().format(FORMATO_DATA);
        return paciente + " | " + tipo + exame + " | " + quando;
    }

    private static Label titulo(String texto) {
        Label titulo = new Label(texto);
        titulo.setFont(Font.font("System", FontWeight.BOLD, 18));
        return titulo;
    }

    private static Label erro() {
        Label erro = new Label();
        erro.setStyle("-fx-text-fill: #b00020;");
        erro.setWrapText(true);
        return erro;
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }
}