package ma.enset.transfer.query.mcp;

import ma.enset.transfer.common.TransferStatus;
import ma.enset.transfer.common.queries.TransferQueries.*;
import ma.enset.transfer.query.entities.Transfer;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

// Outils MCP (lecture seule) exposes au chatbot
@Component
public class TransferMcpTools {

    private final QueryGateway queryGateway;

    public TransferMcpTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Tool(description = "Retourne la liste de tous les virements (montant, date, type, etat, beneficiaire)")
    public Transfer[] getAllTransfers() {
        return queryGateway.query(new GetAllTransfersQuery(), ResponseTypes.instanceOf(Transfer[].class)).join();
    }

    @Tool(description = "Retourne un virement a partir de son identifiant")
    public Transfer getTransferById(@ToolParam(description = "identifiant du virement") String id) {
        return queryGateway.query(new GetTransferByIdQuery(id), ResponseTypes.instanceOf(Transfer.class)).join();
    }

    @Tool(description = "Retourne les virements envoyes a un beneficiaire donne")
    public Transfer[] getTransfersByBeneficiary(@ToolParam(description = "identifiant du beneficiaire") String beneficiaryId) {
        return queryGateway.query(new GetTransfersByBeneficiaryQuery(beneficiaryId),
                ResponseTypes.instanceOf(Transfer[].class)).join();
    }

    @Tool(description = "Retourne les virements dans un etat donne : PENDING, EXECUTED, REJECTED ou CANCELED")
    public Transfer[] getTransfersByStatus(@ToolParam(description = "etat du virement") TransferStatus status) {
        return queryGateway.query(new GetTransfersByStatusQuery(status),
                ResponseTypes.instanceOf(Transfer[].class)).join();
    }
}
