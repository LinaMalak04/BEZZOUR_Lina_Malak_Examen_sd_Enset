package ma.enset.transfer.query.repositories;

import ma.enset.transfer.common.TransferStatus;
import ma.enset.transfer.query.entities.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransferRepository extends JpaRepository<Transfer, String> {
    List<Transfer> findByBeneficiaryId(String beneficiaryId);
    List<Transfer> findByStatus(TransferStatus status);
}
