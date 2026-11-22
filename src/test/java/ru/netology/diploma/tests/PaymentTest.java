package ru.netology.diploma.tests;

import com.codeborne.selenide.Configuration;
import io.qameta.allure.Description;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.netology.diploma.helpers.DataHelper;
import ru.netology.diploma.helpers.DbUtils;
import ru.netology.diploma.pages.PaymentPage;

import java.sql.SQLException;

import static com.codeborne.selenide.Selenide.open;
import static org.junit.jupiter.api.Assertions.*;

public class PaymentTest {

    private PaymentPage paymentPage;

    @BeforeAll
    static void setUpAll() {
        Configuration.browserSize = "1920x1080";
        Configuration.headless = false;
        open("http://localhost:8080");
    }

    @BeforeEach
    void setUp() throws SQLException {
        DbUtils.clearTables();
        paymentPage = new PaymentPage();
    }

    @Test
    @Description("Успешная оплата по одобренной карте")
    void shouldSuccessPaymentByApprovedCard() throws SQLException {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillForm(card);
        paymentPage.clickContinue();
        paymentPage.successNotificationShouldBeVisible();
        assertEquals("APPROVED", DbUtils.getPaymentStatus());
    }

    @Test
    @Description("Отказ в оплате по отклоненной карте")
    void shouldDeclinedPaymentByCard() {
        paymentPage.openPaymentForm();
        var card = DataHelper.getDeclinedCard();
        paymentPage.fillForm(card);
        paymentPage.clickContinue();
        paymentPage.errorNotificationShouldBeVisible();
    }

    @Test
    @Description("Успешная выдача кредита по одобренной карте")
    void shouldSuccessCreditByApprovedCard() throws SQLException {
        paymentPage.openCreditForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillForm(card);
        paymentPage.clickContinue();
        paymentPage.successNotificationShouldBeVisible();
        assertEquals("APPROVED", DbUtils.getCreditStatus());
    }

    @Test
    @Description("Отказ в выдаче кредита по отклоненной карте")
    void shouldDeclinedCreditByCard() {
        paymentPage.openCreditForm();
        var card = DataHelper.getDeclinedCard();
        paymentPage.fillForm(card);
        paymentPage.clickContinue();
        paymentPage.errorNotificationShouldBeVisible();
    }

    @Test
    @Description("Отправка пустой формы оплаты")
    void shouldSendEmptyForm() {
        paymentPage.openPaymentForm();
        paymentPage.clickContinue();
        paymentPage.errorFormatShouldBeVisible();
    }

    @Test
    @Description("Отправка пустой формы кредита")
    void shouldSendEmptyCreditForm() {
        paymentPage.openCreditForm();
        paymentPage.clickContinue();
        paymentPage.errorFormatShouldBeVisible();
    }

    @Test
    @Description("Ввод невалидного месяца (00)")
    void shouldInvalidMonth00() {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillFormWithValues(card.getNumber(), "00", card.getYear(), card.getOwner(), card.getCvc());
        paymentPage.clickContinue();
        paymentPage.errorInvalidDateShouldBeVisible();
    }

    @Test
    @Description("Ввод невалидного месяца (13)")
    void shouldInvalidMonth13() {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillFormWithValues(card.getNumber(), "13", card.getYear(), card.getOwner(), card.getCvc());
        paymentPage.clickContinue();
        paymentPage.errorInvalidDateShouldBeVisible();
    }

    @Test
    @Description("Ввод одной цифры в поле Месяц")
    void shouldOneDigitInMonth() {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillFormWithValues(card.getNumber(), "8", card.getYear(), card.getOwner(), card.getCvc());
        paymentPage.clickContinue();
        paymentPage.errorFormatShouldBeVisible();
    }

    @Test
    @Description("Ввод короткого номера карты")
    void shouldShortCardNumber() {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillFormWithValues("4444 4444 4444 444", card.getMonth(), card.getYear(), card.getOwner(), card.getCvc());
        paymentPage.clickContinue();
        paymentPage.errorFormatShouldBeVisible();
    }

    @Test
    @Description("Ввод слишком длинного номера карты (17 цифр)")
    void shouldTooLongCardNumber() {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillFormWithValues("4444 4444 4444 44411", card.getMonth(), card.getYear(), card.getOwner(), card.getCvc());
        paymentPage.clickContinue();
        paymentPage.errorFormatShouldBeVisible();
    }

    @Test
    @Description("Ввод нулевого номера карты")
    void shouldZeroCardNumber() {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillFormWithValues("0000 0000 0000 0000", card.getMonth(), card.getYear(), card.getOwner(), card.getCvc());
        paymentPage.clickContinue();
        paymentPage.errorNotificationShouldBeVisible();
    }

    @Test
    @Description("Ввод букв в поле номера карты")
    void shouldLettersInCardNumber() {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillFormWithValues("abcd efgh ijkl mnop", card.getMonth(), card.getYear(), card.getOwner(), card.getCvc());
        paymentPage.clickContinue();
        paymentPage.errorFormatShouldBeVisible();
    }

    @Test
    @Description("Ввод истекшего года действия карты")
    void shouldExpiredYear() {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillFormWithValues(card.getNumber(), card.getMonth(), "22", card.getOwner(), card.getCvc());
        paymentPage.clickContinue();
        paymentPage.errorExpiredShouldBeVisible();
    }

    @Test
    @Description("Ввод очень далекого года (99)")
    void shouldFarFutureYear() {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillFormWithValues(card.getNumber(), card.getMonth(), "99", card.getOwner(), card.getCvc());
        paymentPage.clickContinue();
        paymentPage.errorInvalidDateShouldBeVisible();
    }

    @Test
    @Description("Ввод имени владельца на кириллице")
    void shouldOwnerNameInCyrillic() {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillFormWithValues(card.getNumber(), card.getMonth(), card.getYear(), DataHelper.getInvalidOwnerRu(), card.getCvc());
        paymentPage.clickContinue();
        paymentPage.errorFormatShouldBeVisible();
    }

    @Test
    @Description("Ввод кириллицы в поле Владелец при покупке в кредит")
    void shouldCyrillicInOwnerFieldCredit() {
        paymentPage.openCreditForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillFormWithValues(card.getNumber(), card.getMonth(), card.getYear(), DataHelper.getInvalidOwnerRu(), card.getCvc());
        paymentPage.clickContinue();
        paymentPage.errorFormatShouldBeVisible();
    }

    @Test
    @Description("Ввод цифр и спецсимволов в поле Владелец")
    void shouldNumbersAndSymbolsInOwnerField() {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillFormWithValues(card.getNumber(), card.getMonth(), card.getYear(), "123!@#", card.getCvc());
        paymentPage.clickContinue();
        paymentPage.errorFormatShouldBeVisible();
    }

    @Test
    @Description("Ввод очень длинного имени владельца")
    void shouldVeryLongOwnerName() {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillFormWithValues(card.getNumber(), card.getMonth(), card.getYear(), "Ivan Ivan Ivan Ivan Ivan Ivan Ivan Ivan Ivan Ivan", card.getCvc());
        paymentPage.clickContinue();
        paymentPage.errorFormatShouldBeVisible();
    }

    @Test
    @Description("Ввод только имени (без фамилии) в поле Владелец")
    void shouldOnlyFirstNameInOwnerField() {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillFormWithValues(card.getNumber(), card.getMonth(), card.getYear(), "Ivan", card.getCvc());
        paymentPage.clickContinue();
        paymentPage.errorFormatShouldBeVisible();
    }

    @Test
    @Description("Отправка формы с пустым полем Владелец")
    void shouldEmptyOwnerField() {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillFormWithValues(card.getNumber(), card.getMonth(), card.getYear(), "", card.getCvc());
        paymentPage.clickContinue();
        paymentPage.errorRequiredFieldShouldBeVisible();
    }

    @Test
    @Description("Ввод только пробелов в поле Владелец")
    void shouldOnlySpacesInOwnerField() {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillFormWithValues(card.getNumber(), card.getMonth(), card.getYear(), "     ", card.getCvc());
        paymentPage.clickContinue();
        paymentPage.errorRequiredFieldShouldBeVisible();
    }

    @Test
    @Description("Ввод короткого CVC")
    void shouldShortCvc() {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillFormWithValues(card.getNumber(), card.getMonth(), card.getYear(), card.getOwner(), "12");
        paymentPage.clickContinue();
        paymentPage.errorFormatShouldBeVisible();
    }

    @Test
    @Description("Ввод букв в поле CVC")
    void shouldLettersInCvc() {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillFormWithValues(card.getNumber(), card.getMonth(), card.getYear(), card.getOwner(), "abc");
        paymentPage.clickContinue();
        paymentPage.errorFormatShouldBeVisible();
    }

    @Test
    @Description("Отправка формы с пустым полем CVC")
    void shouldEmptyCvcField() {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillFormWithValues(card.getNumber(), card.getMonth(), card.getYear(), card.getOwner(), "");
        paymentPage.clickContinue();
        paymentPage.errorFormatShouldBeVisible();
    }

    @Test
    @Description("Проверка записи заказа в таблицу order_entity при успешной оплате")
    void shouldOrderRecordInDbAfterPayment() throws SQLException {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillForm(card);
        paymentPage.clickContinue();
        paymentPage.successNotificationShouldBeVisible();
        assertTrue(DbUtils.countOrders() > 0, "В таблице order_entity должна быть запись о заказе");
    }

    @Test
    @Description("Проверка, что номер карты не сохраняется в БД (требование PCI DSS)")
    void shouldCardNumberNotSavedInDb() throws SQLException {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillForm(card);
        paymentPage.clickContinue();
        paymentPage.successNotificationShouldBeVisible();
        assertFalse(DbUtils.isCardNumberSaved(card.getNumber()), "Номер карты не должен сохраняться в БД");
    }

    @Test
    @Description("Очистка полей при переключении между формами Оплата и Кредит")
    void shouldClearFieldsWhenSwitchingForms() {
        paymentPage.openCreditForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillForm(card);
        paymentPage.openPaymentForm();
        String cardValue = paymentPage.getCardNumberValue();
        assertTrue(cardValue == null || cardValue.isEmpty(), "При переключении форм поля должны очищаться");
    }

    @Test
    @Description("Двойной клик по кнопке Продолжить")
    void shouldDoubleClickOnContinueButton() throws SQLException {
        paymentPage.openPaymentForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillForm(card);
        paymentPage.doubleClickContinue();
        paymentPage.successNotificationShouldBeVisible();
        assertEquals(1, DbUtils.countOrders(), "При двойном клике должна создаться только одна запись в БД");
    }

    @Test
    @Description("Проверка, что при кредите данные пишутся в credit_request_entity, а не в payment_entity")
    void shouldCreditWritesToCreditTableNotPayment() throws SQLException {
        paymentPage.openCreditForm();
        var card = DataHelper.getApprovedCard();
        paymentPage.fillForm(card);
        paymentPage.clickContinue();
        paymentPage.successNotificationShouldBeVisible();
        assertNotNull(DbUtils.getCreditStatus(), "В таблице credit_request_entity должна быть запись о кредите");
        assertNull(DbUtils.getPaymentStatus(), "При покупке в кредит данные НЕ должны писаться в payment_entity");
    }
}
