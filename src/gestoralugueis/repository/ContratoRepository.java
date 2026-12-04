package gestoralugueis.repository;

import gestoralugueis.model.Contrato;
import gestoralugueis.model.enums.StatusContrato;
import java.util.List;

/**
 * Contrato de persistência para contratos de locação.
 */
public interface ContratoRepository extends CrudRepository<Contrato, Integer> {

    List<Contrato> listarPorStatus(StatusContrato status);

    List<Contrato> listarPorLocatario(int idLocatario);
}
