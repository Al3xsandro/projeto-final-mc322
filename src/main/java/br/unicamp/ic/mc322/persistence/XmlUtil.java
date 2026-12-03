package br.unicamp.ic.mc322.persistence;

import br.unicamp.ic.mc322.exception.PersistenciaException;
import br.unicamp.ic.mc322.model.enums.StatusAgendamento;
import br.unicamp.ic.mc322.model.enums.TipoAgendamento;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

final class XmlUtil {

    private XmlUtil() {
    }

    static Document criarDocumento(String raiz) {
        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            doc.appendChild(doc.createElement(raiz));
            return doc;
        } catch (Exception e) {
            throw new PersistenciaException("Falha ao criar o XML.", e);
        }
    }

    static Document ler(Path arquivo, String raiz) {
        try {
            if (!Files.exists(arquivo)) {
                return criarDocumento(raiz);
            }
            return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(arquivo.toFile());
        } catch (Exception e) {
            throw new PersistenciaException("Falha ao ler " + arquivo + ".", e);
        }
    }

    static void salvar(Document doc, Path arquivo) {
        try {
            if (arquivo.getParent() != null) {
                Files.createDirectories(arquivo.getParent());
            }
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformer.transform(new DOMSource(doc), new StreamResult(arquivo.toFile()));
        } catch (Exception e) {
            throw new PersistenciaException("Falha ao salvar " + arquivo + ".", e);
        }
    }

    static Element add(Document doc, Element pai, String tag, Object valor) {
        Element elemento = doc.createElement(tag);
        if (valor != null) {
            elemento.setTextContent(valor.toString());
        }
        pai.appendChild(elemento);
        return elemento;
    }

    static Element filho(Element pai, String tag) {
        for (Node n = pai.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n instanceof Element elemento && elemento.getTagName().equals(tag)) {
                return elemento;
            }
        }
        return null;
    }

    static List<Element> filhos(Element pai, String tag) {
        List<Element> elementos = new ArrayList<>();
        for (Node n = pai.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n instanceof Element elemento && elemento.getTagName().equals(tag)) {
                elementos.add(elemento);
            }
        }
        return elementos;
    }

    static String texto(Element pai, String tag) {
        Element elemento = filho(pai, tag);
        if (elemento == null) {
            return null;
        }
        String valor = elemento.getTextContent();
        return valor == null || valor.isEmpty() ? null : valor;
    }

    static LocalDate data(String valor) {
        try {
            return valor == null ? null : LocalDate.parse(valor);
        } catch (DateTimeParseException e) {
            throw new PersistenciaException("Data inválida no arquivo: " + valor, e);
        }
    }

    static LocalDateTime dataHora(String valor) {
        try {
            return valor == null ? null : LocalDateTime.parse(valor);
        } catch (DateTimeParseException e) {
            throw new PersistenciaException("Data/hora inválida no arquivo: " + valor, e);
        }
    }

    static LocalTime hora(String valor) {
        try {
            return valor == null ? null : LocalTime.parse(valor);
        } catch (DateTimeParseException e) {
            throw new PersistenciaException("Hora inválida no arquivo: " + valor, e);
        }
    }

    static boolean logico(String valor) {
        return valor != null && Boolean.parseBoolean(valor);
    }

    static TipoAgendamento tipoAgendamento(String valor) {
        try {
            return valor == null ? null : TipoAgendamento.valueOf(valor);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("Tipo de agendamento inválido no arquivo: " + valor, e);
        }
    }

    static StatusAgendamento statusAgendamento(String valor) {
        try {
            return valor == null ? null : StatusAgendamento.valueOf(valor);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("Status de agendamento inválido no arquivo: " + valor, e);
        }
    }

    static DayOfWeek diaDaSemana(String valor) {
        try {
            return valor == null ? null : DayOfWeek.valueOf(valor);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("Dia da semana inválido no arquivo: " + valor, e);
        }
    }
}