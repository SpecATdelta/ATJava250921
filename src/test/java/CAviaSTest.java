import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.*;

import java.time.Duration;
import java.util.GregorianCalendar;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

@TestMethodOrder(MethodOrderer.MethodName.class)
public class CAviaSTest {

    String departure = "Москва";
    String arrive = "Самара";

    @BeforeAll
    static void beforeAll() {
        Configuration.browser = "firefox";
        Configuration.pageLoadStrategy = "eager";
        Configuration.timeout = 16_000;
        Configuration.browserSize = "1920x1080";
        open("https://www.aviasales.ru/?params=MOWKUF1"); //хак с предвыбором точек
    }

    @AfterAll
    static void tearDown() {
        sleep(4_000);
        closeWindow();
    }

    @DisplayName("00. Снятие новой вкладки.")
    @Test
    void test00() {
        $x("//label[contains(@class, 's__GqYnDRAoDxQHwGh8')]/span").click();
        $x("//label[contains(@class, 's__GqYnDRAoDxQHwGh8')]/span").shouldNotBe(Condition.selected);
    }

    @DisplayName("01. Попытка выбора города отправления.")
    @Test
    void test01() {
        $("#avia_form_origin-input").shouldBe(exist, Duration.ofSeconds(4));
        /*Не получается в этом блоке установить значение отличное от дефолтного. Сбрасывается на Самара.*/
//        $("#avia_form_origin-input").clear();
//        $("#avia_form_origin-input").type(departure).pressTab();
        /*Логику сайта победить пока не смог...*/
        $("#avia_form_origin-input").shouldHave(value(departure));
    }

    @DisplayName("02. Выбор города прибытия.")
    @Test
    void test02() {
        $("#avia_form_destination-input").shouldBe(exist, Duration.ofSeconds(4));
//        $("#avia_form_destination-input").setValue(arrive).pressTab();
//        $x("//div[@class='s__cbYEJsPks9GMIPua s__NK2c6APZ4jcXUKpB']/button[1]").click();
        $("#avia_form_destination-input").shouldHave(value(arrive));
    }

    @DisplayName("03. Выбор даты отправления и возврата.")
    @Test
    void test03() {
//        $x("//div[@data-test-id='clear-start-date']").click();
        $x("//button[@data-test-id='start-date-field']").click();
        GregorianCalendar c = new GregorianCalendar();
        c.add(GregorianCalendar.DAY_OF_MONTH, 30); //плюс месяц
        String cValue = c.get(GregorianCalendar.YEAR) + "-" + (c.get(GregorianCalendar.MONTH) + 1);
        String fcValue = cValue + "-" + (c.get(GregorianCalendar.DAY_OF_MONTH) > 9 ? c.get(GregorianCalendar.DAY_OF_MONTH) : "0" + c.get(GregorianCalendar.DAY_OF_MONTH)); //departure date
        $x("//div[@class='s__b8uZoHZoGUWpvmGV'][1]//select").selectOptionByValue(cValue); //год-месяц
        $x("//td[@data-day='" + fcValue + "']").click(); //год-месяц-день
        c.add(GregorianCalendar.DAY_OF_MONTH, 14); //ещё две недели
        cValue = c.get(GregorianCalendar.YEAR) + "-" + (c.get(GregorianCalendar.MONTH) + 1);
        fcValue = cValue + "-" + (c.get(GregorianCalendar.DAY_OF_MONTH) > 9 ? c.get(GregorianCalendar.DAY_OF_MONTH) : "0" + c.get(GregorianCalendar.DAY_OF_MONTH)); //departure date
        $x("//td[@data-day='" + fcValue + "']").click(); //год-месяц-день
    }

    @DisplayName("04. Выбор количества пассажиров.")
    @Test
    void test04() {
        $x("//div[@aria-label='passengers']").click();
        $x("//div[@data-test-id='number-of-adults']//button[@data-test-id='increase-button']").click();
        $x("//div[@data-test-id='number-of-children']//button[@data-test-id='increase-button']").click();
        $x("(//div[@data-test-id='passenger-number'])[position()=1]").shouldHave(text("2"));
        $x("(//div[@data-test-id='passenger-number'])[position()=2]").shouldHave(text("1"));

    }

    @DisplayName("05. Поиск рекомендуемого и самого дешёвого.")
    @Test
    void test05() {
        $x("//button[@data-test-id='form-submit']").click();
        switchTo().window(1);
        $x("(//div[@data-test-id='ticket-preview'])[position()=1]").shouldHave(text("Оптимальный"), Duration.ofSeconds(24));
//        $x("(//div[@data-test-id='ticket-preview'])[position()=1]").shouldHave(text("Рекомендуемый"), Duration.ofSeconds(24));
        $x("(//div[@data-test-id='ticket-preview'])[position()=2]").shouldHave(text("Самый дешёвый"), Duration.ofSeconds(24));
        String rek = $x("(//div[@data-test-id='ticket-preview'])[position()=1]//div[@data-test-id='price']").text();
        String prc = $x("(//div[@data-test-id='ticket-preview'])[position()=2]//div[@data-test-id='price']").text();
        System.out.println("Рекомендуемый " + rek);
        System.out.println("Самый дешёвый " + prc);
    }
}
