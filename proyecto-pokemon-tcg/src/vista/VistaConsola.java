package vista;

import controlador.ControladorPartida;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import modelo.Ataque;
import modelo.Campo;
import modelo.Carta;
import modelo.Entrenador;
import modelo.Jugador;
import modelo.Pokemon;
import modelo.PokemonEnJuego;
import modelo.PokemonEvolucion;
import modelo.TipoEnergia;

public class VistaConsola implements VistaJuego {

    private final ControladorPartida controlador;
    private final Scanner scanner;

    public VistaConsola(Scanner scanner) {
        if (scanner == null) {
            throw new IllegalArgumentException("El lector Scanner no puede ser nulo.");
        }
        this.scanner = scanner;
        this.controlador = new ControladorPartida(this);
    }

    @Override
    public void iniciar() {
        System.out.println("=== POKEMON TCG - MODO CONSOLA ===");
        boolean cargada = menuInicioConsola();
        if (!cargada) {
            configurarYArrancarPartida();
            prepararActivosIniciales();
            actualizar();
        }
        cicloJuego();
    }

    private boolean menuInicioConsola() {
        while (!controlador.hayPartida()) {
            System.out.println("1. Nueva partida");
            System.out.println("2. Cargar partida guardada");
            int op = leerOpcion(1, 2);
            if (op == 1) {
                return false;
            }
            List<String> guardadas = controlador.getPartidasGuardadas();
            if (guardadas.isEmpty()) {
                mostrarError("No se encontraron partidas guardadas.");
                continue;
            }
            int idx = seleccionarOpcion("Selecciona el numero de partida a cargar:", guardadas, true);
            if (idx >= 0) {
                if (controlador.cargarPartida(guardadas.get(idx))) {
                    return true;
                }
            }
        }
        return true;
    }

    private void configurarYArrancarPartida() {
        while (!controlador.hayPartida()) {
            String nombre1 = leerTexto("Nombre del Jugador 1:");
            SeleccionMazo sel1 = pedirMazoJugador(1, nombre1);

            String nombre2 = leerTexto("Nombre del Jugador 2:");
            SeleccionMazo sel2 = pedirMazoJugador(2, nombre2);

            String error = controlador.iniciarPartida(
                    nombre1, sel1.tipoMazo, sel1.cartasPersonalizadas, sel1.energiaPersonalizada,
                    nombre2, sel2.tipoMazo, sel2.cartasPersonalizadas, sel2.energiaPersonalizada);
            if (error != null) {
                mostrarError(error);
            }
        }
    }

    private SeleccionMazo pedirMazoJugador(int numero, String nombreJugador) {
        List<String> mazos = controlador.getNombresMazos();
        List<String> opciones = new ArrayList<>(mazos);
        opciones.add("Personalizado");

        int idx = seleccionarOpcion(
                "Elige el mazo para " + nombreJugador + " (Jugador " + numero + "):",
                opciones,
                false);
        String elegido = opciones.get(idx);

        if (!"Personalizado".equals(elegido)) {
            return new SeleccionMazo(elegido, null, null);
        }

        List<String> disponibles = controlador.getNombresCartasDisponibles();
        List<String> cartasElegidas = new ArrayList<>();

        while (true) {
            System.out.println("Armando mazo personalizado (20 cartas, max 2 copias, min 6 basicos).");
            System.out.println("Llevas " + cartasElegidas.size() + "/20 cartas.");
            System.out.println("1. Agregar carta");
            System.out.println("2. Quitar ultima carta");
            System.out.println("3. Guardar mazo en archivo");
            System.out.println("4. Cargar mazo desde archivo");
            System.out.println("5. Finalizar mazo");
            int op = leerOpcion(1, 5);

            if (op == 1) {
                if (cartasElegidas.size() >= 20) {
                    mostrarError("Ya tienes 20 cartas en el mazo.");
                    continue;
                }
                int cIdx = seleccionarOpcion("Selecciona una carta:", disponibles, true);
                if (cIdx >= 0) {
                    String nombreCarta = disponibles.get(cIdx);
                    int copias = 0;
                    for (String c : cartasElegidas) {
                        if (c.equalsIgnoreCase(nombreCarta)) {
                            copias++;
                        }
                    }
                    if (copias >= 2) {
                        mostrarError("Maximo 2 copias de " + nombreCarta + ".");
                    } else {
                        cartasElegidas.add(nombreCarta);
                        String info = controlador.obtenerInformacionCarta(nombreCarta);
                        if (info != null) {
                            System.out.println(info);
                        }
                    }
                }
            } else if (op == 2) {
                if (!cartasElegidas.isEmpty()) {
                    String removida = cartasElegidas.remove(cartasElegidas.size() - 1);
                    mostrarMensaje("Se quito: " + removida);
                } else {
                    mostrarError("El mazo esta vacio.");
                }
            } else if (op == 3) {
                String archivo = leerTexto("Nombre del archivo para guardar el mazo:");
                controlador.guardarMazo(cartasElegidas, archivo);
            } else if (op == 4) {
                List<String> mazosGuardados = controlador.getMazosGuardados();
                if (mazosGuardados.isEmpty()) {
                    mostrarError("No se encontraron mazos guardados.");
                    continue;
                }
                int mIdx = seleccionarOpcion("Selecciona el numero de mazo a cargar:", mazosGuardados, true);
                if (mIdx >= 0) {
                    List<String> cargadas = controlador.cargarMazo(mazosGuardados.get(mIdx));
                    if (cargadas != null) {
                        cartasElegidas.clear();
                        cartasElegidas.addAll(cargadas);
                    }
                }
            } else {
                if (controlador.esMazoValido(cartasElegidas)) {
                    break;
                } else {
                    mostrarError("Mazo invalido: debe tener 20 cartas, max 2 copias y min 6 basicos.");
                }
            }
        }

        TipoEnergia[] zonas = {
            TipoEnergia.Fuego, TipoEnergia.Agua, TipoEnergia.Electrico, TipoEnergia.Psiquico,
            TipoEnergia.Planta, TipoEnergia.Lucha, TipoEnergia.Metal, TipoEnergia.Siniestro
        };
        List<String> nombresZonas = new ArrayList<>();
        for (TipoEnergia z : zonas) {
            nombresZonas.add(z.name());
        }
        int zIdx = seleccionarOpcion("Elige la zona de energia:", nombresZonas, false);
        return new SeleccionMazo("Personalizado", cartasElegidas, zonas[zIdx]);
    }

    private void prepararActivosIniciales() {
        mostrarMensaje("Inicia la partida: " + controlador.getJugadorActual().getNombre() + " comienza.");
        elegirActivoInicialPara(controlador.getJugadorActual());
        elegirActivoInicialPara(controlador.getRival());
        controlador.iniciarPrimerTurno();
    }

    private void elegirActivoInicialPara(Jugador jugador) {
        List<Pokemon> basicos = controlador.getPokemonBasicosEnMano(jugador);
        while (jugador.getCampo().getActivo() == null) {
            Pokemon elegido = elegirActivoInicial(jugador, basicos);
            if (elegido != null) {
                controlador.colocarActivoInicial(jugador, elegido);
            }
        }
    }

    private void cicloJuego() {
        while (controlador.getGanador() == null) {
            Jugador debeReemplazar = controlador.getJugadorQueDebeReemplazar();
            if (debeReemplazar != null) {
                while (debeReemplazar.necesitaReemplazo() && controlador.getGanador() == null) {
                    int idx = elegirReemplazoKO(debeReemplazar, debeReemplazar.getCampo().getBanco());
                    if (idx >= 0) {
                        controlador.reemplazarActivo(idx);
                    }
                }
                if (controlador.getGanador() != null) {
                    break;
                }
            }

            mostrarMenuAcciones();
            int opcion = leerOpcion(1, 9);

            switch (opcion) {
                case 1:
                    if (controlador.getJugadorActual().getEnergiaDisponible() == null) {
                        mostrarError("Ya usaste la energia de zona en este turno.");
                        break;
                    }
                    PokemonEnJuego destinoEnergia = elegirObjetivo(
                            "Elige un Pokemon propio para adjuntar energia:",
                            controlador.getPokemonEnCampo(controlador.getJugadorActual()),
                            true);
                    if (destinoEnergia != null) {
                        controlador.adjuntarEnergia(destinoEnergia);
                    }
                    break;
                case 2:
                    List<Entrenador> entrenadores = controlador.getEntrenadoresEnMano(controlador.getJugadorActual());
                    if (entrenadores.isEmpty()) {
                        mostrarError("No tienes cartas de entrenador en tu mano.");
                        break;
                    }
                    Entrenador entrenador = elegirEntrenador(entrenadores);
                    if (entrenador != null) {
                        PokemonEnJuego objetivo = null;
                        List<PokemonEnJuego> posibles = controlador.getObjetivosPosibles(
                                entrenador, controlador.getJugadorActual());
                        if (!posibles.isEmpty()) {
                            objetivo = elegirObjetivo(
                                    "Elige objetivo para " + entrenador.getNombre() + ":",
                                    posibles,
                                    true);
                            if (objetivo == null) {
                                break;
                            }
                        }
                        controlador.jugarEntrenador(entrenador, objetivo);
                    }
                    break;
                case 3:
                    List<Pokemon> basicos = controlador.getPokemonBasicosEnMano(controlador.getJugadorActual());
                    if (basicos.isEmpty()) {
                        mostrarError("No tienes Pokemon basicos en la mano.");
                        break;
                    }
                    List<String> etqBasicos = new ArrayList<>();
                    for (Pokemon p : basicos) {
                        etqBasicos.add(p.getNombre() + " (" + p.getPsMaximos() + " PS)");
                    }
                    int bIdx = seleccionarOpcion("Elige un Pokemon basico para poner en banca:", etqBasicos, true);
                    if (bIdx >= 0) {
                        controlador.colocarEnBanco(basicos.get(bIdx));
                    }
                    break;
                case 4:
                    List<PokemonEnJuego> bancoRetiro = controlador.getJugadorActual().getCampo().getBanco();
                    if (bancoRetiro.isEmpty()) {
                        mostrarError("No tienes Pokemon en la banca para retirar.");
                        break;
                    }
                    int rIdx = elegirIndiceBanco("Elige el Pokemon de banca que pasara a Activo:", bancoRetiro, true);
                    if (rIdx >= 0) {
                        controlador.retirar(rIdx);
                    }
                    break;
                case 5:
                    PokemonEnJuego activo = controlador.getJugadorActual().getCampo().getActivo();
                    if (activo == null) {
                        mostrarError("No tienes Pokemon activo.");
                        break;
                    }
                    Ataque ataque = elegirAtaque(activo, activo.getCarta().getAtaques());
                    if (ataque != null) {
                        Jugador jugadorAntes = controlador.getJugadorActual();
                        int registroAntes = controlador.getRegistro().size();
                        controlador.atacar(ataque);
                        boolean huboAvance = controlador.getJugadorActual() != jugadorAntes
                                || controlador.getRegistro().size() > registroAntes;
                        if (huboAvance
                                && controlador.getGanador() == null
                                && controlador.getJugadorActual() == jugadorAntes
                                && controlador.getJugadorQueDebeReemplazar() == null) {
                            controlador.terminarTurno();
                        }
                    }
                    break;
                case 6:
                    List<PokemonEvolucion> evos = controlador.getEvolucionesEnMano(controlador.getJugadorActual());
                    if (evos.isEmpty()) {
                        mostrarError("No tienes cartas de evolucion en tu mano.");
                        break;
                    }
                    PokemonEvolucion evo = elegirEvolucion(evos);
                    if (evo != null) {
                        PokemonEnJuego objetivoEvo = elegirObjetivo(
                                "Elige el Pokemon a evolucionar a " + evo.getNombre() + ":",
                                controlador.getPokemonEnCampo(controlador.getJugadorActual()),
                                true);
                        if (objetivoEvo != null) {
                            controlador.evolucionar(evo, objetivoEvo);
                        }
                    }
                    break;
                case 7:
                    if (preguntarSiNo("Seguro que deseas rendirte?")) {
                        controlador.rendirse();
                    }
                    break;
                case 8:
                    Jugador antesPasar = controlador.getJugadorActual();
                    controlador.terminarTurno();
                    if (controlador.getGanador() == null && controlador.getJugadorActual() != antesPasar) {
                        mostrarMensaje("Ahora es el turno de " + controlador.getJugadorActual().getNombre() + ".");
                    }
                    break;
                case 9:
                    String archivo = leerTexto("Nombre del archivo para guardar la partida:");
                    if (controlador.guardarPartida(archivo)) {
                        System.out.println("Partida guardada. ¿Que deseas hacer?");
                        System.out.println("1. Continuar jugando");
                        System.out.println("2. Salir del juego");
                        int postGuardado = leerOpcion(1, 2);
                        if (postGuardado == 2) {
                            return;
                        }
                    }
                    break;
                default:
                    break;
            }
        }
    }

    @Override
    public void actualizar() {
        if (!controlador.hayPartida()) {
            return;
        }
        Jugador actual = controlador.getJugadorActual();
        Jugador rival = controlador.getRival();
        int turno = controlador.getTurno();
        List<String> registro = controlador.getRegistro();

        limpiarPantalla();
        if (!registro.isEmpty()) {
            System.out.println("Ultimas acciones:");
            for (String mensaje : registro) {
                System.out.println("  " + mensaje.replace("\n", "\n  "));
            }
            System.out.println();
        }

        System.out.println("TURNO " + turno + " - " + actual.getNombre());
        System.out.println();

        System.out.println("RIVAL (" + rival.getNombre() + ")");
        System.out.println(descripcionCampo(rival.getCampo()));
        System.out.println("Puntos de premio rival: " + rival.getPuntosPremio() + "/" + controlador.getPuntosParaGanar());
        System.out.println();

        System.out.println("TU CAMPO (" + actual.getNombre() + ")");
        System.out.println(descripcionCampo(actual.getCampo()));
        System.out.println("Puntos de premio propios: " + actual.getPuntosPremio() + "/" + controlador.getPuntosParaGanar());
        System.out.println();

        TipoEnergia zona = actual.getEnergiaDisponible();
        if (zona != null) {
            System.out.println("Zona de energia: " + zona + " (disponible)");
        } else {
            System.out.println("Zona de energia: ya usada");
        }

        List<Carta> mano = actual.getMano();
        System.out.println("Tu mano (" + mano.size() + " cartas):");
        if (mano.isEmpty()) {
            System.out.println("  (sin cartas en mano)");
        } else {
            for (int i = 0; i < mano.size(); i++) {
                System.out.println((i + 1) + ". " + mano.get(i).getNombre());
            }
        }
        System.out.println();
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    @Override
    public void mostrarError(String error) {
        System.out.println("[Error] " + error);
    }

    @Override
    public void anunciarGanador() {
        Jugador ganador = controlador.getGanador();
        if (ganador == null) {
            return;
        }
        System.out.println();
        System.out.println("   ¡EL DUELO HA TERMINADO!");
        System.out.println("   ¡" + ganador.getNombre() + " gana el duelo!");
        System.out.println("   Motivo: " + controlador.getMotivoVictoria());
        System.out.println("   Puntos de premio: " + ganador.getPuntosPremio() + "/" + controlador.getPuntosParaGanar());
    }

    private Pokemon elegirActivoInicial(Jugador jugador, List<Pokemon> basicos) {
        if (basicos == null || basicos.isEmpty()) {
            return null;
        }
        List<String> etiquetas = new ArrayList<>();
        for (Pokemon p : basicos) {
            etiquetas.add(p.getNombre() + " (" + p.getPsMaximos() + " PS)");
        }
        int idx = seleccionarOpcion(
                jugador.getNombre() + ", elige tu Pokemon Basico Activo inicial:",
                etiquetas,
                false);
        if (idx >= 0) {
            return basicos.get(idx);
        }
        return null;
    }

    private int elegirReemplazoKO(Jugador jugador, List<PokemonEnJuego> banco) {
        if (banco == null || banco.isEmpty()) {
            return -1;
        }
        List<String> etiquetas = new ArrayList<>();
        for (PokemonEnJuego p : banco) {
            etiquetas.add(descripcionPokemon(p));
        }
        return seleccionarOpcion(
                jugador.getNombre() + ", tu Activo cayo. Elige un reemplazo de la banca:",
                etiquetas,
                false);
    }

    private PokemonEnJuego elegirObjetivo(String titulo, List<PokemonEnJuego> opciones, boolean puedeCancelar) {
        if (opciones == null || opciones.isEmpty()) {
            return null;
        }
        List<String> etiquetas = new ArrayList<>();
        for (PokemonEnJuego p : opciones) {
            etiquetas.add(descripcionPokemon(p));
        }
        int idx = seleccionarOpcion(titulo, etiquetas, puedeCancelar);
        if (idx >= 0) {
            return opciones.get(idx);
        }
        return null;
    }

    private Ataque elegirAtaque(PokemonEnJuego activo, List<Ataque> ataques) {
        if (ataques == null || ataques.isEmpty()) {
            return null;
        }
        List<String> etiquetas = new ArrayList<>();
        for (Ataque a : ataques) {
            etiquetas.add(a.getNombre() + " (costo: " + a.getCosto() + " "
                    + a.getTipoEnergia() + ", dano: " + a.getDano() + ")");
        }
        int idx = seleccionarOpcion(
                "Ataques de " + activo.getCarta().getNombre() + ":",
                etiquetas,
                true);
        if (idx >= 0) {
            return ataques.get(idx);
        }
        return null;
    }

    private PokemonEvolucion elegirEvolucion(List<PokemonEvolucion> evoluciones) {
        if (evoluciones == null || evoluciones.isEmpty()) {
            return null;
        }
        List<String> etiquetas = new ArrayList<>();
        for (PokemonEvolucion e : evoluciones) {
            etiquetas.add(e.getNombre() + " (" + e.getEtapa()
                    + ", evoluciona de " + e.getEvolucionaDe()
                    + ", " + e.getPsMaximos() + " PS)");
        }
        int idx = seleccionarOpcion("Elige una carta de evolucion:", etiquetas, true);
        if (idx >= 0) {
            return evoluciones.get(idx);
        }
        return null;
    }

    private int elegirIndiceBanco(String titulo, List<PokemonEnJuego> banco, boolean puedeCancelar) {
        if (banco == null || banco.isEmpty()) {
            return -1;
        }
        List<String> etiquetas = new ArrayList<>();
        for (PokemonEnJuego p : banco) {
            etiquetas.add(descripcionPokemon(p));
        }
        return seleccionarOpcion(titulo, etiquetas, puedeCancelar);
    }

    private Entrenador elegirEntrenador(List<Entrenador> entrenadores) {
        if (entrenadores == null || entrenadores.isEmpty()) {
            return null;
        }
        List<String> etiquetas = new ArrayList<>();
        for (Entrenador e : entrenadores) {
            etiquetas.add(e.getNombre());
        }
        int idx = seleccionarOpcion("Elige una carta de entrenador:", etiquetas, true);
        if (idx >= 0) {
            return entrenadores.get(idx);
        }
        return null;
    }

    private void mostrarMenuAcciones() {
        System.out.println("Que deseas hacer?");
        System.out.println("1. Adjuntar energia de zona");
        System.out.println("2. Jugar carta de entrenador");
        System.out.println("3. Colocar Pokemon en banco");
        System.out.println("4. Retirar Pokemon activo");
        System.out.println("5. Atacar");
        System.out.println("6. Evolucionar Pokemon");
        System.out.println("7. Rendirse");
        System.out.println("8. Pasar turno");
        System.out.println("9. Guardar partida");
    }

    private void limpiarPantalla() {
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }

    private int seleccionarOpcion(String pregunta, List<String> opciones, boolean puedeCancelar) {
        if (opciones == null || opciones.isEmpty()) {
            return -1;
        }
        System.out.println(pregunta);
        for (int i = 0; i < opciones.size(); i++) {
            System.out.println((i + 1) + ". " + opciones.get(i));
        }
        if (puedeCancelar) {
            System.out.println("0. Cancelar");
        }
        int min = puedeCancelar ? 0 : 1;
        int opcion = leerOpcion(min, opciones.size());
        if (opcion == 0) {
            return -1;
        }
        return opcion - 1;
    }

    private int leerOpcion(int min, int max) {
        while (true) {
            System.out.print("> ");
            String linea = scanner.nextLine().trim();
            try {
                int opcion = Integer.parseInt(linea);
                if (opcion >= min && opcion <= max) {
                    return opcion;
                }
                System.out.println("Opcion invalida. Escribe un numero entre " + min + " y " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Opcion invalida. Escribe un numero entre " + min + " y " + max + ".");
            }
        }
    }

    private boolean preguntarSiNo(String pregunta) {
        while (true) {
            System.out.print(pregunta + " (s/n): ");
            String respuesta = scanner.nextLine().trim().toLowerCase();
            if ("s".equals(respuesta)) {
                return true;
            }
            if ("n".equals(respuesta)) {
                return false;
            }
            System.out.println("Responde s o n.");
        }
    }

    private String leerTexto(String pregunta) {
        while (true) {
            System.out.print(pregunta + " ");
            String texto = scanner.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("El texto no puede estar vacio.");
        }
    }

    private String descripcionPokemon(PokemonEnJuego pokemon) {
        return pokemon.getCarta().getNombre() + " - PS: " + pokemon.getPsActuales() + "/"
                + pokemon.getCarta().getPsMaximos() + " - Energia: " + energias(pokemon);
    }

    private String energias(PokemonEnJuego pokemon) {
        Map<TipoEnergia, Integer> energias = pokemon.getEnergias();
        if (energias.isEmpty()) {
            return "ninguna";
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<TipoEnergia, Integer> entry : energias.entrySet()) {
            sb.append(entry.getKey()).append(" x").append(entry.getValue()).append(", ");
        }
        sb.setLength(sb.length() - 2);
        return sb.toString();
    }

    private String descripcionCampo(Campo campo) {
        StringBuilder sb = new StringBuilder();
        if (campo.getActivo() == null) {
            sb.append("[Activo] ninguno");
        } else {
            sb.append("[Activo] ").append(descripcionPokemon(campo.getActivo()));
        }
        sb.append("\n[Banco]");
        if (campo.getBanco().isEmpty()) {
            sb.append(" vacio");
        } else {
            for (PokemonEnJuego pokemon : campo.getBanco()) {
                sb.append("\n  ").append(descripcionPokemon(pokemon));
            }
        }
        return sb.toString();
    }

    private static final class SeleccionMazo {
        private final String tipoMazo;
        private final List<String> cartasPersonalizadas;
        private final TipoEnergia energiaPersonalizada;

        private SeleccionMazo(
                String tipoMazo,
                List<String> cartasPersonalizadas,
                TipoEnergia energiaPersonalizada) {
            this.tipoMazo = tipoMazo;
            this.cartasPersonalizadas = cartasPersonalizadas;
            this.energiaPersonalizada = energiaPersonalizada;
        }
    }
}