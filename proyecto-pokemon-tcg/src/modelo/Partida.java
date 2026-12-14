package modelo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import modelo.excepciones.AccionNoPermitidaException;

public class Partida {
    public static final int PUNTOS_PARA_GANAR = 3;
    public static final int MAX_REGISTRO = 50;

    private final Jugador[] jugadores;
    private final int[] turnosJugador;
    private final Deque<String> registro;
    private final Random random;
    private int turno;
    private int indiceJugadorActivo;
    private int indicePrimerJugador;
    private Jugador ganador;
    private String motivoVictoria;

    public Partida(Jugador j1, Jugador j2) {
        if (j1 == null || j2 == null) {
            throw new IllegalArgumentException("Ambos jugadores deben ser distintos de nulo.");
        }
        this.jugadores = new Jugador[] { j1, j2 };
        this.turnosJugador = new int[] { 0, 0 };
        this.registro = new ArrayDeque<>(MAX_REGISTRO);
        this.random = new Random();
        this.turno = 1;
        this.ganador = null;
        this.motivoVictoria = null;
        this.indicePrimerJugador = random.nextInt(2);
        this.indiceJugadorActivo = indicePrimerJugador;
    }

    public int getTurno() {
        return turno;
    }

    public int getTurnoJugadorActual() {
        return turnosJugador[indiceJugadorActivo];
    }

    public Jugador getJugadorActual() {
        return jugadores[indiceJugadorActivo];
    }

    public Jugador getRival() {
        return jugadores[1 - indiceJugadorActivo];
    }

    public Jugador getGanador() {
        return ganador;
    }

    public String getMotivoVictoria() {
        return motivoVictoria;
    }

    public List<String> getRegistro() {
        return new ArrayList<>(registro);
    }

    private void registrar(String evento) {
        if (evento != null && !evento.isBlank()) {
            while (registro.size() >= MAX_REGISTRO) {
                registro.pollFirst();
            }
            registro.addLast(evento);
        }
    }

    public void prepararInicial() {
        indicePrimerJugador = random.nextInt(2);
        indiceJugadorActivo = indicePrimerJugador;
        turnosJugador[0] = 0;
        turnosJugador[1] = 0;
        registrar("El azar decidió: " + getJugadorActual().getNombre() + " empieza la partida.");

        for (Jugador j : jugadores) {
            j.getMazo().barajar();
            j.hacerMulligan();
            while (!j.tieneBasicoEnMano()) {
                registrar(j.getNombre() + " no tiene Pokémon básico: mulligan.");
                j.hacerMulligan();
            }
        }
    }

    public String colocarActivoInicial(Jugador jugador, Pokemon pokemon) {
        if (jugador == null || pokemon == null) {
            return "Debes elegir un Pokémon básico.";
        }
        int turnoPropio = (jugador == jugadores[0]) ? turnosJugador[0] : turnosJugador[1];
        if (!jugador.colocarActivoDesdeMano(pokemon, turnoPropio)) {
            return "No puedes colocar " + pokemon.getNombre() + " como Pokémon activo.";
        }
        registrar(jugador.getNombre() + " colocó a " + pokemon.getNombre() + " como Pokémon activo inicial.");
        return null;
    }

    public void iniciarPrimerTurno() {
        Jugador primero = getJugadorActual();
        turnosJugador[indiceJugadorActivo] = 1;
        primero.iniciarTurno();
        if (!primero.robarCarta()) {
            establecerVictoria(getRival(), primero.getNombre() + " se quedó sin cartas para robar.");
        } else {
            registrar("Comienza el turno " + turno + " de " + primero.getNombre() + ".");
        }
    }

    public void adjuntarEnergia(PokemonEnJuego destino) throws AccionNoPermitidaException {
        validarEstadoAccion();
        if (destino == null || destino.getCarta() == null) {
            throw new AccionNoPermitidaException("Debes elegir un Pokémon válido para adjuntar energía.");
        }
        Jugador actual = getJugadorActual();
        TipoEnergia energia = actual.getEnergiaDisponible();
        actual.adjuntarEnergiaDeZona(destino);
        registrar(actual.getNombre() + " adjuntó energía " + energia + " a " + destino.getCarta().getNombre() + ".");
    }

    public void jugarEntrenador(Entrenador carta, PokemonEnJuego objetivo) throws AccionNoPermitidaException {
        validarEstadoAccion();
        if (carta == null) {
            throw new AccionNoPermitidaException("Debes elegir una carta de entrenador.");
        }
        Jugador actual = getJugadorActual();
        Jugador rival = getRival();

        List<PokemonEnJuego> objetivos = carta.objetivosPosibles(actual);
        if (!objetivos.isEmpty() && objetivo == null) {
            throw new AccionNoPermitidaException("Debes elegir un Pokémon objetivo para " + carta.getNombre() + ".");
        }

        actual.jugarEntrenador(carta, rival, objetivo);

        registrar(actual.getNombre() + " jugó " + carta.getNombre() + ":\n" + carta.obtenerInformacion());
        if (objetivo != null && objetivo.getCarta() != null) {
            registrar("Objetivo: " + objetivo.getCarta().getNombre());
        }
        verificarVictoria();
    }

    public void colocarEnBanco(Pokemon carta) throws AccionNoPermitidaException {
        validarEstadoAccion();
        if (carta == null) {
            throw new AccionNoPermitidaException("Debes elegir un Pokémon válido.");
        }
        Jugador actual = getJugadorActual();
        actual.colocarEnBanco(carta, turnosJugador[indiceJugadorActivo]);
        registrar(actual.getNombre() + " colocó en el banco a " + carta.getNombre() + ".");
    }

    public void retirar(int indiceBanco) throws AccionNoPermitidaException {
        validarEstadoAccion();
        Jugador actual = getJugadorActual();
        PokemonEnJuego activoAnterior = actual.getCampo().getActivo();
        if (activoAnterior == null || activoAnterior.getCarta() == null) {
            throw new AccionNoPermitidaException("No tienes un Pokémon activo para retirar.");
        }
        String nombreRetirado = activoAnterior.getCarta().getNombre();

        actual.retirarActivo(indiceBanco);

        PokemonEnJuego nuevoActivo = actual.getCampo().getActivo();
        String nombreNuevo = (nuevoActivo != null && nuevoActivo.getCarta() != null)
                ? nuevoActivo.getCarta().getNombre()
                : "desconocido";
        registrar(actual.getNombre() + " retiró a " + nombreRetirado + ". Ahora "
                + nombreNuevo + " es el Pokémon activo.");
    }

    public void evolucionar(PokemonEvolucion carta, PokemonEnJuego objetivo) throws AccionNoPermitidaException {
        validarEstadoAccion();
        if (carta == null || objetivo == null || objetivo.getCarta() == null) {
            throw new AccionNoPermitidaException("Debes elegir una carta de evolución y un Pokémon objetivo.");
        }
        if (turnosJugador[indiceJugadorActivo] <= 1) {
            throw new AccionNoPermitidaException("No puedes evolucionar en tu primer turno.");
        }
        Jugador actual = getJugadorActual();
        String nombreAntes = objetivo.getCarta().getNombre();

        actual.evolucionar(carta, objetivo, turnosJugador[indiceJugadorActivo]);
        registrar(actual.getNombre() + " evolucionó a " + nombreAntes + " en " + carta.getNombre() + ".");
    }

    public void atacar(Ataque ataque) throws AccionNoPermitidaException {
        validarEstadoAccion();
        if (turno == 1) {
            throw new AccionNoPermitidaException("Nadie puede atacar en el turno 1.");
        }
        if (ataque == null) {
            throw new AccionNoPermitidaException("Debes elegir un ataque.");
        }
        Jugador actual = getJugadorActual();
        Jugador rival = getRival();
        PokemonEnJuego atacante = actual.getCampo().getActivo();
        PokemonEnJuego defensor = rival.getCampo().getActivo();
        if (atacante == null || atacante.getCarta() == null || defensor == null || defensor.getCarta() == null) {
            throw new AccionNoPermitidaException("Ambos jugadores deben tener un Pokémon activo para atacar.");
        }

        int psAntes = defensor.getPsActuales();
        actual.atacar(rival, ataque);

        int danoHecho = Math.max(0, psAntes - defensor.getPsActuales());
        registrar(actual.getNombre() + " atacó: " + atacante.getCarta().getNombre() + " usó "
                + ataque.getNombre() + " y " + defensor.getCarta().getNombre() + " pierde " + danoHecho + " PS.");

        if (defensor.getCarta().getTipo().esDebilA(atacante.getCarta().getTipo())) {
            registrar("¡Es débil a ese tipo! (+20 de daño)");
        }
        if (defensor.estaDerrotado()) {
            registrar("¡" + defensor.getCarta().getNombre() + " fue derrotado! "
                    + actual.getNombre() + " gana " + defensor.getCarta().getPuntosPremio()
                    + " punto(s) de premio.");
        }

        verificarVictoria();
    }

    public void terminarTurno() throws AccionNoPermitidaException {
        validarEstadoAccion();

        Jugador anterior = getJugadorActual();
        registrar(anterior.getNombre() + " terminó su turno.");

        indiceJugadorActivo = 1 - indiceJugadorActivo;
        turnosJugador[indiceJugadorActivo]++;
        if (indiceJugadorActivo == indicePrimerJugador) {
            turno++;
        }

        Jugador siguiente = getJugadorActual();
        siguiente.iniciarTurno();
        if (!siguiente.robarCarta()) {
            establecerVictoria(getRival(), siguiente.getNombre() + " no tiene cartas para robar.");
        } else {
            registrar("Turno " + turno + " - " + siguiente.getNombre() + ".");
        }
    }

    public String rendirse() {
        if (ganador != null) {
            return "La partida ya terminó.";
        }
        Jugador actual = getJugadorActual();
        Jugador rival = getRival();
        establecerVictoria(rival, actual.getNombre() + " se rindió.");
        return null;
    }

    public Jugador getJugadorQueDebeReemplazar() {
        for (Jugador j : jugadores) {
            if (j.necesitaReemplazo()) {
                return j;
            }
        }
        return null;
    }

    public void reemplazarActivo(int indiceBanco) throws AccionNoPermitidaException {
        Jugador j = getJugadorQueDebeReemplazar();
        if (j == null) {
            throw new AccionNoPermitidaException("Ningún jugador necesita reemplazar su Pokémon activo.");
        }
        if (!j.reemplazarActivo(indiceBanco)) {
            throw new AccionNoPermitidaException("Debes elegir un Pokémon válido del banco.");
        }
        PokemonEnJuego nuevo = j.getCampo().getActivo();
        String nombreNuevo = (nuevo != null && nuevo.getCarta() != null)
                ? nuevo.getCarta().getNombre()
                : "Pokémon";
        registrar(j.getNombre() + " puso a " + nombreNuevo + " como Pokémon activo.");
    }

    public boolean verificarVictoria() {
        if (ganador != null) {
            return true;
        }
        for (int i = 0; i < 2; i++) {
            Jugador j = jugadores[i];
            Jugador otro = jugadores[1 - i];
            if (j.getPuntosPremio() >= PUNTOS_PARA_GANAR) {
                establecerVictoria(j, j.getNombre() + " alcanzó " + PUNTOS_PARA_GANAR + " puntos de premio.");
                return true;
            }
            if (!otro.getCampo().tienePokemonEnJuego()) {
                establecerVictoria(j, otro.getNombre() + " se quedó sin Pokémon en juego.");
                return true;
            }
        }
        return false;
    }

    private void validarEstadoAccion() throws AccionNoPermitidaException {
        if (ganador != null) {
            throw new AccionNoPermitidaException("La partida ya terminó.");
        }
        if (getJugadorQueDebeReemplazar() != null) {
            throw new AccionNoPermitidaException("Primero se debe elegir un Pokémon activo de reemplazo.");
        }
    }

    private void establecerVictoria(Jugador jugadorGanador, String motivo) {
        if (this.ganador != null) {
            return;
        }
        this.ganador = jugadorGanador;
        this.motivoVictoria = motivo;
        registrar(motivo);
    }
}