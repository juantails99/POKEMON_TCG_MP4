
package modelo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import modelo.excepciones.AccionNoPermitidaException;

public class Partida {
    public static final int PUNTOS_PARA_GANAR = 3;
    private static final int MAX_REGISTRO = 50;

    private final Jugador[] jugadores;
    private final int[] turnosJugador;
    private final Deque<String> registro;
    private int turno;
    private int indiceJugadorActivo;
    private Jugador ganador;
    private String motivoVictoria;
    private final Random random = new Random();
    private int indicePrimerJugador;

    public Partida(Jugador j1, Jugador j2) {
        if (j1 == null || j2 == null || j1 == j2) {
            throw new IllegalArgumentException(
                    "La partida necesita dos jugadores diferentes y válidos.");
        }
        this.jugadores = new Jugador[] { j1, j2 };
        this.turnosJugador = new int[] { 0, 0 };
        this.registro = new ArrayDeque<>();
        this.turno = 1;
        this.ganador = null;
        this.motivoVictoria = null;
        this.indicePrimerJugador = random.nextInt(2);
        this.indiceJugadorActivo = indicePrimerJugador;
    }

    static Partida reconstruir(
            Jugador j1,
            Jugador j2,
            int turno,
            int indiceJugadorActivo,
            int indicePrimerJugador,
            int turnoJ1,
            int turnoJ2,
            Jugador ganador,
            String motivoVictoria,
            List<String> eventosGuardados) {
        Partida p = new Partida(j1, j2);
        p.jugadores[0] = j1;
        p.jugadores[1] = j2;
        p.turno = turno;
        p.indiceJugadorActivo = indiceJugadorActivo;
        p.indicePrimerJugador = indicePrimerJugador;
        p.turnosJugador[0] = turnoJ1;
        p.turnosJugador[1] = turnoJ2;
        p.ganador = ganador;
        p.motivoVictoria = motivoVictoria;
        p.registro.clear();
        if (eventosGuardados != null) {
            for (String ev : eventosGuardados) {
                if (ev != null) {
                    p.registrar(ev);
                }
            }
        }
        return p;
    }

    public Jugador[] getJugadores() {
        return new Jugador[] { jugadores[0], jugadores[1] };
    }

    public int[] getTurnosJugador() {
        return new int[] { turnosJugador[0], turnosJugador[1] };
    }

    public int getIndiceJugadorActivo() {
        return indiceJugadorActivo;
    }

    public int getIndicePrimerJugador() {
        return indicePrimerJugador;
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
        if (evento == null) {
            return;
        }
        while (registro.size() >= MAX_REGISTRO) {
            registro.pollFirst();
        }
        registro.addLast(evento);
    }

    private void validarPartidaEnCurso(boolean exigirSinReemplazo) throws AccionNoPermitidaException {
        if (ganador != null) {
            throw new AccionNoPermitidaException("La partida ya terminó.");
        }
        if (exigirSinReemplazo && getJugadorQueDebeReemplazar() != null) {
            throw new AccionNoPermitidaException(
                    "Primero se debe elegir un Pokémon activo de reemplazo.");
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

    public void colocarActivoInicial(Jugador jugador, Pokemon pokemon) throws AccionNoPermitidaException {
        if (jugador == null || pokemon == null) {
            throw new AccionNoPermitidaException("Debes elegir un Pokémon básico.");
        }
        if (jugador != jugadores[0] && jugador != jugadores[1]) {
            throw new AccionNoPermitidaException(
                    "Ese jugador no pertenece a esta partida.");
        }
        int turnoPropio = (jugador == jugadores[0]) ? turnosJugador[0] : turnosJugador[1];
        if (!jugador.colocarActivoDesdeMano(pokemon, turnoPropio)) {
            throw new AccionNoPermitidaException(
                    "No puedes colocar " + pokemon.getNombre() + " como Pokémon activo.");
        }
        registrar(jugador.getNombre() + " colocó a " + pokemon.getNombre()
                + " como Pokémon activo inicial.");
    }

    public void iniciarPrimerTurno() {
        if (turnosJugador[0] != 0 || turnosJugador[1] != 0) {
            throw new IllegalStateException("El primer turno ya fue iniciado.");
        }
        if (jugadores[0].getCampo().getActivo() == null
                || jugadores[1].getCampo().getActivo() == null) {
            throw new IllegalStateException(
                    "Ambos jugadores deben tener un Pokémon activo.");
        }
        Jugador primero = getJugadorActual();
        turnosJugador[indiceJugadorActivo] = 1;
        primero.iniciarTurno();
        if (!primero.robarCarta()) {
            ganador = getRival();
            motivoVictoria = primero.getNombre() + " se quedó sin cartas para robar.";
            registrar(motivoVictoria);
        } else {
            registrar("Comienza el turno " + turno + " de " + primero.getNombre() + ".");
        }
    }

    public void adjuntarEnergia(PokemonEnJuego destino) throws AccionNoPermitidaException {
        validarPartidaEnCurso(true);
        Jugador actual = getJugadorActual();
        TipoEnergia energia = actual.getEnergiaDisponible();
        actual.adjuntarEnergiaDeZona(destino);
        registrar(actual.getNombre() + " adjuntó energía " + energia + " a "
                + destino.getCarta().getNombre() + ".");
    }

    public void jugarEntrenador(Entrenador carta, PokemonEnJuego objetivo)
            throws AccionNoPermitidaException {
        validarPartidaEnCurso(true);
        if (carta == null) {
            throw new AccionNoPermitidaException("Debes elegir una carta de entrenador.");
        }
        Jugador actual = getJugadorActual();
        Jugador rival = getRival();

        List<PokemonEnJuego> objetivos = carta.objetivosPosibles(actual);
        if (!objetivos.isEmpty() && objetivo == null) {
            throw new AccionNoPermitidaException(
                    "Debes elegir un Pokémon objetivo para " + carta.getNombre() + ".");
        }

        actual.jugarEntrenador(carta, rival, objetivo);

        registrar(actual.getNombre() + " jugó " + carta.getNombre() + ":\n"
                + carta.obtenerInformacion());
        if (objetivo != null) {
            registrar("Objetivo: " + objetivo.getCarta().getNombre());
        }
        verificarVictoria();
    }

    public void colocarEnBanco(Pokemon carta) throws AccionNoPermitidaException {
        validarPartidaEnCurso(true);
        Jugador actual = getJugadorActual();
        actual.colocarEnBanco(carta, turnosJugador[indiceJugadorActivo]);
        registrar(actual.getNombre() + " colocó en el banco a " + carta.getNombre() + ".");
    }

    public void retirar(int indiceBanco) throws AccionNoPermitidaException {
        validarPartidaEnCurso(true);
        Jugador actual = getJugadorActual();
        PokemonEnJuego activoAnterior = actual.getCampo().getActivo();
        String nombreRetirado = activoAnterior != null ? activoAnterior.getCarta().getNombre() : "";

        actual.retirarActivo(indiceBanco);
        registrar(actual.getNombre() + " retiró a " + nombreRetirado + ". Ahora "
                + actual.getCampo().getActivo().getCarta().getNombre() + " es el Pokémon activo.");
    }

    public void evolucionar(PokemonEvolucion carta, PokemonEnJuego objetivo)
            throws AccionNoPermitidaException {
        validarPartidaEnCurso(true);
        if (carta == null || objetivo == null) {
            throw new AccionNoPermitidaException(
                    "Debes elegir una carta de evolución y un Pokémon objetivo.");
        }
        if (turnosJugador[indiceJugadorActivo] <= 1) {
            throw new AccionNoPermitidaException("No puedes evolucionar en tu primer turno.");
        }
        Jugador actual = getJugadorActual();
        String nombreAntes = objetivo.getCarta().getNombre();

        actual.evolucionar(carta, objetivo, turnosJugador[indiceJugadorActivo]);
        registrar(actual.getNombre() + " evolucionó a " + nombreAntes + " en "
                + carta.getNombre() + ".");
    }

    public void atacar(Ataque ataque) throws AccionNoPermitidaException {
        validarPartidaEnCurso(true);
        if (turno == 1) {
            throw new AccionNoPermitidaException("Nadie puede atacar en el turno 1.");
        }
        Jugador actual = getJugadorActual();
        Jugador rival = getRival();
        PokemonEnJuego atacante = actual.getCampo().getActivo();
        PokemonEnJuego defensor = rival.getCampo().getActivo();
        int psAntes = defensor != null ? defensor.getPsActuales() : 0;

        actual.atacar(rival, ataque);

        int danoHecho = psAntes - defensor.getPsActuales();
        registrar(actual.getNombre() + " atacó: " + atacante.getCarta().getNombre() + " usó "
                + ataque.getNombre() + " y " + defensor.getCarta().getNombre()
                + " pierde " + danoHecho + " PS.");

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
        validarPartidaEnCurso(true);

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
            ganador = getRival();
            motivoVictoria = siguiente.getNombre() + " no tiene cartas para robar.";
            registrar(motivoVictoria);
        } else {
            registrar("Turno " + turno + " - " + siguiente.getNombre() + ".");
        }
    }

    public void rendirse() throws AccionNoPermitidaException {
        validarPartidaEnCurso(false);
        Jugador actual = getJugadorActual();
        Jugador rival = getRival();
        ganador = rival;
        motivoVictoria = actual.getNombre() + " se rindió.";
        registrar(motivoVictoria);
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
            throw new AccionNoPermitidaException(
                    "Ningún jugador necesita reemplazar su Pokémon activo.");
        }
        if (!j.reemplazarActivo(indiceBanco)) {
            throw new AccionNoPermitidaException("Debes elegir un Pokémon válido del banco.");
        }
        registrar(j.getNombre() + " puso a " + j.getCampo().getActivo().getCarta().getNombre()
                + " como Pokémon activo.");
    }

    public boolean verificarVictoria() {
        for (int i = 0; i < 2; i++) {
            Jugador j = jugadores[i];
            Jugador otro = jugadores[1 - i];
            if (j.getPuntosPremio() >= PUNTOS_PARA_GANAR) {
                ganador = j;
                motivoVictoria = j.getNombre() + " alcanzó " + PUNTOS_PARA_GANAR
                        + " puntos de premio.";
                registrar(motivoVictoria);
                return true;
            }
            if (!otro.getCampo().tienePokemonEnJuego()) {
                ganador = j;
                motivoVictoria = otro.getNombre() + " se quedó sin Pokémon en juego.";
                registrar(motivoVictoria);
                return true;
            }
        }
        return false;
    }
}
