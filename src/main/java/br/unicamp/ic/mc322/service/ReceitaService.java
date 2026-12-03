package br.unicamp.ic.mc322.service;

import br.unicamp.ic.mc322.exception.AgendamentoException;
import br.unicamp.ic.mc322.model.Medicamento;
import br.unicamp.ic.mc322.model.Receita;
import br.unicamp.ic.mc322.persistence.ReceitaRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class ReceitaService {

    private final ReceitaRepository receitaRepository = new ReceitaRepository();

    public ReceitaService() {
    }

    
    public Receita emitir(String agendamentoId, List<Medicamento> medicamentos) {
        if (medicamentos == null || medicamentos.isEmpty()) {
            return null;
        }
        for (Medicamento medicamento : medicamentos) {
            if (medicamento.getNome() == null || medicamento.getNome().isBlank()) {
                throw new AgendamentoException("Informe o nome de todos os medicamentos.");
            }
        }
        Receita receita = new Receita(UUID.randomUUID().toString(), agendamentoId, LocalDate.now(), new ArrayList<>(medicamentos));
        
        List<Receita> receitas = receitaRepository.carregar();
        receitas.add(receita);
        receitaRepository.salvar(receitas);
        
        return receita;
    }


    public Receita buscarPorAgendamento(String agendamentoId) {
        for (Receita receita : receitaRepository.carregar()) {
            if (Objects.equals(receita.getAgendamentoId(), agendamentoId)) {
                return receita;
            }
        }

        return null;
    }

    public void removerDosAgendamentos(Collection<String> agendamentoIds) {
        List<Receita> receitas = receitaRepository.carregar();
        if (receitas.removeIf(receita -> agendamentoIds.contains(receita.getAgendamentoId()))) {
            receitaRepository.salvar(receitas);
        }
    }

    // Remédios em ordem decrescente de quantidade de receitas em que aparecem.
    public List<MedicamentoRecomendado> relatorioMedicamentos() {
        Map<String, String> nomes = new LinkedHashMap<>();
        Map<String, Integer> quantidades = new LinkedHashMap<>();
        Map<String, Boolean> sus = new LinkedHashMap<>();

        for (Receita receita : receitaRepository.carregar()) {
            List<String> contadosNestaReceita = new ArrayList<>();
            for (Medicamento medicamento : receita.getMedicamentos()) {
                
                if (medicamento.getNome() == null) {
                    continue;
                }
                String chave = medicamento.getNome().trim().toLowerCase(Locale.ROOT);
                
                if (contadosNestaReceita.contains(chave)) {
                    continue;
                }
                
                contadosNestaReceita.add(chave);
                nomes.putIfAbsent(chave, medicamento.getNome().trim());
                quantidades.merge(chave, 1, Integer::sum);
                sus.put(chave, medicamento.estaDisponivelNoSus());

            }
        }

        List<MedicamentoRecomendado> relatorio = new ArrayList<>();
        
        for (String chave : nomes.keySet()) {
            relatorio.add(new MedicamentoRecomendado(nomes.get(chave), quantidades.get(chave), sus.get(chave)));
        }
        
        relatorio.sort(Comparator.comparingInt(MedicamentoRecomendado::quantidadeReceitas).reversed().thenComparing(MedicamentoRecomendado::nome, String.CASE_INSENSITIVE_ORDER));
        return relatorio;
    }
}