package ru.netology.diploma.pages;

import com.codeborne.selenide.SelenideElement;
import ru.netology.diploma.helpers.DataHelper;

import java.time.Duration;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.*;

public class PaymentPage {

    private SelenideElement cardNumberField = $("[placeholder='0000 0000 0000 0000']");
    private SelenideElement monthField = $("[placeholder='08']");
    private SelenideElement yearField = $("[placeholder='22']");
    private SelenideElement ownerField = $$(".input__control").get(3);
    private SelenideElement cvcField = $("[placeholder='999']");
    private SelenideElement continueButton = $$("button.button").findBy(text("Продолжить"));
    private SelenideElement buyButton = $$("button.button").findBy(text("Купить"));
    private SelenideElement creditButton = $$("button.button").findBy(text("Купить в кредит"));

    public void openPaymentForm() {
        buyButton.click();
    }

    public void openCreditForm() {
        creditButton.click();
    }

    public void fillForm(DataHelper.CardInfo card) {
        cardNumberField.setValue(card.getNumber());
        monthField.setValue(card.getMonth());
        yearField.setValue(card.getYear());
        ownerField.setValue(card.getOwner());
        cvcField.setValue(card.getCvc());
    }

    public void fillFormWithValues(String number, String month, String year, String owner, String cvc) {
        cardNumberField.setValue(number);
        monthField.setValue(month);
        yearField.setValue(year);
        ownerField.setValue(owner);
        cvcField.setValue(cvc);
    }

    public void clickContinue() {
        continueButton.click();
    }

    public void doubleClickContinue() {
        continueButton.doubleClick();
    }

    public void successNotificationShouldBeVisible() {
        $(".notification_status_ok").shouldBe(visible, Duration.ofSeconds(15));
    }

    public void errorNotificationShouldBeVisible() {
        $(".notification_status_error").shouldBe(visible, Duration.ofSeconds(15));
    }

    public void errorFormatShouldBeVisible() {
        $$(".input__sub").findBy(text("Неверный формат")).shouldBe(visible, Duration.ofSeconds(5));
    }

    public void errorRequiredFieldShouldBeVisible() {
        $$(".input__sub").findBy(text("Поле обязательно для заполнения")).shouldBe(visible, Duration.ofSeconds(5));
    }

    public void errorInvalidDateShouldBeVisible() {
        $$(".input__sub").findBy(text("Неверно указан срок действия карты")).shouldBe(visible, Duration.ofSeconds(5));
    }

    public void errorExpiredShouldBeVisible() {
        $$(".input__sub").findBy(text("Истёк срок действия карты")).shouldBe(visible, Duration.ofSeconds(5));
    }

    public String getCardNumberValue() {
        return cardNumberField.getValue();
    }
}
