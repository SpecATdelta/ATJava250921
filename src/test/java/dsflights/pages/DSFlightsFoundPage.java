package dsflights.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.stream.IntStream;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$x;

public class DSFlightsFoundPage {
    SelenideElement flightsTable = $x("//table[@id='flightsTable']"),
            flightsContainer = $x("//tbody[@id='flightsContainer']"),
            btnReg = $x("//button[text()='Зарегистрироваться']"),
            flightsCount = $x("//div[@id='flightsCount']"),
            sortField = $x("//select[@id='sortField']"),
            sortDirection = $x("//select[@id='sortDirection']"),
            newSearch = $x("//button[text()='Новый поиск']");

    public DSFlightsFoundPage verifySuccessfullFound() {
        flightsContainer.shouldBe(visible);
        return this;
    }

    public DSFlightsFoundPage verifyFlightFound() {
        btnReg.shouldBe(visible);
        flightsCount.shouldNotHave(text("Найдено рейсов: 0"));
        return this;
    }

    public DSFlightsFoundPage verifyUnSuccessFound() {
        flightsCount.shouldHave(text("Найдено рейсов: 0"));
        return this;
    }

    public DSFlightsFoundPage countSuccessFound() {
        assert (!flightsContainer.$$x("tr").isEmpty());
        return this;
    }

    private ArrayList<String> dateTimeFound() {
        countSuccessFound();
        ArrayList<String> timeSort = new ArrayList<>();
        flightsContainer.$$x("tr").forEach(tr -> {
            StringBuilder res = new StringBuilder();
            ElementsCollection tds = tr.$$x("td");
            IntStream.range(0, tds.size())
                    .forEach(i -> {
                        if (i == 3 || i == 4) { //date, time
                            res.append(tds.get(i).text()).append(" ");
                        }
                    });
            timeSort.add(res.toString().trim());
        });
        return timeSort;
    }

    private ArrayList<String> priceFound() {
        countSuccessFound();
        ArrayList<String> priceSort = new ArrayList<>();
        flightsContainer.$$x("tr").forEach(tr -> {
            StringBuilder res = new StringBuilder();
            ElementsCollection tds = tr.$$x("td");
            IntStream.range(0, tds.size())
                    .forEach(i -> {
                        if (i == 5) { //date, time
                            res.append(tds.get(i).text());
                        }
                    });
            priceSort.add(res.toString().trim());
        });
        return priceSort;
    }

    public DSFlightsFoundPage sortTimeFound() {
        sortField.selectOption("Времени вылета");
        sortDirection.selectOption("По возрастанию");
        ArrayList<String> timeSort = dateTimeFound();
        ArrayList<String> resClone = (ArrayList<String>) timeSort.clone();
        Collections.sort(resClone);
        assert resClone.equals(timeSort);

        sortField.selectOption("Времени вылета");
        sortDirection.selectOption("По убыванию");
        timeSort = dateTimeFound();
        resClone = (ArrayList<String>) timeSort.clone();
        resClone.sort(Collections.reverseOrder());
        assert resClone.equals(timeSort);
        return this;
    }

    public DSFlightsFoundPage sortPriceFound() {
        sortField.selectOption("Цене");
        sortDirection.selectOption("По возрастанию");
        ArrayList<String> priceSort = priceFound();
        ArrayList<String> resClone = (ArrayList<String>) priceSort.clone();
        Collections.sort(resClone);
        assert resClone.equals(priceSort);

        sortField.selectOption("Цене");
        sortDirection.selectOption("По убыванию");
        priceSort = priceFound();
        resClone = (ArrayList<String>) priceSort.clone();
        resClone.sort(Collections.reverseOrder());
        assert resClone.equals(priceSort);
        return this;
    }

    public DSFlightsFoundPage newSearchBtn() {
        newSearch.click();
        flightsTable.shouldNotBe(visible);
        return this;
    }

    public DSFlightsFoundPage regBtnClick() {
        verifyFlightFound();
        btnReg.click();
        $x("//div[@id='registrationForm']").shouldBe(visible);
        return this;
    }
}
