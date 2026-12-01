package model;

import java.math.BigDecimal;

public class ItemTreino {
    private int codTreino;
    private int codExercicio;
    private int series;
    private int repeticoes;
    private BigDecimal carga;
    private int ordem;

    private String nomeExercicio;
    private String grupoMuscular;

    public ItemTreino() {
    }

    public int getCodTreino() { return codTreino; }
    public void setCodTreino(int codTreino) { this.codTreino = codTreino; }

    public int getCodExercicio() { return codExercicio; }
    public void setCodExercicio(int codExercicio) { this.codExercicio = codExercicio; }

    public int getSeries() { return series; }
    public void setSeries(int series) { this.series = series; }

    public int getRepeticoes() { return repeticoes; }
    public void setRepeticoes(int repeticoes) { this.repeticoes = repeticoes; }

    public BigDecimal getCarga() { return carga; }
    public void setCarga(BigDecimal carga) { this.carga = carga; }

    public int getOrdem() { return ordem; }
    public void setOrdem(int ordem) { this.ordem = ordem; }

    public String getNomeExercicio() { return nomeExercicio; }
    public void setNomeExercicio(String nomeExercicio) { this.nomeExercicio = nomeExercicio; }

    public String getGrupoMuscular() { return grupoMuscular; }
    public void setGrupoMuscular(String grupoMuscular) { this.grupoMuscular = grupoMuscular; }
}
