package ui;

import com.sun.net.httpserver.HttpExchange;
import model.Aluno;
import model.Avaliacao;
import model.Professor;
import service.AlunoService;
import service.AvaliacaoService;
import service.ProfessorService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static ui.Http.esc;
import static ui.Layout.campo;

public class AvaliacaoPagina extends Pagina {
    private final AvaliacaoService avaliacaoService;
    private final AlunoService alunoService;
    private final ProfessorService professorService;

    public AvaliacaoPagina(AvaliacaoService avaliacaoService, AlunoService alunoService, ProfessorService professorService) {
        this.avaliacaoService = avaliacaoService;
        this.alunoService = alunoService;
        this.professorService = professorService;
    }

    @Override
    protected void tratar(HttpExchange ex) throws Exception {
        String caminho = ex.getRequestURI().getPath();

        if (isPost(ex) && caminho.equals("/avaliacoes/salvar")) {
            salvar(ex);
        } else if (isPost(ex) && caminho.equals("/avaliacoes/excluir")) {
            excluir(ex);
        } else {
            Map<String, String> url = Http.lerUrl(ex);
            Avaliacao emEdicao = null;
            if (url.containsKey("editar")) {
                emEdicao = avaliacaoService.buscar(Integer.parseInt(url.get("editar")));
            }
            mostrar(ex, url, emEdicao);
        }
    }

    private void salvar(HttpExchange ex) throws Exception {
        Map<String, String> form = Http.lerFormulario(ex);

        Avaliacao avaliacao = new Avaliacao();
        String cod = form.getOrDefault("cod", "");
        if (!cod.isEmpty()) {
            avaliacao.setCodAvaliacao(Integer.parseInt(cod));
        }
        avaliacao.setCodAluno(Integer.parseInt(form.get("aluno")));
        avaliacao.setCodProfessor(Integer.parseInt(form.get("professor")));
        avaliacao.setData(LocalDate.parse(form.get("data")));
        avaliacao.setPeso(decimal(form.get("peso")));
        avaliacao.setAltura(decimal(form.get("altura")));
        avaliacao.setPercentualGordura(decimal(form.get("gordura")));
        avaliacao.setObservacao(form.get("obs"));

        try {
            if (cod.isEmpty()) {
                avaliacaoService.inserir(avaliacao);
                Http.redirecionar(ex, "/avaliacoes?msg=" + Http.url("Avaliação cadastrada com sucesso!"));
            } else {
                avaliacaoService.atualizar(avaliacao);
                Http.redirecionar(ex, "/avaliacoes?msg=" + Http.url("Avaliação atualizada com sucesso!"));
            }
        } catch (SQLException e) {
            mostrar(ex, Map.of("erro", e.getMessage()), avaliacao);
        }
    }

    private void excluir(HttpExchange ex) throws Exception {
        Map<String, String> form = Http.lerFormulario(ex);
        try {
            avaliacaoService.excluir(Integer.parseInt(form.get("cod")));
            Http.redirecionar(ex, "/avaliacoes?msg=" + Http.url("Avaliação excluída com sucesso!"));
        } catch (SQLException e) {
            Http.redirecionar(ex, "/avaliacoes?erro=" + Http.url(e.getMessage()));
        }
    }

    private void mostrar(HttpExchange ex, Map<String, String> url, Avaliacao emEdicao) throws Exception {
        String busca = url.getOrDefault("busca", "");
        List<Avaliacao> avaliacoes = avaliacaoService.listar(busca);
        List<Aluno> alunos = alunoService.listar();
        List<Professor> professores = professorService.listar();
        boolean preenchido = emEdicao != null;
        boolean editando = preenchido && emEdicao.getCodAvaliacao() > 0;

        StringBuilder html = new StringBuilder();

        html.append("<div class='card'><h2>").append(editando ? "Editar avaliação" : "Nova avaliação").append("</h2>")
            .append("<form class='linha' method='post' action='/avaliacoes/salvar' accept-charset='UTF-8'>")
            .append("<input type='hidden' name='cod' value='").append(editando ? emEdicao.getCodAvaliacao() : "").append("'>")
            .append("<label>Aluno<select name='aluno' required><option value=''>Selecione...</option>");
        for (Aluno a : alunos) {
            html.append(opcao(a.getCodAluno(), a.getNome(), preenchido && emEdicao.getCodAluno() == a.getCodAluno()));
        }
        html.append("</select></label><label>Professor<select name='professor' required><option value=''>Selecione...</option>");
        for (Professor p : professores) {
            html.append(opcao(p.getCodProfessor(), p.getNome(), preenchido && emEdicao.getCodProfessor() == p.getCodProfessor()));
        }
        html.append("</select></label>")
            .append(campo("Data", "data", "date", preenchido ? emEdicao.getData() : LocalDate.now(), "required"))
            .append(campo("Peso (kg)", "peso", "number", preenchido ? emEdicao.getPeso() : "", "required step='0.01' min='0.01' max='999.99' style='width:90px'"))
            .append(campo("Altura (m)", "altura", "number", preenchido ? emEdicao.getAltura() : "", "required step='0.01' min='0.01' max='9.99' placeholder='1.75' style='width:90px'"))
            .append(campo("Gordura (%)", "gordura", "number", preenchido ? emEdicao.getPercentualGordura() : "", "required step='0.01' min='0' max='100' style='width:90px'"))
            .append(campo("Observação", "obs", "text", preenchido ? emEdicao.getObservacao() : "", "size='28'"))
            .append("<button type='submit'>").append(editando ? "Salvar alterações" : "Cadastrar").append("</button>");
        if (editando) {
            html.append("<a class='botao secundario' href='/avaliacoes'>Cancelar</a>");
        }
        html.append("</form></div>");

        html.append("<div class='card'>").append(Layout.tituloLista("Avaliações", busca, avaliacoes.size()).replace("cadastrados", "cadastradas").replace("encontrados", "encontradas"))
            .append(Layout.filtro("/avaliacoes", busca, "Buscar por aluno ou professor"))
            .append("<table><tr><th>Aluno</th><th>Professor</th><th>Data</th><th>Peso (kg)</th><th>Altura (m)</th>")
            .append("<th>Gordura (%)</th><th>IMC</th><th>Observação</th><th>Ações</th></tr>");
        for (Avaliacao av : avaliacoes) {
            html.append("<tr>")
                .append("<td>").append(esc(av.getNomeAluno())).append("</td>")
                .append("<td>").append(esc(av.getNomeProfessor())).append("</td>")
                .append("<td>").append(Formato.data(av.getData())).append("</td>")
                .append("<td>").append(Formato.numero(av.getPeso())).append("</td>")
                .append("<td>").append(Formato.numero(av.getAltura())).append("</td>")
                .append("<td>").append(Formato.numero(av.getPercentualGordura())).append("</td>")
                .append("<td><b>").append(Formato.numero(av.getImc())).append("</b></td>")
                .append("<td>").append(esc(av.getObservacao())).append("</td>")
                .append("<td><div class='acoes'>")
                .append("<a class='botao' href='/avaliacoes?editar=").append(av.getCodAvaliacao()).append("'>Editar</a>")
                .append("<form method='post' action='/avaliacoes/excluir' ")
                .append("onsubmit=\"return confirm('Excluir a avaliação de ").append(esc(av.getNomeAluno())).append("?')\">")
                .append("<input type='hidden' name='cod' value='").append(av.getCodAvaliacao()).append("'>")
                .append("<button class='perigo' type='submit'>Excluir</button></form>")
                .append("</div></td></tr>");
        }
        if (avaliacoes.isEmpty()) {
            html.append("<tr><td colspan='9' class='dica'>Nenhuma avaliação encontrada.</td></tr>");
        }
        html.append("</table></div>");

        Http.responderHtml(ex, 200, Layout.pagina("Avaliações", url, html.toString()));
    }

    private BigDecimal decimal(String texto) {
        return new BigDecimal(texto.replace(",", "."));
    }

    private String opcao(int valor, String texto, boolean selecionado) {
        return "<option value='" + valor + "'" + (selecionado ? " selected" : "") + ">" + esc(texto) + "</option>";
    }
}
