package ui;

import com.sun.net.httpserver.HttpServer;
import conectaBD.ConectaPostgres;
import service.AlunoService;
import service.AvaliacaoService;
import service.ExercicioService;
import service.MatriculaService;
import service.PlanoService;
import service.ProfessorService;
import service.RelatorioService;
import service.TreinoService;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Servidor {
    private final HttpServer server;

    public Servidor(ConectaPostgres banco, int porta) throws IOException {
        AlunoService alunoService = new AlunoService(banco);
        PlanoService planoService = new PlanoService(banco);
        MatriculaService matriculaService = new MatriculaService(banco);
        RelatorioService relatorioService = new RelatorioService(banco);
        ProfessorService professorService = new ProfessorService(banco);
        TreinoService treinoService = new TreinoService(banco);
        ExercicioService exercicioService = new ExercicioService(banco);
        AvaliacaoService avaliacaoService = new AvaliacaoService(banco);

        server = HttpServer.create(new InetSocketAddress("localhost", porta), 0);
        server.createContext("/", ex -> Http.redirecionar(ex, "/alunos"));
        server.createContext("/alunos", new AlunoPagina(alunoService));
        server.createContext("/professores", new ProfessorPagina(professorService));
        server.createContext("/matriculas", new MatriculaPagina(matriculaService, alunoService, planoService));
        server.createContext("/treinos", new TreinoPagina(treinoService, alunoService, professorService, exercicioService));
        server.createContext("/avaliacoes", new AvaliacaoPagina(avaliacaoService, alunoService, professorService));
        server.createContext("/relatorios", new RelatorioPagina(relatorioService));
    }

    public void iniciar() {
        server.start();
    }

    public void parar() {
        server.stop(0);
    }
}
