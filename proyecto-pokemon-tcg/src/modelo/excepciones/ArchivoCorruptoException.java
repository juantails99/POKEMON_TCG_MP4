package modelo.excepciones;

public class ArchivoCorruptoException extends Exception {

    public ArchivoCorruptoException(String message) {
        super(message);
    }

    public ArchivoCorruptoException(String message, Throwable cause) {
        super(message, cause);
    }
}