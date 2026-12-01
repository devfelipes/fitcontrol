package model;

import java.time.LocalDate;

public class Treino {
    private int codTreino;
    private int codAluno;
    private int codProfessor;
    private String nome;
    private String objetivo;
    private LocalDate dataCriacao;

    private String nomeAluno;
    private String nomeProfessor;
    private int qtdExercicios;

    public Treino() {
    }

    public int getCodTreino() { return codTreino; }
    public void setCodTreino(int codTreino) { this.codTreino = codTreino; }

    public int getCodAluno() { return codAluno; }
    public void setCodAluno(int codAluno) { this.codAluno = codAluno; }

    public int getCodProfessor() { return codProfessor; }
    public void setCodProfessor(int codProfessor) { this.codProfessor = codProfessor; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getObjetivo() { return objetivo; }
    public void setObjetivo(String objetivo) { this.objetivo = objetivo; }

    public LocalDate getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDate dataCriacao) { this.dataCriacao = dataCriacao; }

    public String getNomeAluno() { return nomeAluno; }
    public void setNomeAluno(String nomeAluno) { this.nomeAluno = nomeAluno; }

    public String getNomeProfessor() { return nomeProfessor; }
    public void setNomeProfessor(String nomeProfessor) { this.nomeProfessor = nomeProfessor; }

    public int getQtdExercicios() { return qtdExercicios; }
    public void setQtdExercicios(int qtdExercicios) { this.qtdExercicios = qtdExercicios; }
}
