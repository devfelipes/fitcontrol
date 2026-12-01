package ui;

import com.sun.net.httpserver.HttpExchange;
import model.Aluno;
import service.AlunoService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static ui.Http.esc;

public class AlunoPagina extends Pagina {
    private final AlunoService alunoService;

    public AlunoPagina(AlunoService alunoService) {
        this.alunoService = alunoService;
    }

    @Override
    protected void tratar(HttpExchange ex) throws Exception {
        String caminho = ex.getRequestURI().getPath();

        if (isPost(ex) && caminho.equals("/alunos/salvar")) {
            salvar(ex);
        } else if (isPost(ex) && caminho.equals("/alunos/excluir")) {
            excluir(ex);
        } else {
            Map<String, String> url = Http.lerUrl(ex);
            Aluno emEdicao = null;
            if (url.containsKey("editar")) {
                emEdicao = alunoService.buscar(Integer.parseInt(url.get("editar")));
            }
            mostrar(ex, url, emEdicao);
        }
    }

    private void salvar(HttpExchange ex) throws Exception {
        Map<String, String> form = Http.lerFormulario(ex);

        Aluno aluno = new Aluno();
        String cod = form.getOrDefault("cod", "");
        if (!cod.isEmpty()) {
            aluno.setCodAluno(Integer.parseInt(cod));
        }
        aluno.setNome(form.get("nome"));
        aluno.setCpf(form.get("cpf"));
        aluno.setDataNascimento(LocalDate.parse(form.get("nascimento")));
        aluno.setTelefone(form.get("telefone"));
        aluno.setEmail(form.get("email"));

        try {
            if (cod.isEmpty()) {
                alunoService.inserir(aluno);
                Http.redirecionar(ex, "/alunos?msg=" + Http.url("Aluno cadastrado com sucesso!"));
            } else {
                alunoService.atualizar(aluno);
                Http.redirecionar(ex, "/alunos?msg=" + Http.url("Aluno atualizado com sucesso!"));
            }
        } catch (SQLException e) {
            mostrar(ex, Map.of("erro", e.getMessage()), aluno);
        }
    }

    private void excluir(HttpExchange ex) throws Exception {
        Map<String, String> form = Http.lerFormulario(ex);
        try {
            alunoService.excluir(Integer.parseInt(form.get("cod")));
            Http.redirecionar(ex, "/alunos?msg=" + Http.url("Aluno excluído com sucesso!"));
        } catch (SQLException e) {
            Http.redirecionar(ex, "/alunos?erro=" + Http.url(e.getMessage()));
        }
    }

    private void mostrar(HttpExchange ex, Map<String, String> url, Aluno emEdicao) throws Exception {
        String busca = url.getOrDefault("busca", "");
        List<Aluno> alunos = alunoService.listar(busca);
        boolean editando = emEdicao != null && emEdicao.getCodAluno() > 0;

        StringBuilder html = new StringBuilder();

        html.append("<div class='card'><h2>").append(editando ? "Editar aluno" : "Novo aluno").append("</h2>")
            .append("<form class='linha' method='post' action='/alunos/salvar' accept-charset='UTF-8'>")
            .append("<input type='hidden' name='cod' value='").append(editando ? emEdicao.getCodAluno() : "").append("'>")
            .append(campo("Nome", "nome", "text", emEdicao == null ? "" : emEdicao.getNome(), "required maxlength='100' size='28'"))
            .append(campo("CPF", "cpf", "text", emEdicao == null ? "" : emEdicao.getCpf(), "maxlength='14' placeholder='000.000.000-00' size='14'"))
            .append(campo("Nascimento", "nascimento", "date",
                    emEdicao == null || emEdicao.getDataNascimento() == null ? "" : emEdicao.getDataNascimento().toString(), "required"))
            .append(campo("Telefone", "telefone", "text", emEdicao == null ? "" : emEdicao.getTelefone(), "required maxlength='20' size='15'"))
            .append(campo("E-mail", "email", "email", emEdicao == null ? "" : emEdicao.getEmail(), "required maxlength='100' size='24'"))
            .append("<button type='submit'>").append(editando ? "Salvar alterações" : "Cadastrar").append("</button>");
        if (editando) {
            html.append("<a class='botao secundario' href='/alunos'>Cancelar</a>");
        }
        html.append("</form></div>");

        html.append("<div class='card'>").append(Layout.tituloLista("Alunos", busca, alunos.size()))
            .append(Layout.filtro("/alunos", busca, "Buscar por nome, CPF ou e-mail"))
            .append("<table><tr><th>Cód.</th><th>Nome</th><th>CPF</th><th>Nascimento</th>")
            .append("<th>Telefone</th><th>E-mail</th><th>Ações</th></tr>");
        for (Aluno a : alunos) {
            html.append("<tr>")
                .append("<td>").append(a.getCodAluno()).append("</td>")
                .append("<td>").append(esc(a.getNome())).append("</td>")
                .append("<td>").append(esc(a.getCpf())).append("</td>")
                .append("<td>").append(Formato.data(a.getDataNascimento())).append("</td>")
                .append("<td>").append(esc(a.getTelefone())).append("</td>")
                .append("<td>").append(esc(a.getEmail())).append("</td>")
                .append("<td><div class='acoes'>")
                .append("<a class='botao' href='/alunos?editar=").append(a.getCodAluno()).append("'>Editar</a>")
                .append("<form method='post' action='/alunos/excluir' ")
                .append("onsubmit=\"return confirm('Excluir o aluno ").append(esc(a.getNome())).append("?')\">")
                .append("<input type='hidden' name='cod' value='").append(a.getCodAluno()).append("'>")
                .append("<button class='perigo' type='submit'>Excluir</button></form>")
                .append("</div></td></tr>");
        }
        html.append("</table></div>");

        Http.responderHtml(ex, 200, Layout.pagina("Alunos", url, html.toString()));
    }

    private String campo(String rotulo, String nome, String tipo, String valor, String extras) {
        return "<label>" + rotulo + "<input type='" + tipo + "' name='" + nome + "' value='" + esc(valor) + "' " + extras + "></label>";
    }
}
