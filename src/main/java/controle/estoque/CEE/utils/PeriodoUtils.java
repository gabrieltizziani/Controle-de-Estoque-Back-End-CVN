package controle.estoque.CEE.utils;

import java.time.LocalDate;

public class PeriodoUtils {
    public static LocalDate getInicioMes() {
        return LocalDate.now().withDayOfMonth(1);
    }

    public static LocalDate getFimMes() {
        return LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth());
    }

    public static LocalDate getInicioAno() {
        return LocalDate.now().withDayOfYear(1);
    }

    public static LocalDate getFimAno() {
        return LocalDate.now().withDayOfYear(LocalDate.now().lengthOfYear());
    }
}
