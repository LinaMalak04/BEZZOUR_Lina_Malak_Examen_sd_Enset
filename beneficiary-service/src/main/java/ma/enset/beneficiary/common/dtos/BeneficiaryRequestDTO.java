package ma.enset.beneficiary.common.dtos;

import ma.enset.beneficiary.common.PersonType;

public record BeneficiaryRequestDTO(String nom, String prenom, String rib, PersonType type) {
}
