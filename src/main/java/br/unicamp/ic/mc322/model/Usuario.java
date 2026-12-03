package br.unicamp.ic.mc322.model;

import java.time.LocalDate;

public abstract class Usuario {

    private String id;
    private String nome;
    private String email;
    private String senha;
    private String telefone;
    private LocalDate dataCadastro;

    protected Usuario() {
    }

    protected Usuario(String id, String nome, String email, String senha, String telefone, LocalDate dataCadastro) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.telefone = telefone;
        this.dataCadastro = dataCadastro;
    }
    /** CRM para médico, e-mail para paciente. */
    public abstract String getLogin();

    /** O login é comparado sem diferenciar maiúsculas; a senha, exatamente. */
    public boolean autenticar(String login, String senha) {
        return getLogin() != null && getLogin().equalsIgnoreCase(login)
                && this.senha != null && this.senha.equals(senha);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDate dataCadastro) {
        this.dataCadastro = dataCadastro;
    }
}
