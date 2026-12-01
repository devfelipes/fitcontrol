package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AvaliacaoImc {
    private String nomeAluno;
    private String nomeProfessor;
    private LocalDate data;
    private BigDecimal peso;
    private BigDecimal altura;
    private BigDecimal percentualGordura;
    private BigDecimal imc;

    public AvaliacaoImc(String nomeAluno, String nomeProfessor, LocalDate data, BigDecimal peso,
                        BigDecimal altura, BigDecimal percentualGordura, BigDecimal imc) {
        this.nomeAluno = nomeAluno;
        this.nomeProfessor = nomeProfessor;
        this.data = data;
        this.peso = peso;
        this.altura = altura;
        this.percentualGordura = percentualGordura;
        this.imc = imc;
    }

    public String getNomeAluno() { return nomeAluno; }
    public String getNomeProfessor() { return nomeProfessor; }
    public LocalDate getData() { return data; }
    public BigDecimal getPeso() { return peso; }
    public BigDecimal getAltura() { return altura; }
    public BigDecimal getPercentualGordura() { return percentualGordura; }
    public BigDecimal getImc() { return imc; }
}
