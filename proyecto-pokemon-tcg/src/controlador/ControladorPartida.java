package controlador;

import java.util.ArrayList;
import java.util.List;
import modelo.*;
import modelo.excepciones.AccionNoPermitidaException;
import modelo.excepciones.MazoInvalidoException;
import vista.VistaJuego;

public class ControladorPartida {

    private final VistaJuego vista;
    private Partida partida;
    private boolean ganadorAnunciado;

    public ControladorPartida(VistaJuego vista) {
        if (vista == null) {
            throw new IllegalArgumentException("La vista no puede ser nula.");
        }
        this.vista = vista;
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

    public String colocarActivoInicial(Jugador jugador, Pokemon pokemon) {
        String error = obtenerPartida().colocarActivoInicial(jugador, pokemon);
        if (error != null && !error.trim().isEmpty()) {
            vista.mostrarError(error);
        }
        finalizarActualizacion();
        return error;
    }

    public void iniciarPrimerTurno() {
        obtenerPartida().iniciarPrimerTurno();
        finalizarActualizacion();
    }

    public void adjuntarEnergia(PokemonEnJuego destino) {
        try {
            obtenerPartida().adjuntarEnergia(destino);
        } catch (AccionNoPermitidaException e) {
            vista.mostrarError(e.getMessage());
        }
        finalizarActualizacion();
    }

    public void colocarEnBanco(Pokemon pokemon) {
        try {
            obtenerPartida().colocarEnBanco(pokemon);
        } catch (AccionNoPermitidaException e) {
            vista.mostrarError(e.getMessage());
        }
        finalizarActualizacion();
    }

    public void evolucionar(PokemonEvolucion evolucion, PokemonEnJuego objetivo) {
        try {
            obtenerPartida().evolucionar(evolucion, objetivo);
        } catch (AccionNoPermitidaException e) {
            vista.mostrarError(e.getMessage());
        }
        finalizarActualizacion();
    }

    public void jugarEntrenador(Entrenador entrenador, PokemonEnJuego objetivo) {
        try {
            obtenerPartida().jugarEntrenador(entrenador, objetivo);
        } catch (AccionNoPermitidaException e) {
            vista.mostrarError(e.getMessage());
        }
        finalizarActualizacion();
    }

    public void atacar(Ataque ataque) {
        try {
            obtenerPartida().atacar(ataque);
        } catch (AccionNoPermitidaException e) {
            vista.mostrarError(e.getMessage());
        }
        finalizarActualizacion();
    }

    public void terminarTurno() {
        try {
            obtenerPartida().terminarTurno();
        } catch (AccionNoPermitidaException e) {
            vista.mostrarError(e.getMessage());
        }
        finalizarActualizacion();
    }

    public String rendirse() {
        String error = obtenerPartida().rendirse();
        if (error != null && !error.trim().isEmpty()) {
            vista.mostrarError(error);
        }
        finalizarActualizacion();
        return error;
    }

    public void reemplazarActivo(int indiceBanco) {
        try {
            obtenerPartida().reemplazarActivo(indiceBanco);
        } catch (AccionNoPermitidaException e) {
            vista.mostrarError(e.getMessage());
        }
        finalizarActualizacion();
    }

    public void retirar(int indiceBanco) {
        try {
            obtenerPartida().retirar(indiceBanco);
        } catch (AccionNoPermitidaException e) {
            vista.mostrarError(e.getMessage());
        }
        finalizarActualizacion();
    }

    private void finalizarActualizacion() {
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
}