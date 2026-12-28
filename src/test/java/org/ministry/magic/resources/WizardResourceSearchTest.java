package org.ministry.magic.resources;

import org.jdbi.v3.core.Jdbi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.ministry.magic.core.House;
import org.ministry.magic.core.Wizard;
import org.ministry.magic.db.WizardDAO;
import org.ministry.magic.service.WizardService;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class WizardResourceSearchTest {

    private WizardResource resource;

    @BeforeEach
    void setUp() {
        Jdbi jdbi = Jdbi.create("jdbc:h2:mem:wizards_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        WizardDAO dao = new WizardDAO(jdbi);
        dao.createTable();
        dao.insert(wizard("Harry", "Potter"));
        dao.insert(wizard("Hermione", "Granger"));
        resource = new WizardResource(new WizardService(dao));
    }

    @Test
    void rejectsSqlInSearchParameter() {
        assertThat(resource.listWizards(null, null, "' OR 1=1 -- ")).isEmpty();
    }

    @Test
    void searchesOrdinaryName() {
        assertThat(resource.listWizards(null, null, "har"))
                .extracting(response -> response.getFirstName())
                .containsExactly("Harry");
    }

    private static Wizard wizard(String firstName, String lastName) {
        Wizard wizard = new Wizard();
        wizard.setFirstName(firstName);
        wizard.setLastName(lastName);
        wizard.setDateOfBirth(LocalDate.of(1980, 1, 1));
        wizard.setHouse(House.GRYFFINDOR);
        return wizard;
    }
}
