package com.creditengine.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void addsTwoAmountsInSameCurrency() {
        Money a = Money.of("100.00", "USD");
        Money b = Money.of("50.50", "USD");
        assertThat(a.plus(b)).isEqualTo(Money.of("150.50", "USD"));
    }

    @Test
    void rejectsAdditionAcrossCurrencies() {
        Money usd = Money.of("100.00", "USD");
        Money zig = Money.of("100.00", "ZiG");
        assertThatThrownBy(() -> usd.plus(zig)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void multipliesByInterestFactor() {
        Money principal = Money.of("300.00", "USD");
        Money withInterest = principal.multiply(new BigDecimal("1.085"));
        assertThat(withInterest.amount()).isEqualByComparingTo("325.5000");
    }

    @Test
    void zeroIsZero() {
        assertThat(Money.zero("USD").amount()).isEqualByComparingTo("0.0000");
    }
}
