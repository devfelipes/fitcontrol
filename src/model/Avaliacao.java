package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Avaliacao {
    private int codAvaliacao;
    private int codAluno;
    private int codProfessor;
    private LocalDate data;
    private BigDecimal peso;
    private BigDecimal altura;
    private BigDecimal percentualGordura;
    private String observacao;

    private String nomeAluno;
    private String nomeProfessor;
    private BigDecimal imc;

    public Avaliacao() {
    }

    public int getCodAvaliacao() { return codAvaliacao; }
    public void setCodAvaliacao(int codAvaliacao) { this.codAvaliacao = codAvaliacao; }

    public int getCodAluno() { return codAluno; }
    public void setCodAluno(int codAluno) { this.codAluno = codAluno; }

    public int getCodProfessor() { return codProfessor; }
    public void setCodProfessor(int codProfessor) { this.codProfessor = codProfessor; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public BigDecimal getPeso() { return peso; }
    public void setPeso(BigDecimal peso) { this.peso = peso; }

    public BigDecimal getAltura() { return altura; }
    public void setAltura(BigDecimal altura) { this.altura = altura; }

    public BigDecimal getPercentualGordura() { return percentualGordura; }
    public void setPercentualGordura(BigDecimal percentualGordura) { this.percentualGordura = percentualGordura; }

    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }

    public String getNomeAluno() { return nomeAluno; }
    public void setNomeAluno(String nomeAluno) { this.nomeAluno = nomeAluno; }

    public String getNomeProfessor() { return nomeProfessor; }
    public void setNomeProfessor(String nomeProfessor) { this.nomeProfessor = nomeProfessor; }

    public BigDecimal getImc() { return imc; }
    public void setImc(BigDecimal imc) { this.imc = imc; }
}
