package gestoralugueis.repository;

import gestoralugueis.model.Imovel;
import gestoralugueis.model.enums.StatusImovel;
import java.util.List;

/**
 * Contrato de persistência para imóveis.
 */
public interface ImovelRepository extends CrudRepository<Imovel, Integer> {

    List<Imovel> listarPorStatus(StatusImovel status);

    List<Imovel> listarPorVila(int idVila);

    boolean existeApartamentoNaVila(int idVila, int numeroApartamento);
}
