package controlador;

import java.util.ArrayList;
import java.util.List;
import modelo.*;
import modelo.excepciones.AccionNoPermitidaException;
import modelo.excepciones.ArchivoCorruptoException;
import modelo.excepciones.MazoInvalidoException;
import vista.VistaJuego;

public class ControladorPartida {

    private final VistaJuego vista;
    private final GestorGuardado gestorGuardado;
    private Partida partida;
    private boolean ganadorAnunciado;

    public ControladorPartida(VistaJuego vista) {
        if (vista == null) {
            throw new IllegalArgumentException("La vista no puede ser nula.");
        }
        this.vista = vista;
        this.gestorGuardado = new GestorGuardado();
        this.ganadorAnunciado = false;
    }

    public VistaJuego getVista() {
        return vista;
    }

    public String iniciarPartida(
            String nombre1, String mazo1, List<String> personalizado1, TipoEnergia energia1,
            String nombre2, String mazo2, List<String> personalizado2, TipoEnergia energia2) {
        if (nombre1 == null || nombre1.trim().isEmpty()
                || nombre2 == null || nombre2.trim().isEmpty()) {
            return "Ambos jugadores deben ingresar su nombre.";
        }

        Jugador jugador1 = crearJugador(nombre1.trim(), mazo1, personalizado1, energia1);
        Jugador jugador2 = crearJugador(nombre2.trim(), mazo2, personalizado2, energia2);
        if (jugador1 == null || jugador2 == null) {
            return "Selecciona un mazo válido para ambos jugadores.";
        }
        try {
            jugador1.getMazo().validar();
        } catch (MazoInvalidoException e) {
            return "El mazo de " + nombre1.trim() + " no es válido: " + e.getMessage();
        }
        try {
            jugador2.getMazo().validar();
        } catch (MazoInvalidoException e) {
            return "El mazo de " + nombre2.trim() + " no es válido: " + e.getMessage();
        }

        this.partida = new Partida(jugador1, jugador2);
        this.ganadorAnunciado = false;
        this.partida.prepararInicial();
        vista.actualizar();
        return null;
    }

    public boolean hayPartida() {
        return partida != null;
    }

    public Jugador getJugadorActual() {
        return obtenerPartida().getJugadorActual();
    }

    public Jugador getRival() {
        return obtenerPartida().getRival();
    }

    public Jugador getGanador() {
        return obtenerPartida().getGanador();
    }

    public String getMotivoVictoria() {
        return obtenerPartida().getMotivoVictoria();
    }

    public int getTurno() {
        return obtenerPartida().getTurno();
    }

    public int getPuntosParaGanar() {
        return Partida.PUNTOS_PARA_GANAR;
    }

    public List<String> getRegistro() {
        return obtenerPartida().getRegistro();
    }

    public Jugador getJugadorQueDebeReemplazar() {
        return obtenerPartida().getJugadorQueDebeReemplazar();
    }

    public List<Pokemon> getPokemonBasicosEnMano(Jugador jugador) {
        List<Pokemon> basicos = new ArrayList<>();
        for (Carta carta : jugador.getMano()) {
            if (carta instanceof Pokemon && ((Pokemon) carta).esBasico()) {
                basicos.add((Pokemon) carta);
            }
        }
        return basicos;
    }

    public List<PokemonEvolucion> getEvolucionesEnMano(Jugador jugador) {
        List<PokemonEvolucion> evoluciones = new ArrayList<>();
        for (Carta carta : jugador.getMano()) {
            if (carta instanceof PokemonEvolucion) {
                evoluciones.add((PokemonEvolucion) carta);
            }
        }
        return evoluciones;
    }

    public List<Entrenador> getEntrenadoresEnMano(Jugador jugador) {
        List<Entrenador> entrenadores = new ArrayList<>();
        for (Carta carta : jugador.getMano()) {
            if (carta instanceof Entrenador) {
                entrenadores.add((Entrenador) carta);
            }
        }
        return entrenadores;
    }

    public List<PokemonEnJuego> getPokemonEnCampo(Jugador jugador) {
        List<PokemonEnJuego> pokemon = new ArrayList<>();
        Campo campo = jugador.getCampo();
        if (campo.getActivo() != null) {
            pokemon.add(campo.getActivo());
        }
        pokemon.addAll(campo.getBanco());
        return pokemon;
    }

    public List<PokemonEnJuego> getObjetivosPosibles(Entrenador entrenador, Jugador jugador) {
        return entrenador.objetivosPosibles(jugador);
    }

    public List<String> getNombresMazos() {
        return CartaFactory.nombresMazos();
    }

    public List<String> getNombresCartasDisponibles() {
        return CartaFactory.nombresDisponibles();
    }

    public String obtenerInformacionCarta(String nombreCarta) {
        Carta carta = CartaFactory.crearCarta(nombreCarta);
        if (carta != null) {
            return carta.obtenerInformacion();
        }
        return null;
    }

    public boolean esCartaPokemonBasico(String nombreCarta) {
        Carta carta = CartaFactory.crearCarta(nombreCarta);
        return carta instanceof Pokemon p && p.esBasico();
    }

    public boolean esMazoValido(List<String> nombresCartas) {
        try {
            CartaFactory.crearMazo(nombresCartas).validar();
            return true;
        } catch (MazoInvalidoException e) {
            return false;
        }
    }

    public Mazo construirMazo(List<String> nombresCartas) {
        return CartaFactory.crearMazo(nombresCartas);
    }

    public boolean guardarMazo(List<String> nombresCartas, String nombreArchivo) {
        try {
            Mazo mazo = CartaFactory.crearMazo(nombresCartas);
            mazo.validar();
            gestorGuardado.guardarMazo(mazo, nombreArchivo);
            vista.mostrarMensaje("Mazo guardado correctamente en " + nombreArchivo + ".");
            return true;
        } catch (MazoInvalidoException | ArchivoCorruptoException e) {
            vista.mostrarError(e.getMessage());
            return false;
        }
    }

    public boolean guardarPartida(String nombreArchivo) {
        try {
            gestorGuardado.guardarPartida(obtenerPartida(), nombreArchivo);
            vista.mostrarMensaje("Partida guardada correctamente en " + nombreArchivo + ".");
            return true;
        } catch (ArchivoCorruptoException e) {
            vista.mostrarError(e.getMessage());
            return false;
        }
    }

    public boolean cargarPartida(String nombreArchivo) {
        try {
            this.partida = gestorGuardado.cargarPartida(nombreArchivo);
            this.ganadorAnunciado = this.partida.getGanador() != null;
            vista.actualizar();
            if (this.ganadorAnunciado) {
                vista.anunciarGanador();
            }
            return true;
        } catch (ArchivoCorruptoException e) {
            vista.mostrarError(e.getMessage());
            return false;
        }
    }

    public String colocarActivoInicial(Jugador jugador, Pokemon pokemon) {
        return ejecutarAccion(() -> obtenerPartida().colocarActivoInicial(jugador, pokemon));
    }

    public void iniciarPrimerTurno() {
        obtenerPartida().iniciarPrimerTurno();
        finalizarAccion(null);
    }

    public String adjuntarEnergia(PokemonEnJuego destino) {
        return ejecutarAccion(() -> obtenerPartida().adjuntarEnergia(destino));
    }

    public String colocarEnBanco(Pokemon pokemon) {
        return ejecutarAccion(() -> obtenerPartida().colocarEnBanco(pokemon));
    }

    public String evolucionar(PokemonEvolucion evolucion, PokemonEnJuego objetivo) {
        return ejecutarAccion(() -> obtenerPartida().evolucionar(evolucion, objetivo));
    }

    public String jugarEntrenador(Entrenador entrenador, PokemonEnJuego objetivo) {
        return ejecutarAccion(() -> obtenerPartida().jugarEntrenador(entrenador, objetivo));
    }

    public String atacar(Ataque ataque) {
        return ejecutarAccion(() -> obtenerPartida().atacar(ataque));
    }

    public String terminarTurno() {
        return ejecutarAccion(() -> obtenerPartida().terminarTurno());
    }

    public String rendirse() {
        return ejecutarAccion(() -> obtenerPartida().rendirse());
    }

    public String reemplazarActivo(int indiceBanco) {
        return ejecutarAccion(() -> obtenerPartida().reemplazarActivo(indiceBanco));
    }

    public String retirar(int indiceBanco) {
        return ejecutarAccion(() -> obtenerPartida().retirar(indiceBanco));
    }

    @FunctionalInterface
    private interface AccionPartida {
        void ejecutar() throws AccionNoPermitidaException;
    }

    private String ejecutarAccion(AccionPartida accion) {
        try {
            accion.ejecutar();
            finalizarAccion(null);
            return null;
        } catch (AccionNoPermitidaException e) {
            finalizarAccion(e.getMessage());
            return e.getMessage();
        }
    }

    private void finalizarAccion(String error) {
        if (error != null && !error.trim().isEmpty()) {
            vista.mostrarError(error);
        }
        vista.actualizar();
        if (!ganadorAnunciado && partida != null && partida.getGanador() != null) {
            ganadorAnunciado = true;
            vista.anunciarGanador();
        }
    }

    private Jugador crearJugador(String nombre, String nombreMazo, List<String> personalizado, TipoEnergia energia) {
        if ("Personalizado".equals(nombreMazo)) {
            if (personalizado == null || energia == null) {
                return null;
            }
            return new Jugador(nombre, CartaFactory.crearMazo(personalizado), energia);
        }
        if (nombreMazo == null) {
            return null;
        }
        return CartaFactory.crearJugador(nombre, nombreMazo);
    }

    private Partida obtenerPartida() {
        if (partida == null) {
            throw new IllegalStateException("La partida todavía no ha sido iniciada.");
        }
        return partida;
    }

    public List<String> getPartidasGuardadas() {
        return gestorGuardado.listarPartidasGuardadas();
    }

    public List<String> getMazosGuardados() {
        return gestorGuardado.listarMazosGuardados();
    }

    public List<String> cargarMazo(String nombreArchivo) {
        try {
            Mazo mazo = gestorGuardado.cargarMazo(nombreArchivo);
            List<String> nombres = new ArrayList<>();
            for (Carta c : mazo.getCartasEnOrden()) {
                nombres.add(c.getNombre());
            }
            vista.mostrarMensaje("Mazo cargado correctamente desde " + nombreArchivo + ".");
            return nombres;
        } catch (ArchivoCorruptoException e) {
            vista.mostrarError(e.getMessage());
            return null;
        }
    }
}