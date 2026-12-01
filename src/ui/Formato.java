package ui;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Formato {
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Locale BRASIL = Locale.forLanguageTag("pt-BR");

    public static String data(LocalDate d) {
        return d == null ? "" : d.format(DATA);
    }

    public static String dinheiro(BigDecimal valor) {
        return valor == null ? "" : NumberFormat.getCurrencyInstance(BRASIL).format(valor);
    }

    public static String numero(BigDecimal valor) {
        if (valor == null) {
            return "";
        }
        NumberFormat nf = NumberFormat.getNumberInstance(BRASIL);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return nf.format(valor);
    }
}
