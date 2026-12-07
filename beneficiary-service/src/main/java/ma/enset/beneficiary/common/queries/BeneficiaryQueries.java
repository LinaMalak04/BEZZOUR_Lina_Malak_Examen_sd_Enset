package ma.enset.beneficiary.common.queries;

public class BeneficiaryQueries {
    public record GetAllBeneficiariesQuery() {}
    public record GetBeneficiaryByIdQuery(String id) {}
}
