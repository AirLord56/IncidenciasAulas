package es.iesjuanbosco.matriculasspring.exception;

public class RolInvalidoException extends RuntimeException {
    public RolInvalidoException(String rol) {
        super("Rol no admitido: " + rol);
    }
}
