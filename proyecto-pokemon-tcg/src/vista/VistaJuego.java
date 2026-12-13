package vista;

public interface VistaJuego {
    void iniciar();
    void actualizar();
    void mostrarMensaje(String mensaje);
    void mostrarError(String error);
    void anunciarGanador();
}