package br.unicamp.ic.mc322.telas;

import br.unicamp.ic.mc322.model.Agendamento;
import br.unicamp.ic.mc322.model.Atendimento;
import br.unicamp.ic.mc322.model.Exame;
import br.unicamp.ic.mc322.model.Medico;
import br.unicamp.ic.mc322.model.Paciente;
import br.unicamp.ic.mc322.model.enums.StatusAgendamento;
import br.unicamp.ic.mc322.model.enums.TipoAgendamento;
import br.unicamp.ic.mc322.strategy.BuscaPorDisponibilidade;
import br.unicamp.ic.mc322.strategy.BuscaPorEspecialidade;
import br.unicamp.ic.mc322.strategy.BuscaPorExame;
import br.unicamp.ic.mc322.strategy.BuscaPorNome;
import br.unicamp.ic.mc322.strategy.BuscaStrategy;
import br.unicamp.ic.mc322.model.Medicamento;
import br.unicamp.ic.mc322.model.Receita;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.StringConverter;
import javafx.scene.layout.Priority;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

public class PainelPaciente {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FORMATO_DIA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private Paciente paciente;
    private final VBox resultados = new VBox(8);
    private final VBox horariosDisponiveis = new VBox(6);
    private final VBox proximos = new VBox(6);
    private final VBox historico = new VBox(6);
    private final DatePicker data = new DatePicker();
    private final Label mensagem = new Label();

    public PainelPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public Parent criar() {
        atualizarAgendamentos();

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #eef2f7;");
        root.setTop(cabecalho());

        HBox colunas = new HBox(20, colunaBusca(), colunaAgendamentos());
        colunas.setPadding(new Insets(20));
        colunas.setAlignment(Pos.TOP_LEFT);
        root.setCenter(colunas);
        root.setBottom(rodape());
        return root;
    }

    private VBox cabecalho() {
        Label nome = new Label(texto(paciente.getNome()));
        nome.setFont(Font.font("System", FontWeight.BOLD, 24));
        nome.setStyle("-fx-text-fill: white;");
        Label dados = new Label("E-mail: " + texto(paciente.getEmail()) + "   |   CPF: " + texto(paciente.getCpf()) + "   |   Telefone: " + texto(paciente.getTelefone()));
        dados.setStyle("-fx-text-fill: white;");

        VBox cabecalho = new VBox(4, nome, dados);
        cabecalho.setPadding(new Insets(18, 24, 18, 24));
        cabecalho.setStyle("-fx-background-color: #1f6feb;");
        return cabecalho;
    }

    private VBox colunaBusca() {
        Label titulo = titulo("Buscar médicos");

        TextField termo = new TextField();
        termo.setPromptText("Nome, especialidade ou exame");
        termo.setMaxWidth(470);

        Button porNome = new Button("Buscar por nome");
        porNome.setOnAction(e -> pesquisar(new BuscaPorNome(termo.getText()), null));

        Button porEspecialidade = new Button("Buscar por especialidade");
        porEspecialidade.setOnAction(e -> pesquisar(new BuscaPorEspecialidade(termo.getText()), null));

        Button porExame = new Button("Buscar por exame");
        porExame.setOnAction(e -> pesquisar(new BuscaPorExame(termo.getText()), termo.getText().trim()));

        HBox botoes = new HBox(8, porNome, porEspecialidade, porExame);
        botoes.setAlignment(Pos.CENTER_LEFT);

        ComboBox<DayOfWeek> dia = new ComboBox<>();
        dia.getItems().addAll(DayOfWeek.values());
        dia.setPromptText("Dia da semana");
        Button porDisponibilidade = new Button("Buscar por disponibilidade");
        porDisponibilidade.setOnAction(e -> pesquisar(new BuscaPorDisponibilidade(dia.getValue()), null));
        HBox disponibilidade = new HBox(8, dia, porDisponibilidade);
        disponibilidade.setAlignment(Pos.CENTER_LEFT);

        Label rotuloData = new Label("Data do agendamento");
        configurarCalendario();
        Label instrucao = new Label("Clique em \"Ver horários\" em um médico para escolher um horário.");

        mensagem.setStyle("-fx-text-fill: #333333;");
        mensagem.setWrapText(true);

        if (resultados.getChildren().isEmpty()) {
            resultados.getChildren().add(new Label("Use os campos acima para buscar médicos."));
        }

        VBox coluna = new VBox(10, titulo, termo, botoes, disponibilidade, rotuloData, data, instrucao, mensagem, resultados, horariosDisponiveis);
        coluna.setPrefWidth(500);
        return coluna;
    }

    private void configurarCalendario() {
        data.setPromptText("dd/mm/aaaa");
        data.setMaxWidth(470);
        data.setValue(LocalDate.now());
        data.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate valor) {
                return valor == null ? "" : valor.format(FORMATO_DIA);
            }

            @Override
            public LocalDate fromString(String texto) {
                try {
                    return texto == null || texto.isBlank() ? null : LocalDate.parse(texto.trim(), FORMATO_DIA);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        });
        data.valueProperty().addListener((obs, antigo, novo) -> horariosDisponiveis.getChildren().clear());
    }

    private VBox colunaAgendamentos() {
        Label tituloProximos = titulo("Próximos agendamentos");
        Label tituloHistorico = titulo("Histórico de atendimentos");
        VBox coluna = new VBox(10, tituloProximos, proximos, tituloHistorico, historico);
        coluna.setPrefWidth(440);
        return coluna;
    }

    private HBox rodape() {
        Button sair = new Button("Sair");
        sair.setOnAction(e -> Navegacao.irPara(new TelaInicial().criar()));
        HBox rodape = new HBox(sair);
        rodape.setAlignment(Pos.CENTER_RIGHT);
        rodape.setPadding(new Insets(10, 24, 16, 24));
        return rodape;
    }

    private void pesquisar(BuscaStrategy estrategia, String termoExame) {
        resultados.getChildren().clear();
        List<Medico> medicos;
        try {
            medicos = Navegacao.busca().buscar(estrategia);
        } catch (RuntimeException ex) {
            mensagem.setStyle("-fx-text-fill: #b00020;");
            mensagem.setText(ex.getMessage());
            return;
        }
        mensagem.setStyle("-fx-text-fill: #333333;");
        mensagem.setText(medicos.size() + " médico(s) encontrado(s).");
        if (medicos.isEmpty()) {
            resultados.getChildren().add(new Label("Nenhum médico encontrado."));
            return;
        }
        for (Medico medico : medicos) {
            Label informacoes = new Label(resumo(medico));
            informacoes.setWrapText(true);
            Button verHorarios = new Button("Ver horários");
            verHorarios.setOnAction(e -> mostrarHorarios(medico, termoExame));

            VBox item = new VBox(6, informacoes, verHorarios);
            item.setPadding(new Insets(8));
            item.setStyle("-fx-background-color: white; -fx-background-radius: 6;");
            resultados.getChildren().add(item);
        }
    }

    private void mostrarHorarios(Medico medico, String termoExame) {
        horariosDisponiveis.getChildren().clear();
        mensagem.setStyle("-fx-text-fill: #333333;");
        LocalDate dia = data.getValue();
        if (dia == null) {
            mensagem.setText("Selecione uma data no calendário.");
            return;
        }
        List<LocalDateTime> horarios = Navegacao.agendaService().listarHorariosDisponiveis(medico, dia);
        horariosDisponiveis.getChildren().add(titulo("Horários de " + texto(medico.getNome()) + " em " + dia.format(FORMATO_DIA)));
        if (horarios.isEmpty()) {
            horariosDisponiveis.getChildren().add(new Label("Nenhum horário disponível nesse dia."));
            return;
        }
        FlowPane botoes = new FlowPane(8, 8);
        for (LocalDateTime horario : horarios) {
            Button agendar = new Button(horario.toLocalTime().format(FORMATO_HORA));
            agendar.setOnAction(e -> solicitar(medico, termoExame, horario));
            botoes.getChildren().add(agendar);
        }
        horariosDisponiveis.getChildren().add(botoes);
    }

    private void solicitar(Medico medico, String termoExame, LocalDateTime quando) {
        try {
            if (termoExame == null) {
                Navegacao.agendamentoService().solicitarConsulta(paciente, medico, quando);
            } else {
                Exame exame = encontrarExame(medico, termoExame);
                if (exame == null) {
                    throw new IllegalArgumentException("Este médico não oferece o exame pesquisado.");
                }
                Navegacao.agendamentoService().solicitarExame(paciente, medico, exame, quando);
            }
            mensagem.setStyle("-fx-text-fill: #1a7f37;");
            mensagem.setText("Solicitação enviada com sucesso.");
            horariosDisponiveis.getChildren().clear();
            atualizarAgendamentos();
        } catch (RuntimeException ex) {
            mensagem.setStyle("-fx-text-fill: #b00020;");
            mensagem.setText(ex.getMessage());
        }
    }

    private void atualizarAgendamentos() {
        Paciente atual = Navegacao.pacienteService().buscarPorId(paciente.getId());
        if (atual != null) {
            paciente = atual;
        }

        proximos.getChildren().clear();
        historico.getChildren().clear();

        List<Agendamento> listaProximos = Navegacao.agendamentoService().listarProximosAgendamentos(paciente);
        if (listaProximos.isEmpty()) {
            proximos.getChildren().add(new Label("Nenhum agendamento próximo."));
        }
        for (Agendamento agendamento : listaProximos) {
            proximos.getChildren().add(itemProximo(agendamento));
        }

        List<Agendamento> listaHistorico = Navegacao.pacienteService().listarHistorico(paciente);
        if (listaHistorico.isEmpty()) {
            historico.getChildren().add(new Label("Nenhum atendimento no histórico."));
        }
        for (Agendamento agendamento : listaHistorico) {
            historico.getChildren().add(itemHistorico(agendamento));
        }
    }

    private static Exame encontrarExame(Medico medico, String termo) {
        if (medico.getExamesOferecidos() == null) {
            return null;
        }
        String procurado = normalizar(termo);
        for (Exame exame : medico.getExamesOferecidos()) {
            if (normalizar(exame.getNome()).contains(procurado)) {
                return exame;
            }
        }
        return null;
    }

    private HBox itemProximo(Agendamento agendamento) {
        Label texto = new Label(descrever(agendamento));
        texto.setWrapText(true);
        HBox.setHgrow(texto, Priority.ALWAYS);

        Button cancelar = new Button("Cancelar");
        cancelar.setOnAction(e -> {
            try {
                Navegacao.agendamentoService().cancelarPeloPaciente(agendamento.getId());
                mensagem.setStyle("-fx-text-fill: #1a7f37;");
                mensagem.setText("Agendamento cancelado.");
                horariosDisponiveis.getChildren().clear();
                atualizarAgendamentos();
            } catch (RuntimeException ex) {
                mensagem.setStyle("-fx-text-fill: #b00020;");
                mensagem.setText(ex.getMessage());
            }
        });

        HBox linha = new HBox(10, texto, cancelar);
        linha.setAlignment(Pos.CENTER_LEFT);
        linha.setPadding(new Insets(6));
        linha.setStyle("-fx-background-color: white; -fx-background-radius: 6;");
        
        return linha;
    }

    private static VBox itemHistorico(Agendamento agendamento) {
        Label descricao = new Label(descrever(agendamento));
        descricao.setWrapText(true);

        VBox item = new VBox(4, descricao);
        item.setPadding(new Insets(6));
        item.setStyle("-fx-background-color: white; -fx-background-radius: 6;");

        Receita receita = Navegacao.receitaService().buscarPorAgendamento(agendamento.getId());
        if (receita != null) {
            Label titulo = new Label("Receita emitida em " + receita.getDataEmissao().format(FORMATO_DIA));
            titulo.setFont(Font.font("System", FontWeight.BOLD, 12));
            item.getChildren().add(titulo);
            for (Medicamento medicamento : receita.getMedicamentos()) {
                Label linha = new Label("- " + descrever(medicamento));
                linha.setWrapText(true);
                item.getChildren().add(linha);
            }
        }
        return item;
    }

    private static String descrever(Medicamento medicamento) {
        String instrucoes = medicamento.getInstrucoes() == null || medicamento.getInstrucoes().isBlank() ? "" : " | Instruções: " + medicamento.getInstrucoes();
        String sus = medicamento.estaDisponivelNoSus() ? " | Disponível no SUS" : " | Não disponível no SUS";
        return texto(medicamento.getNome()) + instrucoes + sus;
    }

    private static String descrever(Agendamento agendamento) {
        String medico = agendamento.getMedico() == null ? "" : texto(agendamento.getMedico().getNome());
        String tipo = agendamento.getTipo() == TipoAgendamento.EXAME ? "Exame" : "Consulta";
        String exame = agendamento.getExame() == null ? "" : " - " + texto(agendamento.getExame().getNome());
        String quando = agendamento.getDataHora() == null ? "" : agendamento.getDataHora().format(FORMATO_DATA);
        String status = agendamento.getStatus() == null ? "" : " | " + agendamento.getStatus().name();
        return medico + " | " + tipo + exame + " | " + quando + status;
    }

    private static String resumo(Medico medico) {
        StringBuilder resumo = new StringBuilder(texto(medico.getNome()));
        if (medico.getCrm() != null) {
            resumo.append(" | CRM ").append(medico.getCrm());
        }
        if (medico.getEspecialidades() != null && !medico.getEspecialidades().isEmpty()) {
            resumo.append("\nEspecialidades: ").append(nomes(medico.getEspecialidades()));
        }
        if (medico.getExamesOferecidos() != null && !medico.getExamesOferecidos().isEmpty()) {
            resumo.append("\nExames: ").append(nomes(medico.getExamesOferecidos()));
        }
        return resumo.toString();
    }

    private static String nomes(List<? extends Atendimento> atendimentos) {
        StringBuilder nomes = new StringBuilder();
        for (int i = 0; i < atendimentos.size(); i++) {
            if (i > 0) {
                nomes.append(", ");
            }
            nomes.append(texto(atendimentos.get(i).getNome()));
        }
        return nomes.toString();
    }

    private static Label titulo(String texto) {
        Label titulo = new Label(texto);
        titulo.setFont(Font.font("System", FontWeight.BOLD, 18));
        return titulo;
    }

    private static String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase(Locale.ROOT);
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }
}