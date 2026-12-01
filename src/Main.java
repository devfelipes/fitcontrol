import conectaBD.ConectaPostgres;
import ui.Servidor;

import java.awt.Desktop;
import java.net.URI;

public class Main {
    private static final String URL     = "jdbc:postgresql://localhost:5432/fitcontrol";
    private static final String USUARIO = "postgres";
    private static final String SENHA   = "admin";

    private static final int PORTA = 8080;

    public static void main(String[] args) throws Exception {
        ConectaPostgres banco = new ConectaPostgres();
        banco.Conectar(URL, USUARIO, SENHA);

        if (banco.getConexao() == null) {
            System.out.println("Não foi possível conectar ao banco.");
            return;
        }

        Servidor servidor = new Servidor(banco, PORTA);
        servidor.iniciar();

        String endereco = "http://localhost:" + PORTA;
        System.out.println("FitControl rodando em " + endereco);

        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            Desktop.getDesktop().browse(new URI(endereco));
        }

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            servidor.parar();
            banco.Desconectar();
        }));
    }
}
