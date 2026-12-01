package ui;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;

public abstract class Pagina implements HttpHandler {
    protected abstract void tratar(HttpExchange ex) throws Exception;

    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            tratar(ex);
        } catch (Exception e) {
            e.printStackTrace();
            String html = Layout.pagina("Erro", java.util.Map.of(),
                    "<div class='msg erro'>" + Http.esc(e.getMessage()) + "</div>"
                    + "<a class='botao' href='javascript:history.back()'>Voltar</a>");
            Http.responderHtml(ex, 500, html);
        }
    }

    protected boolean isPost(HttpExchange ex) {
        return "POST".equalsIgnoreCase(ex.getRequestMethod());
    }
}
