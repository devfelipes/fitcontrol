package model;

import java.math.BigDecimal;

public class Plano {
    private int codPlano;
    private String nome;
    private BigDecimal valor;
    private int duracaoMeses;

    public Plano(int codPlano, String nome, BigDecimal valor, int duracaoMeses) {
        this.codPlano = codPlano;
        this.nome = nome;
        this.valor = valor;
        this.duracaoMeses = duracaoMeses;
    }

    public int getCodPlano() { return codPlano; }
    public String getNome() { return nome; }
    public BigDecimal getValor() { return valor; }
    public int getDuracaoMeses() { return duracaoMeses; }
}
