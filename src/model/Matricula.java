package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Matricula {
    private int codMatricula;
    private String nomeAluno;
    private String telefoneAluno;
    private String nomePlano;
    private BigDecimal valorPlano;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private boolean ativa;

    public Matricula(int codMatricula, String nomeAluno, String telefoneAluno, String nomePlano,
                     BigDecimal valorPlano, LocalDate dataInicio, LocalDate dataFim, boolean ativa) {
        this.codMatricula = codMatricula;
        this.nomeAluno = nomeAluno;
        this.telefoneAluno = telefoneAluno;
        this.nomePlano = nomePlano;
        this.valorPlano = valorPlano;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.ativa = ativa;
    }

    public int getCodMatricula() { return codMatricula; }
    public String getNomeAluno() { return nomeAluno; }
    public String getTelefoneAluno() { return telefoneAluno; }
    public String getNomePlano() { return nomePlano; }
    public BigDecimal getValorPlano() { return valorPlano; }
    public LocalDate getDataInicio() { return dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public boolean isAtiva() { return ativa; }
}
