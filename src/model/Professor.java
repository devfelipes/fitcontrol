package model;

public class Professor {
    private int codProfessor;
    private String nome;
    private String cpf;
    private String telefone;

    public Professor() {
    }

    public Professor(int codProfessor, String nome, String cpf, String telefone) {
        this.codProfessor = codProfessor;
        this.nome = nome;
        this.cpf = cpf;
        this.telefone = telefone;
    }

    public int getCodProfessor() { return codProfessor; }
    public void setCodProfessor(int codProfessor) { this.codProfessor = codProfessor; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
}
