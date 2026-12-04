package br.unicamp.ic.mc322.persistence;

import br.unicamp.ic.mc322.model.Medicamento;
import br.unicamp.ic.mc322.model.Receita;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ReceitaRepository {

    private static final Path ARQUIVO = Path.of("data", "receitas.xml");

    public ReceitaRepository() {
    }

    public List<Receita> carregar() {
        Document doc = XmlUtil.ler(ARQUIVO, "receitas");
        List<Receita> receitas = new ArrayList<>();

        for (Element er : XmlUtil.filhos(doc.getDocumentElement(), "receita")) {
            Receita receita = new Receita();
            receita.setId(XmlUtil.texto(er, "id"));
            receita.setAgendamentoId(XmlUtil.texto(er, "agendamentoId"));
            receita.setDataEmissao(XmlUtil.data(XmlUtil.texto(er, "dataEmissao")));

            List<Medicamento> medicamentos = new ArrayList<>();
            Element container = XmlUtil.filho(er, "medicamentos");
            if (container != null) {
                for (Element em : XmlUtil.filhos(container, "medicamento")) {
                    medicamentos.add(new Medicamento(
                        XmlUtil.texto(em, "nome"),
                        XmlUtil.texto(em, "instrucoes"),
                        XmlUtil.logico(XmlUtil.texto(em, "disponivelSus"))));
                }
            }

            receita.setMedicamentos(medicamentos);
            receitas.add(receita);
        }
        return receitas;
    }


    public void salvar(List<Receita> receitas) {
        
        Document doc = XmlUtil.criarDocumento("receitas");
        Element raiz = doc.getDocumentElement();

        for (Receita receita : receitas) {
            Element er = doc.createElement("receita");
            raiz.appendChild(er);

            XmlUtil.add(doc, er, "id", receita.getId());
            XmlUtil.add(doc, er, "agendamentoId", receita.getAgendamentoId());
            XmlUtil.add(doc, er, "dataEmissao", receita.getDataEmissao());

            Element medicamentos = doc.createElement("medicamentos");
            er.appendChild(medicamentos);
            for (Medicamento medicamento : receita.getMedicamentos()) {
                Element em = XmlUtil.add(doc, medicamentos, "medicamento", null);
                XmlUtil.add(doc, em, "nome", medicamento.getNome());
                XmlUtil.add(doc, em, "instrucoes", medicamento.getInstrucoes());
                XmlUtil.add(doc, em, "disponivelSus", medicamento.estaDisponivelNoSus());
            }
        }
        
        XmlUtil.salvar(doc, ARQUIVO);
    }
}