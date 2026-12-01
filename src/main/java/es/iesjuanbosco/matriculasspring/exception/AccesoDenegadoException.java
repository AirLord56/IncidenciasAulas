package es.iesjuanbosco.matriculasspring.exception;


public class AccesoDenegadoException extends RuntimeException {
    public AccesoDenegadoException() {
        super("No tienes permiso para acceder a este recurso");
    }
}
