package modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import modelo.excepciones.MazoInvalidoException;

public class Mazo {
    private List<Carta> mazo;

    public Mazo() {
        this.mazo = new ArrayList<>();
    }

    public void agregar(Carta carta) {
        mazo.add(carta);
    }

    public void barajar() {
        Random azar = new Random();
        for (int i = mazo.size() - 1; i > 0; i--) {
            int j = azar.nextInt(i + 1);
            Carta temporal = mazo.get(i);
            mazo.set(i, mazo.get(j));
            mazo.set(j, temporal);
        }
    }

    public Carta robar() {
        if (mazo.isEmpty()) {
            return null;
        }
        return mazo.remove(0);
    }

    public Pokemon buscarBasico() {
        for (int i = 0; i < mazo.size(); i++) {
            if (mazo.get(i) instanceof Pokemon && ((Pokemon) mazo.get(i)).esBasico()) {
                return (Pokemon) mazo.remove(i);
            }
        }
        return null;
    }

    public void devolverCartas(List<Carta> cartas) {
        mazo.addAll(cartas);
    }

    public void validar() throws MazoInvalidoException {
        if (mazo == null || mazo.size() != 20) {
            throw new MazoInvalidoException("te faltan o te sobran cartas wachin");
        }

        int basicos = 0;
        for (int i = 0; i < mazo.size(); i++) {
            Carta actual = mazo.get(i);
            if (actual == null) {
                throw new MazoInvalidoException("El mazo contiene cartas nulas.");
            }

            int copias = 0;
            for (int j = 0; j < mazo.size(); j++) {
                Carta otra = mazo.get(j);
                if (otra != null && actual.getNombre().equalsIgnoreCase(otra.getNombre())) {
                    copias++;
                }
            }
            if (copias > 2) {
                throw new MazoInvalidoException("OE! recuerde que no se pueden tener mas de 2 copias de la misma carta");
            }

            if (actual instanceof Pokemon && ((Pokemon) actual).esBasico()) {
                basicos++;
            }
        }

        if (basicos < 6) {
            throw new MazoInvalidoException("El mazo debe contener al menos 6 pokemones basicos");
        }
    }

    public boolean estaVacio() {
        return mazo.isEmpty();
    }

    public int cantidadCartas() {
        return mazo.size();
    }
}