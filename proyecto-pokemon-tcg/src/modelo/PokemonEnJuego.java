
package modelo;

import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;

public class PokemonEnJuego {
    private Pokemon carta;
    private int psActuales;
    private final EnumMap<TipoEnergia, Integer> energias;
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

    PokemonEnJuego(
            Pokemon carta,
            int psActuales,
            Map<TipoEnergia, Integer> energiasGuardadas,
            int reduccionRetirada,
            int turnoEntrada,
            int ultimoTurnoEvolucion) {
        this.carta = carta;
        this.psActuales = psActuales;
        this.energias = new EnumMap<>(TipoEnergia.class);
        if (energiasGuardadas != null) {
            for (Map.Entry<TipoEnergia, Integer> entry : energiasGuardadas.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null && entry.getValue() > 0) {
                    this.energias.put(entry.getKey(), entry.getValue());
                }
            }
        }
        this.reduccionRetirada = reduccionRetirada;
        this.turnoEntrada = turnoEntrada;
        this.ultimoTurnoEvolucion = ultimoTurnoEvolucion;
    }

    public Pokemon getCarta() {
        return carta;
    }

    public int getPsActuales() {
        return psActuales;
    }

    public Map<TipoEnergia, Integer> getEnergias() {
        return new EnumMap<>(energias);
    }

    public int getTotalEnergias() {
        int total = 0;
        for (int cantidad : energias.values()) {
            total += cantidad;
        }
        return total;
    }

    public int getReduccionRetirada() {
        return reduccionRetirada;
    }

    public int getTurnoEntrada() {
        return turnoEntrada;
    }

    public int getUltimoTurnoEvolucion() {
        return ultimoTurnoEvolucion;
    }

    public void recibirDano(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("El daño no puede ser negativo.");
        }
        psActuales = Math.max(0, psActuales - cantidad);
    }

    public void curar(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("La curación no puede ser negativa.");
        }
        psActuales = (int) Math.min(
                carta.getPsMaximos(),
                (long) psActuales + cantidad);
    }

    public void adjuntarEnergia(TipoEnergia tipo) {
        if (tipo == null) {
            return;
        }
        energias.put(tipo, energias.getOrDefault(tipo, 0) + 1);
    }

    public void descartarEnergias(int cantidad) {
        if (cantidad <= 0 || energias.isEmpty()) {
            return;
        }
        int porDescartar = Math.min(cantidad, getTotalEnergias());
        Iterator<Map.Entry<TipoEnergia, Integer>> it = energias.entrySet().iterator();
        while (it.hasNext() && porDescartar > 0) {
            Map.Entry<TipoEnergia, Integer> entry = it.next();
            int actual = entry.getValue();
            if (actual <= porDescartar) {
                porDescartar -= actual;
                it.remove();
            } else {
                entry.setValue(actual - porDescartar);
                porDescartar = 0;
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
