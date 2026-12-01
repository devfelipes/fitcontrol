package ui;

import com.sun.net.httpserver.HttpExchange;
import model.AvaliacaoImc;
import model.ProfessorTreinos;
import model.ReceitaPlano;
import service.RelatorioService;

import java.util.List;
import java.util.Map;

import static ui.Http.esc;

public class RelatorioPagina extends Pagina {
    private final RelatorioService relatorioService;

    public RelatorioPagina(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @Override
    protected void tratar(HttpExchange ex) throws Exception {
        Map<String, String> url = Http.lerUrl(ex);
        int minAlunos = numero(url.get("minAlunos"), 2);
        int minTreinos = numero(url.get("minTreinos"), 3);

        List<ReceitaPlano> planos = relatorioService.planosMaisVendidos(minAlunos);
        List<ProfessorTreinos> professores = relatorioService.professoresComMaisTreinos(minTreinos);
        List<AvaliacaoImc> avaliacoes = relatorioService.avaliacoesComImc();

        StringBuilder html = new StringBuilder();

        html.append("<div class='card'><h2>Filtros</h2>")
            .append("<form class='linha' method='get' action='/relatorios'>")
            .append("<label>Planos com no mínimo (alunos ativos)<input type='number' min='0' name='minAlunos' value='")
            .append(minAlunos).append("'></label>")
            .append("<label>Professores com no mínimo (treinos)<input type='number' min='0' name='minTreinos' value='")
            .append(minTreinos).append("'></label>")
            .append("<button type='submit'>Aplicar</button></form></div>");

        html.append("<div class='card'><h2>Planos mais vendidos</h2>")
            .append("<table><tr><th>Plano</th><th>Alunos ativos</th><th>Receita</th></tr>");
        for (ReceitaPlano r : planos) {
            html.append("<tr><td>").append(esc(r.getNomePlano())).append("</td>")
                .append("<td>").append(r.getQtdAlunosAtivos()).append("</td>")
                .append("<td>").append(Formato.dinheiro(r.getReceitaTotal())).append("</td></tr>");
        }
        html.append(semResultado(planos.isEmpty(), 3)).append("</table></div>");

        html.append("<div class='card'><h2>Professores com mais treinos</h2>")
            .append("<table><tr><th>Professor</th><th>Treinos montados</th></tr>");
        for (ProfessorTreinos p : professores) {
            html.append("<tr><td>").append(esc(p.getNomeProfessor())).append("</td>")
                .append("<td>").append(p.getQtdTreinos()).append("</td></tr>");
        }
        html.append(semResultado(professores.isEmpty(), 2)).append("</table></div>");

        html.append("<div class='card'><h2>Avaliações físicas e IMC</h2>")
            .append("<table><tr><th>Aluno</th><th>Professor</th><th>Data</th><th>Peso (kg)</th>")
            .append("<th>Altura (m)</th><th>Gordura (%)</th><th>IMC</th></tr>");
        for (AvaliacaoImc a : avaliacoes) {
            html.append("<tr><td>").append(esc(a.getNomeAluno())).append("</td>")
                .append("<td>").append(esc(a.getNomeProfessor())).append("</td>")
                .append("<td>").append(Formato.data(a.getData())).append("</td>")
                .append("<td>").append(Formato.numero(a.getPeso())).append("</td>")
                .append("<td>").append(Formato.numero(a.getAltura())).append("</td>")
                .append("<td>").append(Formato.numero(a.getPercentualGordura())).append("</td>")
                .append("<td><b>").append(Formato.numero(a.getImc())).append("</b></td></tr>");
        }
        html.append(semResultado(avaliacoes.isEmpty(), 7)).append("</table></div>");

        Http.responderHtml(ex, 200, Layout.pagina("Relatórios", url, html.toString()));
    }

    private int numero(String texto, int padrao) {
        try {
            return Integer.parseInt(texto);
        } catch (Exception e) {
            return padrao;
        }
    }

    private String semResultado(boolean vazio, int colunas) {
        return vazio ? "<tr><td colspan='" + colunas + "' class='dica'>Nenhum resultado.</td></tr>" : "";
    }
}
