package use_case.edit_expense;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import data_access.InMemoryBudgetDataAccessObject;
import entity.Category;
import entity.Expense;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;

class EditExpenseInteractorTest {
    private static final YearMonth NOV = YearMonth.of(2026, 11);

    /** A store holding one rent expense with id "e1". */
    private static InMemoryBudgetDataAccessObject daoWithRent() {
        final InMemoryBudgetDataAccessObject dao = new InMemoryBudgetDataAccessObject();
        dao.saveExpense(new Expense("e0", 40, Category.FOOD, "Groceries", LocalDate.of(2026, 11, 2)));
        dao.saveExpense(new Expense("e1", 2500, Category.RENT, "YC Condos", LocalDate.of(2026, 11, 20)));
        return dao;
    }

    /** Runs the interactor and asserts it fails with the given message, leaving data unchanged. */
    private static void assertFails(EditExpenseInputData input, String expectedError) {
        final InMemoryBudgetDataAccessObject dao = daoWithRent();
        new EditExpenseInteractor(dao, new EditExpenseOutputBoundary() {
            @Override
            public void prepareSuccessView(EditExpenseOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals(expectedError, errorMessage);
            }
        }).execute(input);
        final Expense rent = dao.getExpensesForMonth(NOV).get(1);
        assertEquals(2500, rent.getAmount());
        assertEquals(Category.RENT, rent.getCategory());
    }

    @Test
    void successReplacesTheExpenseAndKeepsItsId() {
        final InMemoryBudgetDataAccessObject dao = daoWithRent();
        new EditExpenseInteractor(dao, new EditExpenseOutputBoundary() {
            @Override
            public void prepareSuccessView(EditExpenseOutputData outputData) {
                assertEquals(1800, outputData.getAmount());
                assertEquals("Rent", outputData.getCategory());
                assertEquals("2026-11-01", outputData.getDate());
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Use case failure is unexpected: " + errorMessage);
            }
        }).execute(new EditExpenseInputData("e1", " 1800 ", "Rent", " YC Condos (shared) ",
                "2026-11-01"));

        final List<Expense> november = dao.getExpensesForMonth(NOV);
        assertEquals(2, november.size());
        final Expense edited = november.get(1);
        assertEquals("e1", edited.getId());
        assertEquals(1800, edited.getAmount());
        assertEquals("YC Condos (shared)", edited.getDescription());
        assertEquals(LocalDate.of(2026, 11, 1), edited.getDate());
        assertEquals(40, november.get(0).getAmount());
    }

    @Test
    void movingToAnotherMonthMovesTheExpense() {
        final InMemoryBudgetDataAccessObject dao = daoWithRent();
        new EditExpenseInteractor(dao, new EditExpenseOutputBoundary() {
            @Override
            public void prepareSuccessView(EditExpenseOutputData outputData) {
                assertEquals("2026-12-01", outputData.getDate());
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Use case failure is unexpected: " + errorMessage);
            }
        }).execute(new EditExpenseInputData("e1", "2500", "Rent", "YC Condos", "2026-12-01"));

        assertEquals(1, dao.getExpensesForMonth(NOV).size());
        assertEquals("e1", dao.getExpensesForMonth(NOV.plusMonths(1)).get(0).getId());
    }

    @Test
    void failsWhenExpenseDoesNotExist() {
        assertFails(new EditExpenseInputData("missing", "10", "Food", "", "2026-11-03"),
                "That expense no longer exists.");
    }

    @Test
    void failsWhenAmountNotANumber() {
        assertFails(new EditExpenseInputData("e1", "abc", "Rent", "", "2026-11-20"),
                "Amount must be a number, e.g. 12.50");
    }

    @Test
    void failsWhenAmountNotPositive() {
        assertFails(new EditExpenseInputData("e1", "0", "Rent", "", "2026-11-20"),
                "Amount must be greater than zero.");
    }

    @Test
    void failsWhenCategoryUnknown() {
        assertFails(new EditExpenseInputData("e1", "2500", "Pets", "", "2026-11-20"),
                "Please choose a valid category.");
    }

    @Test
    void failsWhenDateInvalid() {
        assertFails(new EditExpenseInputData("e1", "2500", "Rent", "", "Nov 20"),
                "Date must be in YYYY-MM-DD format.");
    }
}
