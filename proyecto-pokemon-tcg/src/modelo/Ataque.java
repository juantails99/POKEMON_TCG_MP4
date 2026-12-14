package modelo;

import java.util.Map;

public class Ataque {
    private final String nombre;
    private final TipoEnergia tipoEnergia;
    private final byte costo;
    private final short dano;

    public Ataque(String nombre, TipoEnergia tipoEnergia, byte costo, short dano) {
        this.nombre = nombre;
        this.tipoEnergia = tipoEnergia;
        this.costo = costo;
        this.dano = dano;
    }

    public String getNombre() {
        return nombre;
    }

    public byte getCosto() {
        return costo;
    }

    public TipoEnergia getTipoEnergia() {
        return tipoEnergia;
    }

    public short getDano() {
        return dano;
    }

    public boolean puedeUsarse(Map<TipoEnergia, Integer> energiasAgregadas) {
        if (energiasAgregadas == null) {
            return costo <= 0;
        }
        if (tipoEnergia == TipoEnergia.Incoloro) {
            int total = 0;
            for (int cantidad : energiasAgregadas.values()) {
                total += cantidad;
            }
            return total >= costo;
        }
        int acorde = energiasAgregadas.getOrDefault(tipoEnergia, 0);
        return acorde >= costo;
    }
}