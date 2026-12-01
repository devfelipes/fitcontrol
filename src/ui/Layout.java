package ui;

import java.util.Map;

public class Layout {
    private static final String CSS = """
            * { box-sizing: border-box; }
            body { margin: 0; font-family: Segoe UI, Arial, sans-serif; background: #f4f6f8; color: #222; }
            header { background: #1f6f43; color: #fff; padding: 14px 32px; display: flex; align-items: center; gap: 32px; }
            header h1 { margin: 0; font-size: 22px; }
            nav a { color: #fff; text-decoration: none; margin-right: 18px; font-weight: 600; }
            nav a:hover { text-decoration: underline; }
            main { max-width: 1100px; margin: 24px auto; padding: 0 16px; }
            h2 { margin-top: 0; }
            .card { background: #fff; border-radius: 8px; padding: 20px; margin-bottom: 20px; box-shadow: 0 1px 3px rgba(0,0,0,.08); }
            table { width: 100%; border-collapse: collapse; }
            th, td { text-align: left; padding: 8px 10px; border-bottom: 1px solid #e3e6e9; }
            th { background: #eef2f0; }
            form.linha { display: flex; flex-wrap: wrap; gap: 12px; align-items: flex-end; }
            label { display: flex; flex-direction: column; font-size: 13px; font-weight: 600; gap: 4px; }
            input, select { padding: 7px 8px; border: 1px solid #c7ccd1; border-radius: 4px; font-size: 14px; }
            button, .botao { padding: 8px 14px; border: none; border-radius: 4px; background: #1f6f43; color: #fff;
                             cursor: pointer; font-size: 14px; text-decoration: none; display: inline-block; }
            button.perigo { background: #b3261e; }
            .botao.secundario { background: #6b7280; }
            button, .botao { line-height: 18px; font-family: inherit; }
            .acoes { display: flex; gap: 6px; align-items: center; }
            form.filtro { display: flex; gap: 8px; align-items: center; margin-bottom: 14px; }
            form.filtro input { flex: 0 1 360px; }
            .status { padding: 3px 10px; border-radius: 12px; font-size: 13px; font-weight: 600; }
            .status.ativa { background: #dff3e6; color: #1f6f43; }
            .status.inativa { background: #e5e7eb; color: #4b5563; }
            .acoes form { margin: 0; }
            .msg { padding: 10px 14px; border-radius: 6px; margin-bottom: 16px; }
            .msg.ok { background: #dff3e6; color: #1f6f43; }
            .msg.erro { background: #fde2e1; color: #8c1d18; }
            .dica { color: #666; font-size: 13px; }
            """;

    public static String pagina(String titulo, Map<String, String> url, String conteudo) {
        StringBuilder html = new StringBuilder();
        html.append("<!doctype html><html lang='pt-br'><head><meta charset='UTF-8'>")
            .append("<meta name='viewport' content='width=device-width, initial-scale=1'>")
            .append("<title>").append(Http.esc(titulo)).append(" - FitControl</title>")
            .append("<style>").append(CSS).append("</style></head><body>")
            .append("<header><h1>FitControl</h1><nav>")
            .append("<a href='/alunos'>Alunos</a>")
            .append("<a href='/professores'>Professores</a>")
            .append("<a href='/matriculas'>Matrículas</a>")
            .append("<a href='/treinos'>Treinos</a>")
            .append("<a href='/avaliacoes'>Avaliações</a>")
            .append("<a href='/relatorios'>Relatórios</a>")
            .append("</nav></header><main>");

        if (url.containsKey("msg")) {
            html.append("<div class='msg ok'>").append(Http.esc(url.get("msg"))).append("</div>");
        }
        if (url.containsKey("erro")) {
            html.append("<div class='msg erro'>").append(Http.esc(url.get("erro"))).append("</div>");
        }

        html.append(conteudo).append("</main></body></html>");
        return html.toString();
    }

    public static String filtro(String acao, String busca, String placeholder) {
        StringBuilder html = new StringBuilder();
        html.append("<form class='filtro' method='get' action='").append(acao).append("'>")
            .append("<input type='search' name='busca' value='").append(Http.esc(busca))
            .append("' placeholder='").append(Http.esc(placeholder)).append("'>")
            .append("<button type='submit'>Filtrar</button>");
        if (busca != null && !busca.isEmpty()) {
            html.append("<a class='botao secundario' href='").append(acao).append("'>Limpar</a>");
        }
        html.append("</form>");
        return html.toString();
    }

    public static String tituloLista(String nome, String busca, int quantidade) {
        boolean filtrando = busca != null && !busca.isEmpty();
        return "<h2>" + nome + (filtrando ? " encontrados (" : " cadastrados (") + quantidade + ")</h2>";
    }

    public static String campo(String rotulo, String nome, String tipo, Object valor, String extras) {
        return "<label>" + rotulo + "<input type='" + tipo + "' name='" + nome + "' value='"
                + Http.esc(valor) + "' " + extras + "></label>";
    }
}
