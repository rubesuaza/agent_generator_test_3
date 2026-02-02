package com.example.demoagentgenerator.domain.model;

import com.example.demoagentgenerator.domain.exception.CurrencyMismatchException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Money")
class MoneyTest {

    private static final String USD = "USD";
    private static final String EUR = "EUR";

    @Nested
    @DisplayName("creation")
    class Creation {
        @Test
        void defaultCurrencyIsUsd() {
            Money money = new Money(new BigDecimal("10.00"));
            assertThat(money.getCurrency()).isEqualTo(USD);
            assertThat(money.getAmount()).isEqualByComparingTo(new BigDecimal("10.00"));
        }

        @Test
        void acceptsExplicitCurrency() {
            Money money = new Money(new BigDecimal("5.50"), EUR);
            assertThat(money.getCurrency()).isEqualTo(EUR);
            assertThat(money.getAmount()).isEqualByComparingTo(new BigDecimal("5.50"));
        }

        @Test
        void amountCannotBeNegative() {
            assertThatThrownBy(() -> new Money(new BigDecimal("-1.00")))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("negative");
        }
    }

    @Nested
    @DisplayName("addition")
    class Addition {
        @Test
        void addsSameCurrency() {
            Money a = new Money(new BigDecimal("10.00"), USD);
            Money b = new Money(new BigDecimal("5.00"), USD);
            Money sum = a.add(b);
            assertThat(sum.getAmount()).isEqualByComparingTo(new BigDecimal("15.00"));
            assertThat(sum.getCurrency()).isEqualTo(USD);
        }

        @Test
        void throwsWhenCurrenciesDiffer() {
            Money usd = new Money(new BigDecimal("10.00"), USD);
            Money eur = new Money(new BigDecimal("5.00"), EUR);
            assertThatThrownBy(() -> usd.add(eur))
                    .isInstanceOf(CurrencyMismatchException.class)
                    .hasMessageContaining("Currency");
        }
    }

    @Nested
    @DisplayName("subtraction")
    class Subtraction {
        @Test
        void subtractsSameCurrency() {
            Money a = new Money(new BigDecimal("10.00"), USD);
            Money b = new Money(new BigDecimal("3.00"), USD);
            Money diff = a.subtract(b);
            assertThat(diff.getAmount()).isEqualByComparingTo(new BigDecimal("7.00"));
            assertThat(diff.getCurrency()).isEqualTo(USD);
        }

        @Test
        void throwsWhenCurrenciesDiffer() {
            Money usd = new Money(new BigDecimal("10.00"), USD);
            Money eur = new Money(new BigDecimal("5.00"), EUR);
            assertThatThrownBy(() -> usd.subtract(eur))
                    .isInstanceOf(CurrencyMismatchException.class);
        }
    }

    @Nested
    @DisplayName("multiplication")
    class Multiplication {
        @Test
        void multipliesByScalar() {
            Money money = new Money(new BigDecimal("10.00"), USD);
            Money result = money.multiply(3);
            assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("30.00"));
            assertThat(result.getCurrency()).isEqualTo(USD);
        }

        @Test
        void multiplyByZero() {
            Money money = new Money(new BigDecimal("10.00"), USD);
            Money result = money.multiply(0);
            assertThat(result.getAmount()).isEqualByComparingTo(BigDecimal.ZERO);
        }
    }

    @Nested
    @DisplayName("equality")
    class Equality {
        @Test
        void sameAmountAndCurrencyAreEqual() {
            Money a = new Money(new BigDecimal("10.00"), USD);
            Money b = new Money(new BigDecimal("10.00"), USD);
            assertThat(a).isEqualTo(b);
            assertThat(a.hashCode()).isEqualTo(b.hashCode());
        }

        @Test
        void differentAmountOrCurrencyAreNotEqual() {
            Money a = new Money(new BigDecimal("10.00"), USD);
            assertThat(a).isNotEqualTo(new Money(new BigDecimal("5.00"), USD));
            assertThat(a).isNotEqualTo(new Money(new BigDecimal("10.00"), EUR));
        }
    }
}
