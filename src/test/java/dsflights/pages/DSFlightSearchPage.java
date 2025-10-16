package dsflights.pages;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$x;

public class DSFlightSearchPage {
    SelenideElement
            departureCity = $x("//select[@id='departureCity']"),
            arrivalCity = $x("//select[@id='arrivalCity']"),
            departureDate = $x("//input[@id='departureDate']"),
            findBtn = $x("//button[text()='Найти']"),
            searchMessage = $x("//div[@id='searchMessage']");

    public DSFlightSearchPage findFlight(String dep, String arr, String dt) {
        departureCity.selectOption(dep);
        arrivalCity.selectOption(arr);
        departureDate.setValue(dt);
        findBtn.click();
        return this;
    }

    public DSFlightSearchPage dateLess() {
        searchMessage.shouldHave(text("Пожалуйста, укажите дату вылета."));
        return this;
    }

    public DSFlightSearchPage datePass() {
        searchMessage.shouldHave(text("Невозможно осуществить поиск: выбранная дата уже прошла."));
        return this;
    }
}
