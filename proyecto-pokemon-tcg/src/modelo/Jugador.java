package modelo;

import java.util.ArrayList;
import java.util.List;
import modelo.excepciones.AccionNoPermitidaException;

public class Jugador {
    private static final int ManoInicial = 5;

    private String nombre;
    private Mazo mazo;
    private List<Carta> mano;
    private Campo campo;
    private int puntosPremio;
    private TipoEnergia tipoZona;
    private TipoEnergia energiaDisponible;
    private boolean yaUsoSoporte;
    private boolean yaAtaco;

    public Jugador(String nombre, Mazo mazo, TipoEnergia tipoZona) {
        this.nombre = nombre;
        this.mazo = mazo;
        this.tipoZona = tipoZona;
        this.mano = new ArrayList<>();
        this.campo = new Campo();
        this.puntosPremio = 0;
        this.energiaDisponible = null;
        this.yaUsoSoporte = false;
        this.yaAtaco = false;
    }

    static Jugador reconstruir(
            String nombre,
            Mazo mazo,
            List<Carta> mano,
            PokemonEnJuego activo,
            List<PokemonEnJuego> banco,
            int puntosPremio,
            TipoEnergia tipoZona,
            TipoEnergia energiaDisponible,
            boolean yaUsoSoporte,
            boolean yaAtaco) {
        Jugador j = new Jugador(nombre, mazo, tipoZona);
        j.mano.clear();
        if (mano != null) {
            j.mano.addAll(mano);
        }
        if (activo != null) {
            j.campo.setActivo(activo);
        }
        if (banco != null) {
            for (PokemonEnJuego p : banco) {
                if (p != null) {
                    j.campo.colocarEnBanco(p);
                }
            }
        }
        j.puntosPremio = puntosPremio;
        j.energiaDisponible = energiaDisponible;
        j.yaUsoSoporte = yaUsoSoporte;
        j.yaAtaco = yaAtaco;
        return j;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Carta> getMano() {
        return new ArrayList<>(mano);
    }

    public boolean getYaUsoSoporte() {
        return yaUsoSoporte;
    }

    public boolean getYaAtaco() {
        return yaAtaco;
    }

    public void agregarAMano(Carta carta) {
        mano.add(carta);
    }

    public void descartarMano() {
        mano.clear();
    }

    public Campo getCampo() {
        return campo;
    }

    public Mazo getMazo() {
        return mazo;
    }

    public int getPuntosPremio() {
        return puntosPremio;
    }

    public TipoEnergia getTipoZona() {
        return tipoZona;
    }

    public TipoEnergia getEnergiaDisponible() {
        return energiaDisponible;
    }

    public void iniciarTurno() {
        yaUsoSoporte = false;
        yaAtaco = false;
        energiaDisponible = tipoZona;

        if (campo.getActivo() != null) {
            campo.getActivo().reiniciarEfectosTurno();
        }
        for (PokemonEnJuego p : campo.getBanco()) {
            p.reiniciarEfectosTurno();
        }
    }

    public boolean robarCarta() {
        if (mazo.estaVacio()) {
            return false;
        }
        mano.add(mazo.robar());
        return true;
    }

    public void adjuntarEnergiaDeZona(PokemonEnJuego destino) throws AccionNoPermitidaException {
        if (energiaDisponible == null) {
            throw new AccionNoPermitidaException("Ya usaste la energía de zona de este turno.");
        }
        if (destino == null) {
            throw new AccionNoPermitidaException("Debes elegir un Pokémon destino.");
        }
        boolean esPropio = destino == campo.getActivo() || campo.getBanco().contains(destino);
        if (!esPropio) {
            throw new AccionNoPermitidaException("Solo puedes adjuntar energía a uno de tus Pokémon.");
        }
        destino.adjuntarEnergia(energiaDisponible);
        energiaDisponible = null;
    }

    public void jugarEntrenador(Entrenador c, Jugador rival) throws AccionNoPermitidaException {
        jugarEntrenador(c, rival, null);
    }

    public boolean puedeJugarEntrenador(Entrenador c) {
        return mano.contains(c) && !(c.esSoporte() && yaUsoSoporte);
    }

    public void jugarEntrenador(Entrenador c, Jugador rival, PokemonEnJuego objetivo)
            throws AccionNoPermitidaException {
        if (c == null || !mano.contains(c)) {
            throw new AccionNoPermitidaException("Esa carta no está en tu mano.");
        }
        if (c.esSoporte() && yaUsoSoporte) {
            throw new AccionNoPermitidaException("Ya jugaste una carta de Soporte en este turno.");
        }

        boolean seJugo = c.activar(this, rival, objetivo);
        if (!seJugo) {
            throw new AccionNoPermitidaException(
                    "No se cumplen las condiciones para jugar " + c.getNombre() + ".");
        }

        if (c.esSoporte()) {
            yaUsoSoporte = true;
        }
        mano.remove(c);
    }

    public void colocarEnBanco(Pokemon c, int turnoPropioActual) throws AccionNoPermitidaException {
        if (c == null || !mano.contains(c)) {
            throw new AccionNoPermitidaException("Esa carta no está en tu mano.");
        }
        if (!c.esBasico()) {
            throw new AccionNoPermitidaException(c.getNombre() + " no es un Pokémon básico.");
        }
        if (!campo.hayEspacioEnBanco()) {
            throw new AccionNoPermitidaException("Tu banco está lleno.");
        }
        campo.colocarEnBanco(new PokemonEnJuego(c, turnoPropioActual));
        mano.remove(c);
    }

    public void evolucionar(PokemonEvolucion carta, PokemonEnJuego objetivo, int turnoPropioActual)
            throws AccionNoPermitidaException {
        if (turnoPropioActual <= 1) {
            throw new AccionNoPermitidaException("No puedes evolucionar en tu primer turno.");
        }
        if (carta == null || !mano.contains(carta)) {
            throw new AccionNoPermitidaException("Esa carta no está en tu mano.");
        }
        boolean esPropio = objetivo != null
                && (objetivo == campo.getActivo() || campo.getBanco().contains(objetivo));
        if (!esPropio) {
            throw new AccionNoPermitidaException("Debes elegir uno de tus Pokémon en juego.");
        }
        if (!carta.getEvolucionaDe().equals(objetivo.getCarta().getNombre())) {
            throw new AccionNoPermitidaException(
                    carta.getNombre() + " solo evoluciona de " + carta.getEvolucionaDe() + ".");
        }
        if (objetivo.getTurnoEntrada() == turnoPropioActual) {
            throw new AccionNoPermitidaException(
                    "No puedes evolucionar un Pokémon que entró en juego este turno.");
        }
        if (objetivo.getUltimoTurnoEvolucion() == turnoPropioActual) {
            throw new AccionNoPermitidaException("Ese Pokémon ya evolucionó este turno.");
        }

        objetivo.evolucionar(carta, turnoPropioActual);
        mano.remove(carta);
    }

    public void retirarActivo(int indiceBanco) throws AccionNoPermitidaException {
        PokemonEnJuego activo = campo.getActivo();
        if (activo == null) {
            throw new AccionNoPermitidaException("No tienes un Pokémon activo para retirar.");
        }
        if (indiceBanco < 0 || indiceBanco >= campo.getBanco().size()) {
            throw new AccionNoPermitidaException("Debes elegir un Pokémon válido del banco.");
        }
        int costo = activo.getCostoRetiradaActual();
        if (activo.getTotalEnergias() < costo) {
            throw new AccionNoPermitidaException(
                    activo.getCarta().getNombre() + " necesita " + costo + " energía(s) para retirarse.");
        }
        activo.descartarEnergias(costo);
        campo.intercambiarActivo(indiceBanco);
    }

    public void atacar(Jugador rival, Ataque ataque) throws AccionNoPermitidaException {
        PokemonEnJuego atacante = campo.getActivo();
        PokemonEnJuego defensor = rival.getCampo().getActivo();

        if (yaAtaco) {
            throw new AccionNoPermitidaException("Ya atacaste en este turno.");
        }
        if (atacante == null || defensor == null) {
            throw new AccionNoPermitidaException(
                    "Debe haber un Pokémon activo en ambos lados para atacar.");
        }
        if (ataque == null || !atacante.getCarta().getAtaques().contains(ataque)) {
            throw new AccionNoPermitidaException(
                    atacante.getCarta().getNombre() + " no conoce ese ataque.");
        }
        if (!ataque.puedeUsarse(atacante.getEnergias())) {
            throw new AccionNoPermitidaException(
                    atacante.getCarta().getNombre() + " no tiene la energía necesaria para "
                    + ataque.getNombre() + ".");
        }

        int dano = ataque.getDano();
        if (defensor.getCarta().getTipo().esDebilA(atacante.getCarta().getTipo())) {
            dano += 20;
        }
        defensor.recibirDano(dano);
        yaAtaco = true;

        if (defensor.estaDerrotado()) {
            sumarPuntos(defensor.getCarta().getPuntosPremio());
            rival.getCampo().eliminarActivo();
        }
    }

    public void sumarPuntos(int n) {
        puntosPremio += n;
    }

    public boolean tieneBasicoEnMano() {
        for (Carta c : mano) {
            if (c instanceof Pokemon && ((Pokemon) c).esBasico()) {
                return true;
            }
        }
        return false;
    }

    public void hacerMulligan() {
        mazo.devolverCartas(mano);
        mano.clear();
        mazo.barajar();
        for (int i = 0; i < ManoInicial; i++) {
            robarCarta();
        }
    }

    public boolean colocarActivoDesdeMano(Pokemon c, int turnoPropioActual) {
        if (!mano.contains(c) || !c.esBasico() || campo.getActivo() != null) {
            return false;
        }
        campo.setActivo(new PokemonEnJuego(c, turnoPropioActual));
        mano.remove(c);
        return true;
    }

    public boolean necesitaReemplazo() {
        return campo.getActivo() == null && campo.tienePokemonEnJuego();
    }

    public boolean reemplazarActivo(int indiceBanco) {
        if (campo.getActivo() != null) {
            return false;
        }
        if (indiceBanco < 0 || indiceBanco >= campo.getBanco().size()) {
            return false;
        }
        campo.promoverDelBanco(indiceBanco);
        return true;
    }
}