package ui;

import com.sun.net.httpserver.HttpExchange;
import model.Aluno;
import model.Matricula;
import model.Plano;
import service.AlunoService;
import service.MatriculaService;
import service.PlanoService;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import static ui.Http.esc;

public class MatriculaPagina extends Pagina {
    private final MatriculaService matriculaService;
    private final AlunoService alunoService;
    private final PlanoService planoService;

    public MatriculaPagina(MatriculaService matriculaService, AlunoService alunoService, PlanoService planoService) {
        this.matriculaService = matriculaService;
        this.alunoService = alunoService;
        this.planoService = planoService;
    }

    @Override
    protected void tratar(HttpExchange ex) throws Exception {
        String caminho = ex.getRequestURI().getPath();

        if (isPost(ex) && caminho.equals("/matriculas/inativar")) {
            Map<String, String> form = Http.lerFormulario(ex);
            matriculaService.inativar(Integer.parseInt(form.get("cod")));
            Http.redirecionar(ex, "/matriculas?msg=" + Http.url("Matrícula inativada."));
            return;
        }
        if (isPost(ex) && caminho.equals("/matriculas/nova")) {
            Map<String, String> form = Http.lerFormulario(ex);
            try {
                matriculaService.matricular(Integer.parseInt(form.get("aluno")), Integer.parseInt(form.get("plano")));
                Http.redirecionar(ex, "/matriculas?msg=" + Http.url(
                        "Matrícula realizada! Se o aluno já tinha matrícula ativa, ela foi encerrada."));
            } catch (SQLException e) {
                Http.redirecionar(ex, "/matriculas?erro=" + Http.url(e.getMessage()));
            }
            return;
        }
        mostrar(ex, Http.lerUrl(ex));
    }

    private void mostrar(HttpExchange ex, Map<String, String> url) throws Exception {
        String busca = url.getOrDefault("busca", "");
        String situacao = url.getOrDefault("situacao", "todas");
        if (!situacao.equals("ativas") && !situacao.equals("inativas")) {
            situacao = "todas";
        }

        List<Matricula> matriculas = matriculaService.listar(busca, situacao);
        List<Aluno> alunos = alunoService.listar();
        List<Plano> planos = planoService.listar();

        StringBuilder html = new StringBuilder();

        html.append("<div class='card'><h2>Nova matrícula</h2>")
            .append("<form class='linha' method='post' action='/matriculas/nova'>")
            .append("<label>Aluno<select name='aluno' required><option value=''>Selecione...</option>");
        for (Aluno a : alunos) {
            html.append("<option value='").append(a.getCodAluno()).append("'>").append(esc(a.getNome())).append("</option>");
        }
        html.append("</select></label><label>Plano<select name='plano' required><option value=''>Selecione...</option>");
        for (Plano p : planos) {
            html.append("<option value='").append(p.getCodPlano()).append("'>")
                .append(esc(p.getNome())).append(" - ").append(Formato.dinheiro(p.getValor()))
                .append(" (").append(p.getDuracaoMeses()).append(p.getDuracaoMeses() == 1 ? " mês" : " meses").append(")</option>");
        }
        html.append("</select></label><button type='submit'>Matricular</button></form></div>");

        html.append("<div class='card'><h2>Matrículas (").append(matriculas.size()).append(")</h2>");

        String seletorSituacao = "<select name='situacao'>"
                + opcao("todas", "Todas", situacao)
                + opcao("ativas", "Ativas", situacao)
                + opcao("inativas", "Inativas", situacao)
                + "</select>";
        boolean filtrando = !busca.isEmpty() || !situacao.equals("todas");
        html.append("<form class='filtro' method='get' action='/matriculas'>")
            .append("<input type='search' name='busca' value='").append(esc(busca))
            .append("' placeholder='Buscar por aluno ou plano'>")
            .append(seletorSituacao)
            .append("<button type='submit'>Filtrar</button>");
        if (filtrando) {
            html.append("<a class='botao secundario' href='/matriculas'>Limpar</a>");
        }
        html.append("</form>");

        html.append("<table><tr><th>Aluno</th><th>Telefone</th><th>Plano</th><th>Valor</th>")
            .append("<th>Início</th><th>Fim</th><th>Situação</th><th>Ações</th></tr>");
        for (Matricula m : matriculas) {
            html.append("<tr>")
                .append("<td>").append(esc(m.getNomeAluno())).append("</td>")
                .append("<td>").append(esc(m.getTelefoneAluno())).append("</td>")
                .append("<td>").append(esc(m.getNomePlano())).append("</td>")
                .append("<td>").append(Formato.dinheiro(m.getValorPlano())).append("</td>")
                .append("<td>").append(Formato.data(m.getDataInicio())).append("</td>")
                .append("<td>").append(Formato.data(m.getDataFim())).append("</td>")
                .append("<td>").append(m.isAtiva()
                        ? "<span class='status ativa'>Ativa</span>"
                        : "<span class='status inativa'>Inativa</span>").append("</td>")
                .append("<td>");
            if (m.isAtiva()) {
                html.append("<form method='post' action='/matriculas/inativar' style='margin:0' ")
                    .append("onsubmit=\"return confirm('Inativar a matrícula de ").append(esc(m.getNomeAluno())).append("?')\">")
                    .append("<input type='hidden' name='cod' value='").append(m.getCodMatricula()).append("'>")
                    .append("<button class='perigo' type='submit'>Inativar</button></form>");
            }
            html.append("</td></tr>");
        }
        if (matriculas.isEmpty()) {
            html.append("<tr><td colspan='8' class='dica'>Nenhuma matrícula encontrada.</td></tr>");
        }
        html.append("</table></div>");

        Http.responderHtml(ex, 200, Layout.pagina("Matrículas", url, html.toString()));
    }

    private String opcao(String valor, String texto, String selecionado) {
        return "<option value='" + valor + "'" + (valor.equals(selecionado) ? " selected" : "") + ">" + texto + "</option>";
    }
}
