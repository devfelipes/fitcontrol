package model;

public class Exercicio {
    private int codExercicio;
    private String nome;
    private String descricao;
    private String grupoMuscular;

    public Exercicio(int codExercicio, String nome, String descricao, String grupoMuscular) {
        this.codExercicio = codExercicio;
        this.nome = nome;
        this.descricao = descricao;
        this.grupoMuscular = grupoMuscular;
    }

    public int getCodExercicio() { return codExercicio; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public String getGrupoMuscular() { return grupoMuscular; }
}
