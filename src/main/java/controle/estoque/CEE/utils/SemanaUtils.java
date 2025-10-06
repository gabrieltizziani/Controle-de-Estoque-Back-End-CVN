package controle.estoque.CEE.utils;

import java.time.DayOfWeek;
import java.time.LocalDate;

public class SemanaUtils {

    public static LocalDate getInicioSemana() {
        return LocalDate.now().with(DayOfWeek.MONDAY);
    }

    public static LocalDate getFimSemana() {
        return LocalDate.now().with(DayOfWeek.SUNDAY);
    }
}
