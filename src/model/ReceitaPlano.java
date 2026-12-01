package model;

import java.math.BigDecimal;

public class ReceitaPlano {
    private String nomePlano;
    private int qtdAlunosAtivos;
    private BigDecimal receitaTotal;

    public ReceitaPlano(String nomePlano, int qtdAlunosAtivos, BigDecimal receitaTotal) {
        this.nomePlano = nomePlano;
        this.qtdAlunosAtivos = qtdAlunosAtivos;
        this.receitaTotal = receitaTotal;
    }

    public String getNomePlano() { return nomePlano; }
    public int getQtdAlunosAtivos() { return qtdAlunosAtivos; }
    public BigDecimal getReceitaTotal() { return receitaTotal; }
}
