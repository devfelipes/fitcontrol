package model;

public class ProfessorTreinos {
    private String nomeProfessor;
    private int qtdTreinos;

    public ProfessorTreinos(String nomeProfessor, int qtdTreinos) {
        this.nomeProfessor = nomeProfessor;
        this.qtdTreinos = qtdTreinos;
    }

    public String getNomeProfessor() { return nomeProfessor; }
    public int getQtdTreinos() { return qtdTreinos; }
}
