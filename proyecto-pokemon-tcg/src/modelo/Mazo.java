package modelo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import modelo.excepciones.MazoInvalidoException;

public class Mazo {
    private final Deque<Carta> cartas;

    public Mazo() {
        this.cartas = new ArrayDeque<>();
    }

    static Mazo desdeListaOrdenada(List<Carta> listaCartas) {
        Mazo mazo = new Mazo();
        if (listaCartas != null) {
            for (Carta c : listaCartas) {
                if (c != null) {
                    mazo.cartas.addLast(c);
                }
            }
        }
        return mazo;
    }

    public List<Carta> getCartasEnOrden() {
        return new ArrayList<>(cartas);
    }

    public void agregar(Carta carta) {
        if (carta != null) {
            cartas.addLast(carta);
        }
    }

    public void barajar() {
        List<Carta> lista = new ArrayList<>(cartas);
        Random azar = new Random();
        for (int i = lista.size() - 1; i > 0; i--) {
            int j = azar.nextInt(i + 1);
            Carta temporal = lista.get(i);
            lista.set(i, lista.get(j));
            lista.set(j, temporal);
        }
        cartas.clear();
        for (Carta c : lista) {
            cartas.addLast(c);
        }
    }

    public Carta robar() {
        if (cartas.isEmpty()) {
            return null;
        }
        return cartas.pollFirst();
    }

    public Pokemon buscarBasico() {
        List<Carta> lista = new ArrayList<>(cartas);
        for (int i = 0; i < lista.size(); i++) {
            Carta c = lista.get(i);
            if (c instanceof Pokemon p && p.esBasico()) {
                lista.remove(i);
                cartas.clear();
                for (Carta rest : lista) {
                    cartas.addLast(rest);
                }
                return p;
            }
        }
        return null;
    }

    public void devolverCartas(List<Carta> devueltas) {
        if (devueltas == null) {
            return;
        }
        for (Carta c : devueltas) {
            if (c != null) {
                cartas.addLast(c);
            }
        }
    }

    public void validar() throws MazoInvalidoException {
        if (cartas.size() != 20) {
            throw new MazoInvalidoException("El mazo debe tener exactamente 20 cartas (tiene " + cartas.size() + ").");
        }

        Map<String, Integer> conteoPorNombre = new HashMap<>();
        int basicos = 0;

        for (Carta c : cartas) {
            if (c == null) {
                throw new MazoInvalidoException("El mazo contiene una carta nula.");
            }
            String clave = c.getNombre().toLowerCase();
            int copias = conteoPorNombre.getOrDefault(clave, 0) + 1;
            if (copias > 2) {
                throw new MazoInvalidoException("No se pueden tener más de 2 copias de " + c.getNombre() + ".");
            }
            conteoPorNombre.put(clave, copias);

            if (c instanceof Pokemon p && p.esBasico()) {
                basicos++;
            }
        }

        if (basicos < 6) {
            throw new MazoInvalidoException("El mazo debe contener al menos 6 Pokémon básicos.");
        }
    }

    public boolean estaVacio() {
        return cartas.isEmpty();
    }

    public int cantidadCartas() {
        return cartas.size();
    }
}