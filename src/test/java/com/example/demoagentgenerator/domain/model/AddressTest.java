package com.example.demoagentgenerator.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Address")
class AddressTest {

    @Test
    void createsWithAllFields() {
        Address address = new Address("Main St 1", "New York", "10001", "USA");
        assertThat(address.getStreet()).isEqualTo("Main St 1");
        assertThat(address.getCity()).isEqualTo("New York");
        assertThat(address.getZipCode()).isEqualTo("10001");
        assertThat(address.getCountry()).isEqualTo("USA");
    }

    @Test
    void sameValuesAreEqual() {
        Address a = new Address("St", "City", "ZIP", "Country");
        Address b = new Address("St", "City", "ZIP", "Country");
        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }

    @Test
    void streetCannotBeNull() {
        assertThatThrownBy(() -> new Address(null, "City", "ZIP", "Country"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void countryCannotBeBlank() {
        assertThatThrownBy(() -> new Address("St", "City", "ZIP", "  "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
