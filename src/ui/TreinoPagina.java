package ui;

import com.sun.net.httpserver.HttpExchange;
import model.Aluno;
import model.Exercicio;
import model.ItemTreino;
import model.Professor;
import model.Treino;
import service.AlunoService;
import service.ExercicioService;
import service.ProfessorService;
import service.TreinoService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static ui.Http.esc;
import static ui.Layout.campo;

public class TreinoPagina extends Pagina {
    private final TreinoService treinoService;
    private final AlunoService alunoService;
    private final ProfessorService professorService;
    private final ExercicioService exercicioService;

    public TreinoPagina(TreinoService treinoService, AlunoService alunoService,
                        ProfessorService professorService, ExercicioService exercicioService) {
        this.treinoService = treinoService;
        this.alunoService = alunoService;
        this.professorService = professorService;
        this.exercicioService = exercicioService;
    }

    @Override
    protected void tratar(HttpExchange ex) throws Exception {
        String caminho = ex.getRequestURI().getPath();

        if (isPost(ex)) {
            switch (caminho) {
                case "/treinos/salvar" -> salvar(ex);
                case "/treinos/excluir" -> excluir(ex);
                case "/treinos/item/adicionar" -> adicionarItem(ex);
                case "/treinos/item/remover" -> removerItem(ex);
                default -> Http.redirecionar(ex, "/treinos");
            }
            return;
        }

        Map<String, String> url = Http.lerUrl(ex);
        if (caminho.equals("/treinos/ficha")) {
            mostrarFicha(ex, url);
            return;
        }

        Treino emEdicao = null;
        if (url.containsKey("editar")) {
            emEdicao = treinoService.buscar(Integer.parseInt(url.get("editar")));
        }
        mostrarLista(ex, url, emEdicao);
    }

    private void salvar(HttpExchange ex) throws Exception {
        Map<String, String> form = Http.lerFormulario(ex);

        Treino treino = new Treino();
        String cod = form.getOrDefault("cod", "");
        treino.setCodAluno(Integer.parseInt(form.get("aluno")));
        treino.setCodProfessor(Integer.parseInt(form.get("professor")));
        treino.setNome(form.get("nome"));
        treino.setObjetivo(form.get("objetivo"));
        treino.setDataCriacao(LocalDate.parse(form.get("data")));

        try {
            if (cod.isEmpty()) {
                int novo = treinoService.inserir(treino);
                Http.redirecionar(ex, "/treinos/ficha?id=" + novo + "&msg="
                        + Http.url("Treino criado! Agora adicione os exercícios."));
            } else {
                treino.setCodTreino(Integer.parseInt(cod));
                treinoService.atualizar(treino);
                Http.redirecionar(ex, "/treinos?msg=" + Http.url("Treino atualizado com sucesso!"));
            }
        } catch (SQLException e) {
            Http.redirecionar(ex, "/treinos?erro=" + Http.url(e.getMessage()));
        }
    }

    private void excluir(HttpExchange ex) throws Exception {
        Map<String, String> form = Http.lerFormulario(ex);
        try {
            treinoService.excluir(Integer.parseInt(form.get("cod")));
            Http.redirecionar(ex, "/treinos?msg=" + Http.url("Treino excluído com sucesso!"));
        } catch (SQLException e) {
            Http.redirecionar(ex, "/treinos?erro=" + Http.url(e.getMessage()));
        }
    }

    private void mostrarLista(HttpExchange ex, Map<String, String> url, Treino emEdicao) throws Exception {
        String busca = url.getOrDefault("busca", "");
        List<Treino> treinos = treinoService.listar(busca);
        List<Aluno> alunos = alunoService.listar();
        List<Professor> professores = professorService.listar();
        boolean editando = emEdicao != null;

        StringBuilder html = new StringBuilder();

        html.append("<div class='card'><h2>").append(editando ? "Editar treino" : "Novo treino").append("</h2>")
            .append("<form class='linha' method='post' action='/treinos/salvar' accept-charset='UTF-8'>")
            .append("<input type='hidden' name='cod' value='").append(editando ? emEdicao.getCodTreino() : "").append("'>")
            .append("<label>Aluno<select name='aluno' required><option value=''>Selecione...</option>");
        for (Aluno a : alunos) {
            html.append(opcao(a.getCodAluno(), a.getNome(), editando && emEdicao.getCodAluno() == a.getCodAluno()));
        }
        html.append("</select></label><label>Professor<select name='professor' required><option value=''>Selecione...</option>");
        for (Professor p : professores) {
            html.append(opcao(p.getCodProfessor(), p.getNome(), editando && emEdicao.getCodProfessor() == p.getCodProfessor()));
        }
        html.append("</select></label>")
            .append(campo("Nome do treino", "nome", "text", editando ? emEdicao.getNome() : "", "required maxlength='100' placeholder='Treino A - Superiores' size='22'"))
            .append(campo("Objetivo", "objetivo", "text", editando ? emEdicao.getObjetivo() : "", "maxlength='50' placeholder='Hipertrofia' size='14'"))
            .append(campo("Data", "data", "date", editando ? emEdicao.getDataCriacao() : LocalDate.now(), "required"))
            .append("<button type='submit'>").append(editando ? "Salvar alterações" : "Criar treino").append("</button>");
        if (editando) {
            html.append("<a class='botao secundario' href='/treinos'>Cancelar</a>");
        }
        html.append("</form></div>");

        html.append("<div class='card'>").append(Layout.tituloLista("Treinos", busca, treinos.size()))
            .append(Layout.filtro("/treinos", busca, "Buscar por aluno, professor, treino ou objetivo"))
            .append("<table><tr><th>Aluno</th><th>Treino</th><th>Objetivo</th><th>Professor</th>")
            .append("<th>Data</th><th>Exercícios</th><th>Ações</th></tr>");
        for (Treino t : treinos) {
            html.append("<tr>")
                .append("<td>").append(esc(t.getNomeAluno())).append("</td>")
                .append("<td>").append(esc(t.getNome())).append("</td>")
                .append("<td>").append(esc(t.getObjetivo())).append("</td>")
                .append("<td>").append(esc(t.getNomeProfessor())).append("</td>")
                .append("<td>").append(Formato.data(t.getDataCriacao())).append("</td>")
                .append("<td>").append(t.getQtdExercicios()).append("</td>")
                .append("<td><div class='acoes'>")
                .append("<a class='botao' href='/treinos/ficha?id=").append(t.getCodTreino()).append("'>Exercícios</a>")
                .append("<a class='botao secundario' href='/treinos?editar=").append(t.getCodTreino()).append("'>Editar</a>")
                .append("<form method='post' action='/treinos/excluir' ")
                .append("onsubmit=\"return confirm('Excluir o treino ").append(esc(t.getNome())).append(" e todos os exercícios dele?')\">")
                .append("<input type='hidden' name='cod' value='").append(t.getCodTreino()).append("'>")
                .append("<button class='perigo' type='submit'>Excluir</button></form>")
                .append("</div></td></tr>");
        }
        if (treinos.isEmpty()) {
            html.append("<tr><td colspan='7' class='dica'>Nenhum treino encontrado.</td></tr>");
        }
        html.append("</table></div>");

        Http.responderHtml(ex, 200, Layout.pagina("Treinos", url, html.toString()));
    }

    private void adicionarItem(HttpExchange ex) throws Exception {
        Map<String, String> form = Http.lerFormulario(ex);
        int codTreino = Integer.parseInt(form.get("treino"));

        ItemTreino item = new ItemTreino();
        item.setCodTreino(codTreino);
        item.setCodExercicio(Integer.parseInt(form.get("exercicio")));
        item.setSeries(Integer.parseInt(form.get("series")));
        item.setRepeticoes(Integer.parseInt(form.get("repeticoes")));
        item.setCarga(new BigDecimal(form.get("carga").replace(",", ".")));
        item.setOrdem(Integer.parseInt(form.get("ordem")));

        try {
            treinoService.adicionarItem(item);
            Http.redirecionar(ex, "/treinos/ficha?id=" + codTreino + "&msg=" + Http.url("Exercício adicionado!"));
        } catch (SQLException e) {
            Http.redirecionar(ex, "/treinos/ficha?id=" + codTreino + "&erro=" + Http.url(e.getMessage()));
        }
    }

    private void removerItem(HttpExchange ex) throws Exception {
        Map<String, String> form = Http.lerFormulario(ex);
        int codTreino = Integer.parseInt(form.get("treino"));
        treinoService.removerItem(codTreino, Integer.parseInt(form.get("exercicio")));
        Http.redirecionar(ex, "/treinos/ficha?id=" + codTreino + "&msg=" + Http.url("Exercício removido do treino."));
    }

    private void mostrarFicha(HttpExchange ex, Map<String, String> url) throws Exception {
        Treino treino = treinoService.buscar(Integer.parseInt(url.getOrDefault("id", "0")));
        if (treino == null) {
            Http.redirecionar(ex, "/treinos?erro=" + Http.url("Treino não encontrado."));
            return;
        }
        List<ItemTreino> itens = treinoService.listarItens(treino.getCodTreino());
        List<Exercicio> exercicios = exercicioService.listar();

        StringBuilder html = new StringBuilder();

        html.append("<div class='card'><h2>").append(esc(treino.getNome())).append("</h2>")
            .append("<p><b>Aluno:</b> ").append(esc(treino.getNomeAluno()))
            .append(" &nbsp; <b>Professor:</b> ").append(esc(treino.getNomeProfessor()))
            .append(" &nbsp; <b>Objetivo:</b> ").append(esc(treino.getObjetivo()))
            .append(" &nbsp; <b>Criado em:</b> ").append(Formato.data(treino.getDataCriacao())).append("</p>")
            .append("<a class='botao secundario' href='/treinos'>Voltar para treinos</a></div>");

        html.append("<div class='card'><h2>Adicionar exercício</h2>")
            .append("<form class='linha' method='post' action='/treinos/item/adicionar'>")
            .append("<input type='hidden' name='treino' value='").append(treino.getCodTreino()).append("'>")
            .append("<label>Exercício<select name='exercicio' required><option value=''>Selecione...</option>");
        String grupoAtual = null;
        for (Exercicio e : exercicios) {
            if (!e.getGrupoMuscular().equals(grupoAtual)) {
                if (grupoAtual != null) {
                    html.append("</optgroup>");
                }
                grupoAtual = e.getGrupoMuscular();
                html.append("<optgroup label='").append(esc(grupoAtual)).append("'>");
            }
            html.append(opcao(e.getCodExercicio(), e.getNome(), false));
        }
        if (grupoAtual != null) {
            html.append("</optgroup>");
        }
        html.append("</select></label>")
            .append(campo("Séries", "series", "number", 3, "required min='1' style='width:80px'"))
            .append(campo("Repetições", "repeticoes", "number", 12, "required min='1' style='width:90px'"))
            .append(campo("Carga (kg)", "carga", "number", 0, "required min='0' step='0.5' style='width:90px'"))
            .append(campo("Ordem", "ordem", "number", itens.size() + 1, "required min='1' style='width:80px'"))
            .append("<button type='submit'>Adicionar</button></form></div>");

        html.append("<div class='card'><h2>Ficha de exercícios (").append(itens.size()).append(")</h2>")
            .append("<table><tr><th>Ordem</th><th>Exercício</th><th>Grupo muscular</th><th>Séries</th>")
            .append("<th>Repetições</th><th>Carga (kg)</th><th>Ações</th></tr>");
        for (ItemTreino i : itens) {
            html.append("<tr>")
                .append("<td>").append(i.getOrdem()).append("</td>")
                .append("<td>").append(esc(i.getNomeExercicio())).append("</td>")
                .append("<td>").append(esc(i.getGrupoMuscular())).append("</td>")
                .append("<td>").append(i.getSeries()).append("</td>")
                .append("<td>").append(i.getRepeticoes()).append("</td>")
                .append("<td>").append(Formato.numero(i.getCarga())).append("</td>")
                .append("<td><form method='post' action='/treinos/item/remover' style='margin:0'>")
                .append("<input type='hidden' name='treino' value='").append(treino.getCodTreino()).append("'>")
                .append("<input type='hidden' name='exercicio' value='").append(i.getCodExercicio()).append("'>")
                .append("<button class='perigo' type='submit'>Remover</button></form></td></tr>");
        }
        if (itens.isEmpty()) {
            html.append("<tr><td colspan='7' class='dica'>Nenhum exercício neste treino ainda.</td></tr>");
        }
        html.append("</table></div>");

        Http.responderHtml(ex, 200, Layout.pagina("Ficha de treino", url, html.toString()));
    }

    private String opcao(int valor, String texto, boolean selecionado) {
        return "<option value='" + valor + "'" + (selecionado ? " selected" : "") + ">" + esc(texto) + "</option>";
    }
}
