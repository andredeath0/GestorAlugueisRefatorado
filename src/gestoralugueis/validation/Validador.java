package gestoralugueis.validation;

/**
 * Contrato genérico para validadores de entidades de domínio (SRP / OCP).
 */
@FunctionalInterface
public interface Validador<T> {

    void validar(T entidade);
}
