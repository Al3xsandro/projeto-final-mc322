# MedAgenda — Agendamento de Consultas e Exames

Projeto final de MC322 (Programação Orientada a Objetos) — IC/Unicamp.

## Como executar

Requisito: Java 17 ou superior instalado (o Gradle baixa o JDK 21 e o JavaFX automaticamente na primeira execução).

```bash
./gradlew run      # abre o sistema
./gradlew build    # compila e roda os testes
./gradlew test     # roda só os testes
```

## Logins de teste

Na primeira execução, o sistema já cria automaticamente os usuário abaixo (classe `DadosIniciais`), tal que os médicos e o paciente são **fictícios**.

**Portal do Médico** (login pelo CRM) — senha `medico123`

| Médico         | CRM           | Especialidade | Exames                            | Atende                           |
| --------------- | ------------- | ------------- | --------------------------------- | -------------------------------- |
| Helena Duarte   | `100001-SP` | Cardiologia   | Eletrocardiograma, Ecocardiograma | segunda e quarta, 08h–12h       |
| Rafael Moreira  | `100002-SP` | Pediatria     | Hemograma                         | terça e quinta, 13h–17h        |
| Camila Nogueira | `100003-SP` | Dermatologia  | Dermatoscopia                     | segunda 14h–18h, sexta 08h–12h |

**Portal do Paciente** (login pelo e-mail)

| E-mail                      | Senha           |
| --------------------------- | --------------- |
| `paciente@medagenda.test` | `paciente123` |

### Roteiro rápido de teste

1. Entre no **Portal do Paciente**, busque por especialidade (por exemplo: `cardio`) ou por exame.
2. Escolha uma data em que o médico atende (ex.: segunda-feira para a Dra. Helena), clique em **Ver horários** e escolha um horário.
3. Saia e entre no **Portal do Médico** com o CRM do médico escolhido: a solicitação aparece em **Solicitações pendentes** para confirmar ou recusar.

Onde os dados dese agendamento ficam? Eles ficam em `data/medicos.xml`, `data/pacientes.xml` e `data/agendamentos.xml`.

Se quise começar tudo novamente? É só apaguar a pasta `data/` e executar o sistema de novo.
