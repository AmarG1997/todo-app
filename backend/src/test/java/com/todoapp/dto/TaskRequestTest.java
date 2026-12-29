package com.todoapp.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.todoapp.model.Priority;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Checks which input is accepted and which is refused. */
class TaskRequestTest {

    private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();
    private static final Validator VALIDATOR = FACTORY.getValidator();
    private static final LocalDate GOOD_DATE = LocalDate.of(2027, 1, 10);

    @AfterAll
    static void closeFactory() {
        FACTORY.close();
    }

    @Test
    void acceptsGoodInputAndRemovesSpacesAroundTheTitle() {
        TaskRequest request = new TaskRequest("  Buy milk  ", GOOD_DATE, Priority.HIGH, null);

        assertThat(request.title()).isEqualTo("Buy milk");
        assertThat(findWrongFields(request)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 200})
    void acceptsTitlesAtTheEdgeOfTheLimit(int length) {
        assertThat(findWrongFields(requestWithTitle("x".repeat(length)))).isEmpty();
    }

    @Test
    void refusesTitleWithMoreThan200Characters() {
        assertThat(findWrongFields(requestWithTitle("x".repeat(201)))).containsExactly("title");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   ", "Buy\u0000milk", "Buy\nmilk", "Half an emoji \ud83d"})
    void refusesMissingTitlesAndHiddenCharacters(String title) {
        assertThat(findWrongFields(requestWithTitle(title))).containsExactly("title");
    }

    @ParameterizedTest
    @ValueSource(strings = {"\u00a0", "\u200b", "\u00a0\u200b "})
    void refusesTitlesThatOnlyLookEmpty(String title) {
        assertThat(findWrongFields(requestWithTitle(title))).containsExactly("title");
    }

    @Test
    void acceptsAnEmojiThatContainsAnInvisibleCharacter() {
        String familyEmoji = "\ud83d\udc68\u200d\ud83d\udc67";

        assertThat(findWrongFields(requestWithTitle(familyEmoji))).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"2000-01-01", "2100-12-31"})
    void acceptsTheFirstAndTheLastAllowedDueDate(LocalDate dueDate) {
        assertThat(findWrongFields(requestWithDueDate(dueDate))).isEmpty();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"1999-12-31", "2101-01-01"})
    void refusesMissingDueDatesAndDatesOutsideTheLimit(LocalDate dueDate) {
        assertThat(findWrongFields(requestWithDueDate(dueDate))).containsExactly("dueDate");
    }

    @Test
    void refusesMissingPriority() {
        TaskRequest request = new TaskRequest("Buy milk", GOOD_DATE, null, null);

        assertThat(findWrongFields(request)).containsExactly("priority");
    }

    private static TaskRequest requestWithTitle(String title) {
        return new TaskRequest(title, GOOD_DATE, Priority.LOW, null);
    }

    private static TaskRequest requestWithDueDate(LocalDate dueDate) {
        return new TaskRequest("Buy milk", dueDate, Priority.LOW, null);
    }

    private static List<String> findWrongFields(TaskRequest request) {
        return VALIDATOR.validate(request).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .toList();
    }
}
