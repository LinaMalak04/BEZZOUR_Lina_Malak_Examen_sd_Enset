package ma.enset.beneficiary;

import ma.enset.beneficiary.command.aggregate.BeneficiaryAggregate;
import ma.enset.beneficiary.common.PersonType;
import ma.enset.beneficiary.common.commands.CreateBeneficiaryCommand;
import ma.enset.beneficiary.common.events.BeneficiaryCreatedEvent;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Tests unitaires de l'agregat (sans Axon Server) : Given / When / Then
class BeneficiaryAggregateTest {

    private FixtureConfiguration<BeneficiaryAggregate> fixture;
    private static final String VALID_RIB = "123456789012345678901234";

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(BeneficiaryAggregate.class);
    }

    @Test
    void creationAvecRibValide_emetEvenement() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b1", "Alaoui", "Sara", VALID_RIB, PersonType.PHYSIQUE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaryCreatedEvent("b1", "Alaoui", "Sara", VALID_RIB, PersonType.PHYSIQUE));
    }

    @Test
    void creationAvecRibInvalide_estRefusee() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b2", "Alaoui", "Sara", "123", PersonType.PHYSIQUE))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void personneMoraleSansPrenom_estAcceptee() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b3", "OCP SA", null, VALID_RIB, PersonType.MORALE))
                .expectEvents(new BeneficiaryCreatedEvent("b3", "OCP SA", null, VALID_RIB, PersonType.MORALE));
    }
}
