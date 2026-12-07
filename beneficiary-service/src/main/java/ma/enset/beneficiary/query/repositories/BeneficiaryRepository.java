package ma.enset.beneficiary.query.repositories;

import ma.enset.beneficiary.query.entities.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, String> {
}
