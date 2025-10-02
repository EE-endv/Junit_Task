import org.example.BankAccount;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

public class BankAccountTest {

    private BankAccount account;

    @BeforeEach
    void setUp() {
        account = new BankAccount("Egor", 100.0);
    }

    // Constructor validation

    @Test
    void validAccountCreation() {
        assertThat(account.owner(), is("Egor"));
        assertThat(account.balance(), closeTo(100.0, 1e-6));
        assertThat("Overdraft must be false for valid state", account.isOverdrawn(), is(false));
    }

    @Test
    void constructorRejectsNullOwner() {
        NullPointerException ex = assertThrows(
                NullPointerException.class,
                () -> new BankAccount(null, 0.0)
        );
        assertThat(ex.getMessage(), containsString("owner"));
    }

    @Test
    void constructorRejectsNegativeInitialBalance() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new BankAccount("Carolina", -0.01)
        );
        assertThat(ex.getMessage().toLowerCase(), containsString("initial"));
    }

    // deposit happy-path and invalid arguments

    @Test
    void depositIncreasesBalance() {
        account.deposit(50);
        assertAll(
                () -> assertThat(account.balance(), closeTo(150.0, 1e-6)),
                () -> assertThat(account.isOverdrawn(), is(false))
        );
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -10.0})
    void depositRejectsNonPositiveAmount(double badAmount) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> account.deposit(badAmount)
        );
        assertThat(ex.getMessage().toLowerCase(), containsString("deposit"));
        assertThat(account.balance(), closeTo(100.0, 1e-6));
    }

    // withdraw happy-path, invalid argument and insufficient funds

    @Test
    void withdrawDecreasesBalance() {
        account.withdraw(40.0);
        assertThat(account.balance(), closeTo(60.0, 1e-6));
        assertThat(account.isOverdrawn(), is(false));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0})
    void withdrawRejectsNonPositiveAmount(double badAmount) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> account.withdraw(badAmount)
        );
        assertThat(ex.getMessage().toLowerCase(), containsString("withdraw"));
        assertThat(account.balance(), closeTo(100.0, 1e-6));
    }

    @Test
    void withdrawFailsWhenInsufficientFunds() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> account.withdraw(100.01)
        );
        assertThat(ex.getMessage().toLowerCase(), containsString("insufficient"));
        assertThat(account.isOverdrawn(), is(false));
    }

    // overdraft check remains false for valid flows

    @Test
    void overdraftRemainsFalseAfterValidOperations() {
        account.deposit(25);
        account.withdraw(15.0);
        account.withdraw(20.0);
        assertThat(account.isOverdrawn(), is(false));
        assertThat(account.balance(), closeTo(90.0, 1e-6));
    }
}
