package dsflights.pages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import dsflights.assets.AssetUser;
import org.openqa.selenium.Alert;

import java.util.ArrayList;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.switchTo;

public class DSFlightsRegPage {
    static ArrayList<AssetUser> credentials;
    AssetUser aUser;

    SelenideElement passengerName = $x("//input[@id='passengerName']"),
            passportNumber = $x("//input[@id='passportNumber']"),
            email = $x("//input[@id='email']"),
            phone = $x("//input[@id='phone']"),
            completeReg = $x("//button[text()='Завершить регистрацию']"),
            registrationMessage = $x("//div[@id='registrationMessage']"),
            backReg = $x("//button[text()='Вернуться к найденным рейсам']");

    public DSFlightsRegPage(ArrayList<AssetUser> credentials, int user) {
        DSFlightsRegPage.credentials = credentials;
        aUser = credentials.get(user);
    }

    public DSFlightsRegPage checkFields() {
        passengerName.shouldBe(Condition.value(aUser.fio()));
        passportNumber.shouldBe(Condition.value(aUser.passport()));
        email.shouldBe(Condition.value(aUser.email()));
        phone.shouldBe(Condition.value(aUser.phone()));
        return this;
    }

    public DSFlightsRegPage checkFieldsValidChars() {
        passengerName.shouldBe(Condition.value(aUser.fio()));
        String regex = "^[А-Яа-яЁё\\s]+$";
        assert passengerName.getValue().matches(regex);
        return this;
    }
    public DSFlightsRegPage checkFieldsInValidChars() {
        passengerName.setValue("31415926");
        completeReg.click();
        registrationMessage.shouldHave(text("ФИО должно содержать только русские буквы, пробелы и дефис."));
        passengerName.setValue(aUser.fio());
        return this;
    }

    public DSFlightsRegPage checkFieldsValidNumbers() {
        passportNumber.shouldBe(Condition.value(aUser.passport()));
        String regex = "^[\\d\\s]+$";
        assert passportNumber.getValue().matches(regex);
        return this;
    }
    public DSFlightsRegPage checkFieldsInValidNumbers() {
        passportNumber.setValue(aUser.username());
        completeReg.click();
        registrationMessage.shouldHave(text("Номер паспорта должен содержать только цифры и пробелы."));
        passportNumber.setValue(aUser.passport());
        return this;
    }

    public DSFlightsRegPage checkEmptyFields() {
        passengerName.setValue("");
        passportNumber.setValue("");
        email.setValue("");
        phone.setValue("");
        completeReg.click();
        registrationMessage.shouldHave(text("Пожалуйста, заполните все поля"));
        return this;
    }

    public DSFlightsRegPage checkSuccessfulReg() {
        completeReg.click();
        Alert alert = switchTo().alert();
        assert (!alert.getText().isEmpty());
        return this;
    }

    public DSFlightsRegPage checkSuccessfulRegBack() {
        Alert alert = switchTo().alert();
        alert.accept();
        backReg.click();

        return this;
    }
}
