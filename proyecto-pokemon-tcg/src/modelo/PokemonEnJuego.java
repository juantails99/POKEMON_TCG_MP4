package modelo;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class PokemonEnJuego {
    private Pokemon carta;
    private int psActuales;
    private final Map<TipoEnergia, Integer> energias;
    private int reduccionRetirada;
    private int turnoEntrada;
    private int ultimoTurnoEvolucion;

    public PokemonEnJuego(Pokemon carta, int turnoEntrada) {
        this.carta = carta;
        this.psActuales = carta.getPsMaximos();
        this.energias = new EnumMap<>(TipoEnergia.class);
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

    public Map<TipoEnergia, Integer> getEnergias() {
        return Collections.unmodifiableMap(new EnumMap<>(energias));
    }

    public int getCantidadEnergias(TipoEnergia tipo) {
        if (tipo == null) {
            return 0;
        }
        return energias.getOrDefault(tipo, 0);
    }

    public int getTotalEnergias() {
        int total = 0;
        for (int cantidad : energias.values()) {
            total += cantidad;
        }
        return total;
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
        if (tipo == null) {
            return;
        }
        energias.put(tipo, energias.getOrDefault(tipo, 0) + 1);
    }

    public void descartarEnergias(int cantidad) {
        int restantes = Math.min(Math.max(0, cantidad), getTotalEnergias());
        for (TipoEnergia tipo : TipoEnergia.values()) {
            if (restantes == 0) {
                break;
            }
            int actual = energias.getOrDefault(tipo, 0);
            if (actual > 0) {
                int quitar = Math.min(actual, restantes);
                int nuevoConteo = actual - quitar;
                if (nuevoConteo > 0) {
                    energias.put(tipo, nuevoConteo);
                } else {
                    energias.remove(tipo);
                }
                restantes -= quitar;
            }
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