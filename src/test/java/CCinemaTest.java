import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.GregorianCalendar;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.*;

public class CCinemaTest {

    @BeforeAll
    static void beforeAll() {
        Configuration.baseUrl = "http://92.51.36.108:7777/sl.qa/cinema/index.php";
        Configuration.browser = "firefox";
    }

    @BeforeEach
    void setUp() {
        open("");
    }

    @AfterEach
    void tearDown() {
        closeWindow();
    }

    @ParameterizedTest
    @CsvFileSource(resources = "data.csv", numLinesToSkip = 1)
    void test00(String age, String days, String time, String film, String price) {
        if (age != null) $x("//input[@name='age']").setValue(age);
        if (days != null) $x("//input[@name='date']").setValue(plusDay(Integer.parseInt(days)));
        if (time != null) $x("//input[@name='session']").selectRadio(time);
        if (film != null) $x("//input[@name='film']").selectRadio(film);
        $x("//input[@type='submit']").click();
        $x("//div[contains(text(),'Стоимость билета')]").shouldHave(text(price));
    }

    String plusDay(int days) {
        String pattern = "yyyy-MM-dd";
        GregorianCalendar c = new GregorianCalendar();
        c.add(GregorianCalendar.DAY_OF_MONTH, days);
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        Date date = c.getTime();
        return sdf.format(date);
    }
}
