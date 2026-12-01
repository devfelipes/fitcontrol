package ui;

import com.sun.net.httpserver.HttpExchange;
import model.Professor;
import service.ProfessorService;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import static ui.Http.esc;
import static ui.Layout.campo;

public class ProfessorPagina extends Pagina {
    private final ProfessorService professorService;

    public ProfessorPagina(ProfessorService professorService) {
        this.professorService = professorService;
    }

    @Override
    protected void tratar(HttpExchange ex) throws Exception {
        String caminho = ex.getRequestURI().getPath();

        if (isPost(ex) && caminho.equals("/professores/salvar")) {
            salvar(ex);
        } else if (isPost(ex) && caminho.equals("/professores/excluir")) {
            excluir(ex);
        } else {
            Map<String, String> url = Http.lerUrl(ex);
            Professor emEdicao = null;
            if (url.containsKey("editar")) {
                emEdicao = professorService.buscar(Integer.parseInt(url.get("editar")));
            }
            mostrar(ex, url, emEdicao);
        }
    }

    private void salvar(HttpExchange ex) throws Exception {
        Map<String, String> form = Http.lerFormulario(ex);

        Professor professor = new Professor();
        String cod = form.getOrDefault("cod", "");
        if (!cod.isEmpty()) {
            professor.setCodProfessor(Integer.parseInt(cod));
        }
        professor.setNome(form.get("nome"));
        professor.setCpf(form.get("cpf"));
        professor.setTelefone(form.get("telefone"));

        try {
            if (cod.isEmpty()) {
                professorService.inserir(professor);
                Http.redirecionar(ex, "/professores?msg=" + Http.url("Professor cadastrado com sucesso!"));
            } else {
                professorService.atualizar(professor);
                Http.redirecionar(ex, "/professores?msg=" + Http.url("Professor atualizado com sucesso!"));
            }
        } catch (SQLException e) {
            mostrar(ex, Map.of("erro", e.getMessage()), professor);
        }
    }

    private void excluir(HttpExchange ex) throws Exception {
        Map<String, String> form = Http.lerFormulario(ex);
        try {
            professorService.excluir(Integer.parseInt(form.get("cod")));
            Http.redirecionar(ex, "/professores?msg=" + Http.url("Professor excluído com sucesso!"));
        } catch (SQLException e) {
            Http.redirecionar(ex, "/professores?erro=" + Http.url(e.getMessage()));
        }
    }

    private void mostrar(HttpExchange ex, Map<String, String> url, Professor emEdicao) throws Exception {
        String busca = url.getOrDefault("busca", "");
        List<Professor> professores = professorService.listar(busca);
        boolean editando = emEdicao != null && emEdicao.getCodProfessor() > 0;

        StringBuilder html = new StringBuilder();

        html.append("<div class='card'><h2>").append(editando ? "Editar professor" : "Novo professor").append("</h2>")
            .append("<form class='linha' method='post' action='/professores/salvar' accept-charset='UTF-8'>")
            .append("<input type='hidden' name='cod' value='").append(editando ? emEdicao.getCodProfessor() : "").append("'>")
            .append(campo("Nome", "nome", "text", emEdicao == null ? "" : emEdicao.getNome(), "required maxlength='100' size='30'"))
            .append(campo("CPF", "cpf", "text", emEdicao == null ? "" : emEdicao.getCpf(), "maxlength='14' placeholder='000.000.000-00' size='14'"))
            .append(campo("Telefone", "telefone", "text", emEdicao == null ? "" : emEdicao.getTelefone(), "required maxlength='20' size='15'"))
            .append("<button type='submit'>").append(editando ? "Salvar alterações" : "Cadastrar").append("</button>");
        if (editando) {
            html.append("<a class='botao secundario' href='/professores'>Cancelar</a>");
        }
        html.append("</form></div>");

        html.append("<div class='card'>").append(Layout.tituloLista("Professores", busca, professores.size()))
            .append(Layout.filtro("/professores", busca, "Buscar por nome, CPF ou telefone"))
            .append("<table><tr><th>Cód.</th><th>Nome</th><th>CPF</th><th>Telefone</th><th>Ações</th></tr>");
        for (Professor p : professores) {
            html.append("<tr>")
                .append("<td>").append(p.getCodProfessor()).append("</td>")
                .append("<td>").append(esc(p.getNome())).append("</td>")
                .append("<td>").append(esc(p.getCpf())).append("</td>")
                .append("<td>").append(esc(p.getTelefone())).append("</td>")
                .append("<td><div class='acoes'>")
                .append("<a class='botao' href='/professores?editar=").append(p.getCodProfessor()).append("'>Editar</a>")
                .append("<form method='post' action='/professores/excluir' ")
                .append("onsubmit=\"return confirm('Excluir o professor ").append(esc(p.getNome())).append("?')\">")
                .append("<input type='hidden' name='cod' value='").append(p.getCodProfessor()).append("'>")
                .append("<button class='perigo' type='submit'>Excluir</button></form>")
                .append("</div></td></tr>");
        }
        html.append("</table></div>");

        Http.responderHtml(ex, 200, Layout.pagina("Professores", url, html.toString()));
    }
}
