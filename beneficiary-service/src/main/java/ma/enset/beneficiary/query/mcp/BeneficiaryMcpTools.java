package ma.enset.beneficiary.query.mcp;

import ma.enset.beneficiary.common.queries.BeneficiaryQueries.GetAllBeneficiariesQuery;
import ma.enset.beneficiary.common.queries.BeneficiaryQueries.GetBeneficiaryByIdQuery;
import ma.enset.beneficiary.query.entities.Beneficiary;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/**
 * Outils MCP exposes au chatbot : uniquement la partie LECTURE (QueryGateway).
 */
@Component
public class BeneficiaryMcpTools {

    private final QueryGateway queryGateway;

    public BeneficiaryMcpTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Tool(description = "Retourne la liste de tous les beneficiaires (id, nom, prenom, RIB, type de personne)")
    public Beneficiary[] getAllBeneficiaries() {
        return queryGateway.query(new GetAllBeneficiariesQuery(),
                ResponseTypes.instanceOf(Beneficiary[].class)).join();
    }

    @Tool(description = "Retourne un beneficiaire a partir de son identifiant")
    public Beneficiary getBeneficiaryById(@ToolParam(description = "identifiant du beneficiaire") String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id),
                ResponseTypes.instanceOf(Beneficiary.class)).join();
    }
}
