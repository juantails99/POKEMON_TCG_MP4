package modelo;

import java.util.ArrayList;
import java.util.List;

public class PokemonEnJuego {
    private Pokemon carta;
    private int psActuales;
    private List<TipoEnergia> energias;
    private int reduccionRetirada;
    private int turnoEntrada;
    private int ultimoTurnoEvolucion;

    public PokemonEnJuego(Pokemon carta, int turnoEntrada) {
        this.carta = carta;
        this.psActuales = carta.getPsMaximos();
        this.energias = new ArrayList<>();
        this.reduccionRetirada = 0;
        this.turnoEntrada = turnoEntrada;
        this.ultimoTurnoEvolucion = 0;
    }

    public Pokemon getCarta() {
        return carta;
    }

    public int getPsActuales() {
        return psActuales;
    }

    public List<TipoEnergia> getEnergias() {
        return new ArrayList<>(energias);
    }

    public int getTurnoEntrada() {
        return turnoEntrada;
    }

    public int getUltimoTurnoEvolucion() {
        return ultimoTurnoEvolucion;
    }

    public void recibirDano(int cantidad) {
        psActuales = Math.max(0, psActuales - cantidad);
    }

    public void curar(int cantidad) {
        psActuales = Math.min(carta.getPsMaximos(), psActuales + cantidad);
    }

    public void adjuntarEnergia(TipoEnergia tipo) {
        energias.add(tipo);
    }

    public void descartarEnergias(int cantidad) {
        int aDescartar = Math.min(cantidad, energias.size());
        for (int i = 0; i < aDescartar; i++) {
            energias.remove(0);
        }
    }

    public boolean estaDerrotado() {
        return psActuales <= 0;
    }

    public int getCostoRetiradaActual() {
        return Math.max(0, carta.getCostoRetirada() - reduccionRetirada);
    }

    public void aplicarTurbo() {
        reduccionRetirada++;
    }

    public void reiniciarEfectosTurno() {
        reduccionRetirada = 0;
    }

    public void evolucionar(PokemonEvolucion cartaNueva, int turnoPropioActual) {
        int danoAcumulado = Math.max(0, carta.getPsMaximos() - psActuales);
        carta = cartaNueva;
        psActuales = Math.max(0, cartaNueva.getPsMaximos() - danoAcumulado);
        ultimoTurnoEvolucion = turnoPropioActual;
    }
}