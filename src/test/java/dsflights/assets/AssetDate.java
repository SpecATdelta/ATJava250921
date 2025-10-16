package dsflights.assets;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

public class AssetDate {
    public static final List<LocalDate> AVAILABLE_DATES = Stream.iterate(LocalDate.now().plusDays(1), date -> date.plusDays(1))
            .limit(7)
            .toList();

    public static String getDateDayOfWeek(int dayOfWeek) {
        return AVAILABLE_DATES.stream()
                .filter(date -> date.getDayOfWeek().getValue() == dayOfWeek)
                .toList()
                .getFirst()
                .toString();
    }
}
