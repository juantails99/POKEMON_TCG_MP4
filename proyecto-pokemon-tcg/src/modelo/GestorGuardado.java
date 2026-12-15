package modelo;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import modelo.excepciones.ArchivoCorruptoException;
import modelo.excepciones.MazoInvalidoException;

public class GestorGuardado {

    private static final String CARPETA_GUARDADOS = "guardados";
    private static final String CARPETA_PROYECTO = "proyecto-pokemon-tcg";
    private static final Set<String> NOMBRES_RESERVADOS_WINDOWS = Set.of(
            "CON", "PRN", "AUX", "NUL",
            "COM1", "COM2", "COM3", "COM4", "COM5", "COM6", "COM7", "COM8", "COM9",
            "LPT1", "LPT2", "LPT3", "LPT4", "LPT5", "LPT6", "LPT7", "LPT8", "LPT9"
    );

    public void guardarMazo(Mazo mazo, String nombreArchivo) throws ArchivoCorruptoException {
        if (mazo == null) {
            throw new ArchivoCorruptoException("No hay un mazo válido para guardar.");
        }
        Path ruta = resolverRuta(nombreArchivo, true);
        try (BufferedWriter bw = Files.newBufferedWriter(ruta, StandardCharsets.UTF_8)) {
            bw.write("MAZO_V1");
            bw.newLine();
            List<Carta> cartas = mazo.getCartasEnOrden();
            bw.write("CANTIDAD=" + cartas.size());
            bw.newLine();
            for (Carta c : cartas) {
                bw.write("CARTA=" + c.getNombre());
                bw.newLine();
            }
        } catch (IOException e) {
            throw new ArchivoCorruptoException(
                    "No se pudo escribir el archivo de mazo '" + nombreArchivo + "'.", e);
        }
    }

    public Mazo cargarMazo(String nombreArchivo) throws ArchivoCorruptoException {
        Path ruta = resolverRuta(nombreArchivo, false);
        List<String> lineas;
        try {
            lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ArchivoCorruptoException(
                    "No se pudo leer el archivo de mazo '" + nombreArchivo + "'.", e);
        }

        if (lineas.isEmpty()) {
            throw new ArchivoCorruptoException("Línea 1: el archivo de mazo está vacío.");
        }
        if (!"MAZO_V1".equals(lineas.get(0).trim())) {
            throw new ArchivoCorruptoException(
                    "Línea 1: encabezado inválido, se esperaba MAZO_V1.");
        }

        int cantidadEsperada = -1;
        List<Carta> cartasCargadas = new ArrayList<>();

        for (int i = 1; i < lineas.size(); i++) {
            int numLinea = i + 1;
            String linea = lineas.get(i).trim();
            if (linea.isEmpty()) {
                continue;
            }
            String[] partes = linea.split("=", 2);
            if (partes.length != 2) {
                throw new ArchivoCorruptoException(
                        "Línea " + numLinea + ": formato inválido, se esperaba CLAVE=VALOR.");
            }
            String clave = partes[0].trim();
            String valor = partes[1].trim();

            if ("CANTIDAD".equals(clave)) {
                cantidadEsperada = parsearEntero(valor, numLinea, "CANTIDAD");
            } else if ("CARTA".equals(clave)) {
                Carta c = crearCartaValidada(valor, numLinea);
                cartasCargadas.add(c);
            } else {
                throw new ArchivoCorruptoException(
                        "Línea " + numLinea + ": clave inesperada '" + clave + "'.");
            }
        }

        if (cantidadEsperada < 0) {
            throw new ArchivoCorruptoException("Archivo incompleto: falta CANTIDAD.");
        }
        if (cartasCargadas.size() != cantidadEsperada) {
            throw new ArchivoCorruptoException(
                    "Cantidad de cartas inconsistente: esperadas " + cantidadEsperada
                    + ", encontradas " + cartasCargadas.size() + ".");
        }

        Mazo mazo = Mazo.desdeListaOrdenada(cartasCargadas);
        try {
            mazo.validar();
        } catch (MazoInvalidoException e) {
            throw new ArchivoCorruptoException(
                    "El mazo guardado no cumple las reglas: " + e.getMessage(), e);
        }
        return mazo;
    }

    public void guardarPartida(Partida partida, String nombreArchivo) throws ArchivoCorruptoException {
        if (partida == null) {
            throw new ArchivoCorruptoException("No hay una partida activa para guardar.");
        }
        Path ruta = resolverRuta(nombreArchivo, true);
        Jugador[] jugadores = partida.getJugadores();
        int[] turnos = partida.getTurnosJugador();
        List<String> registro = partida.getRegistro();

        try (BufferedWriter bw = Files.newBufferedWriter(ruta, StandardCharsets.UTF_8)) {
            bw.write("PARTIDA_V1");
            bw.newLine();
            bw.write("TURNO=" + partida.getTurno());
            bw.newLine();
            bw.write("INDICE_ACTIVO=" + partida.getIndiceJugadorActivo());
            bw.newLine();
            bw.write("INDICE_PRIMER_JUGADOR=" + partida.getIndicePrimerJugador());
            bw.newLine();
            bw.write("TURNOS_JUGADOR=" + turnos[0] + "," + turnos[1]);
            bw.newLine();
            bw.write("GANADOR_IDX=" + indiceJugador(partida.getGanador(), jugadores));
            bw.newLine();
            bw.write("MOTIVO_VICTORIA=" + escaparTexto(partida.getMotivoVictoria()));
            bw.newLine();

            for (int i = 0; i < 2; i++) {
                escribirJugador(bw, i, jugadores[i]);
            }

            bw.write("REGISTRO_CANTIDAD=" + registro.size());
            bw.newLine();
            for (String ev : registro) {
                bw.write("REGISTRO=" + escaparTexto(ev));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new ArchivoCorruptoException(
                    "No se pudo guardar la partida en '" + nombreArchivo + "'.", e);
        }
    }

    public Partida cargarPartida(String nombreArchivo) throws ArchivoCorruptoException {
        Path ruta = resolverRuta(nombreArchivo, false);
        List<String> lineas;
        try {
            lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ArchivoCorruptoException(
                    "No se pudo leer la partida '" + nombreArchivo + "'.", e);
        }

        if (lineas.isEmpty()) {
            throw new ArchivoCorruptoException("Línea 1: el archivo de partida está vacío.");
        }
        if (!"PARTIDA_V1".equals(lineas.get(0).trim())) {
            throw new ArchivoCorruptoException(
                    "Línea 1: encabezado inválido, se esperaba PARTIDA_V1.");
        }

        int turno = 1;
        int indiceActivo = 0;
        int indicePrimer = 0;
        int turnoJ0 = 0;
        int turnoJ1 = 0;
        int ganadorIdx = -1;
        String motivoVictoria = null;

        String[] nombres = new String[2];
        TipoEnergia[] zonas = new TipoEnergia[2];
        TipoEnergia[] energiasDisp = new TipoEnergia[2];
        int[] premios = new int[2];
        boolean[] usoSoporte = new boolean[2];
        boolean[] yaAtaco = new boolean[2];
        List<List<Carta>> mazos = List.of(new ArrayList<>(), new ArrayList<>());
        List<List<Carta>> manos = List.of(new ArrayList<>(), new ArrayList<>());
        PokemonEnJuego[] activos = new PokemonEnJuego[2];
        List<List<PokemonEnJuego>> bancos = List.of(new ArrayList<>(), new ArrayList<>());
        List<String> eventos = new ArrayList<>();

        for (int i = 1; i < lineas.size(); i++) {
            int numLinea = i + 1;
            String linea = lineas.get(i);
            if (linea.trim().isEmpty()) {
                continue;
            }
            String[] partes = linea.split("=", 2);
            if (partes.length != 2) {
                throw new ArchivoCorruptoException(
                        "Línea " + numLinea + ": formato inválido, se esperaba CLAVE=VALOR.");
            }
            String clave = partes[0].trim();
            String valor = partes[1];

            switch (clave) {
                case "TURNO" -> turno = parsearEntero(valor.trim(), numLinea, clave);
                case "INDICE_ACTIVO" -> indiceActivo = parsearRangoEntero(valor.trim(), 0, 1, numLinea, clave);
                case "INDICE_PRIMER_JUGADOR" -> indicePrimer = parsearRangoEntero(valor.trim(), 0, 1, numLinea, clave);
                case "TURNOS_JUGADOR" -> {
                    String[] t = valor.trim().split(",");
                    if (t.length != 2) {
                        throw new ArchivoCorruptoException(
                                "Línea " + numLinea + ": TURNOS_JUGADOR requiere dos enteros.");
                    }
                    turnoJ0 = parsearEntero(t[0].trim(), numLinea, "TURNOS_JUGADOR[0]");
                    turnoJ1 = parsearEntero(t[1].trim(), numLinea, "TURNOS_JUGADOR[1]");
                }
                case "GANADOR_IDX" -> ganadorIdx = parsearRangoEntero(valor.trim(), -1, 1, numLinea, clave);
                case "MOTIVO_VICTORIA" -> {
                    String unescaped = desescaparTexto(valor);
                    motivoVictoria = "NONE".equals(unescaped) ? null : unescaped;
                }
                case "J0_NOMBRE", "J1_NOMBRE" -> {
                    int idx = clave.charAt(1) - '0';
                    nombres[idx] = desescaparTexto(valor);
                }
                case "J0_ZONA", "J1_ZONA" -> {
                    int idx = clave.charAt(1) - '0';
                    zonas[idx] = parsearTipoEnergia(valor.trim(), numLinea, clave);
                }
                case "J0_ENERGIA_DISP", "J1_ENERGIA_DISP" -> {
                    int idx = clave.charAt(1) - '0';
                    energiasDisp[idx] = "NONE".equals(valor.trim())
                            ? null
                            : parsearTipoEnergia(valor.trim(), numLinea, clave);
                }
                case "J0_PREMIOS", "J1_PREMIOS" -> {
                    int idx = clave.charAt(1) - '0';
                    premios[idx] = parsearEntero(valor.trim(), numLinea, clave);
                }
                case "J0_USO_SOPORTE", "J1_USO_SOPORTE" -> {
                    int idx = clave.charAt(1) - '0';
                    usoSoporte[idx] = parsearBooleano(valor.trim(), numLinea, clave);
                }
                case "J0_YA_ATACO", "J1_YA_ATACO" -> {
                    int idx = clave.charAt(1) - '0';
                    yaAtaco[idx] = parsearBooleano(valor.trim(), numLinea, clave);
                }
                case "J0_MAZO_CARTA", "J1_MAZO_CARTA" -> {
                    int idx = clave.charAt(1) - '0';
                    mazos.get(idx).add(crearCartaValidada(valor.trim(), numLinea));
                }
                case "J0_MANO_CARTA", "J1_MANO_CARTA" -> {
                    int idx = clave.charAt(1) - '0';
                    manos.get(idx).add(crearCartaValidada(valor.trim(), numLinea));
                }
                case "J0_ACTIVO", "J1_ACTIVO" -> {
                    int idx = clave.charAt(1) - '0';
                    activos[idx] = parsearPokemonEnJuego(valor.trim(), numLinea, clave);
                }
                case "J0_BANCO_PKMN", "J1_BANCO_PKMN" -> {
                    int idx = clave.charAt(1) - '0';
                    PokemonEnJuego p = parsearPokemonEnJuego(valor.trim(), numLinea, clave);
                    if (p != null) {
                        bancos.get(idx).add(p);
                    }
                }
                case "REGISTRO_CANTIDAD" -> parsearEntero(valor.trim(), numLinea, clave);
                case "REGISTRO" -> eventos.add(desescaparTexto(valor));
                default -> throw new ArchivoCorruptoException(
                        "Línea " + numLinea + ": clave desconocida '" + clave + "'.");
            }
        }

        if (turno <= 0) {
            throw new ArchivoCorruptoException(
                    "TURNO inválido (" + turno + "): debe ser mayor que 0.");
        }
        if (turnoJ0 < 0 || turnoJ1 < 0) {
            throw new ArchivoCorruptoException(
                    "TURNOS_JUGADOR inválido: no puede haber turnos negativos.");
        }
        if (premios[0] < 0 || premios[1] < 0) {
            throw new ArchivoCorruptoException(
                    "PREMIOS inválido: no puede ser negativo.");
        }
        validarEstadoCampoJugador(0, activos[0], bancos.get(0));
        validarEstadoCampoJugador(1, activos[1], bancos.get(1));

        Jugador j0 = reconstruirJugador(
                0, nombres, zonas, energiasDisp, premios, usoSoporte, yaAtaco,
                mazos.get(0), manos.get(0), activos[0], bancos.get(0));
        Jugador j1 = reconstruirJugador(
                1, nombres, zonas, energiasDisp, premios, usoSoporte, yaAtaco,
                mazos.get(1), manos.get(1), activos[1], bancos.get(1));

        Jugador ganador = null;
        if (ganadorIdx == 0) {
            ganador = j0;
        } else if (ganadorIdx == 1) {
            ganador = j1;
        }

        return Partida.reconstruir(
                j0, j1, turno, indiceActivo, indicePrimer,
                turnoJ0, turnoJ1, ganador, motivoVictoria, eventos);
    }

    public List<String> listarMazosGuardados() {
        return listarArchivosPorEncabezado("MAZO_V1");
    }

    public List<String> listarPartidasGuardadas() {
        return listarArchivosPorEncabezado("PARTIDA_V1");
    }

    private List<String> listarArchivosPorEncabezado(String encabezadoEsperado) {
        List<String> encontradas = new ArrayList<>();
        List<Path> carpetas = new ArrayList<>();
        carpetas.add(carpetaProyecto().resolve(CARPETA_GUARDADOS));
        carpetas.add(Paths.get(CARPETA_GUARDADOS));
        carpetas.add(Paths.get("."));
        Path proyecto = Paths.get(CARPETA_PROYECTO);
        if (Files.isDirectory(proyecto)) {
            carpetas.add(proyecto);
            carpetas.add(proyecto.resolve(CARPETA_GUARDADOS));
        }
        Path ejemplos = Paths.get("ejemplos");
        if (Files.isDirectory(ejemplos)) {
            carpetas.add(ejemplos);
        }

        for (Path carpeta : carpetas) {
            if (!Files.isDirectory(carpeta)) {
                continue;
            }
            try (var stream = Files.list(carpeta)) {
                stream.filter(Files::isRegularFile)
                        .filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".txt"))
                        .filter(p -> {
                            try {
                                List<String> primeras = Files.readAllLines(p, StandardCharsets.UTF_8);
                                return !primeras.isEmpty() && encabezadoEsperado.equals(primeras.get(0).trim());
                            } catch (IOException | UncheckedIOException e) {
                                return false;
                            }
                        })
                        .map(p -> {
                            String nombre = p.getFileName().toString();
                            int punto = nombre.toLowerCase(Locale.ROOT).lastIndexOf(".txt");
                            return punto > 0 ? nombre.substring(0, punto) : nombre;
                        })
                        .filter(nombre -> !encontradas.contains(nombre))
                        .forEach(encontradas::add);
            } catch (IOException e) {
                // Si una carpeta no se puede listar, se omite sin tumbar el programa
            }
        }
        return encontradas;
    }

    private void validarEstadoCampoJugador(
            int idxJugador, PokemonEnJuego activo, List<PokemonEnJuego> banco)
            throws ArchivoCorruptoException {
        if (activo != null) {
            validarPsPokemonEnJuego(idxJugador, "ACTIVO", activo);
        }
        for (PokemonEnJuego p : banco) {
            validarPsPokemonEnJuego(idxJugador, "BANCO", p);
        }
    }

    private void validarPsPokemonEnJuego(int idxJugador, String zona, PokemonEnJuego p)
            throws ArchivoCorruptoException {
        if (p == null) {
            return;
        }
        int ps = p.getPsActuales();
        int psMax = p.getCarta().getPsMaximos();
        if (ps < 0) {
            throw new ArchivoCorruptoException(
                    "Jugador " + (idxJugador + 1) + " (" + zona + "): PS negativos (" + ps
                    + ") en " + p.getCarta().getNombre() + ".");
        }
        if (ps > psMax) {
            throw new ArchivoCorruptoException(
                    "Jugador " + (idxJugador + 1) + " (" + zona + "): PS (" + ps
                    + ") superan el máximo (" + psMax + ") de " + p.getCarta().getNombre() + ".");
        }
    }

    private Path carpetaProyecto() {
        Path subcarpeta = Paths.get(CARPETA_PROYECTO);
        if (Files.isDirectory(subcarpeta)) {
            return subcarpeta;
        }
        return Paths.get(".");
    }

    private int indiceJugador(Jugador objetivo, Jugador[] jugadores) {
        if (objetivo == null || jugadores == null) {
            return -1;
        }
        if (objetivo == jugadores[0]) {
            return 0;
        }
        if (objetivo == jugadores[1]) {
            return 1;
        }
        return -1;
    }

    private void escribirJugador(BufferedWriter bw, int idx, Jugador j) throws IOException {
        String pref = "J" + idx + "_";
        bw.write(pref + "NOMBRE=" + escaparTexto(j.getNombre()));
        bw.newLine();
        bw.write(pref + "ZONA=" + j.getTipoZona().name());
        bw.newLine();
        bw.write(pref + "ENERGIA_DISP="
                + (j.getEnergiaDisponible() != null ? j.getEnergiaDisponible().name() : "NONE"));
        bw.newLine();
        bw.write(pref + "PREMIOS=" + j.getPuntosPremio());
        bw.newLine();
        bw.write(pref + "USO_SOPORTE=" + j.getYaUsoSoporte());
        bw.newLine();
        bw.write(pref + "YA_ATACO=" + j.getYaAtaco());
        bw.newLine();

        for (Carta c : j.getMazo().getCartasEnOrden()) {
            bw.write(pref + "MAZO_CARTA=" + c.getNombre());
            bw.newLine();
        }
        for (Carta c : j.getMano()) {
            bw.write(pref + "MANO_CARTA=" + c.getNombre());
            bw.newLine();
        }
        bw.write(pref + "ACTIVO=" + serializarPokemonEnJuego(j.getCampo().getActivo()));
        bw.newLine();
        for (PokemonEnJuego p : j.getCampo().getBanco()) {
            bw.write(pref + "BANCO_PKMN=" + serializarPokemonEnJuego(p));
            bw.newLine();
        }
    }

    private String serializarPokemonEnJuego(PokemonEnJuego p) {
        if (p == null) {
            return "NONE";
        }
        StringBuilder sbEnergias = new StringBuilder();
        for (Map.Entry<TipoEnergia, Integer> entry : p.getEnergias().entrySet()) {
            if (entry.getValue() > 0) {
                if (sbEnergias.length() > 0) {
                    sbEnergias.append("|");
                }
                sbEnergias.append(entry.getKey().name()).append(":").append(entry.getValue());
            }
        }
        String strEnergias = sbEnergias.length() > 0 ? sbEnergias.toString() : "NONE";
        return p.getCarta().getNombre() + ";" + p.getPsActuales() + ";"
                + p.getReduccionRetirada() + ";" + p.getTurnoEntrada() + ";"
                + p.getUltimoTurnoEvolucion() + ";" + strEnergias;
    }

    private PokemonEnJuego parsearPokemonEnJuego(String valor, int numLinea, String clave)
            throws ArchivoCorruptoException {
        if ("NONE".equals(valor)) {
            return null;
        }
        String[] campos = valor.split(";", -1);
        if (campos.length != 6) {
            throw new ArchivoCorruptoException(
                    "Línea " + numLinea + ": formato inválido en " + clave + ".");
        }
        Carta carta = crearCartaValidada(campos[0].trim(), numLinea);
        if (!(carta instanceof Pokemon pokemon)) {
            throw new ArchivoCorruptoException(
                    "Línea " + numLinea + ": '" + campos[0].trim() + "' no es un Pokémon.");
        }
        int psActuales = parsearEntero(campos[1].trim(), numLinea, clave + ".ps");
        int reduccion = parsearEntero(campos[2].trim(), numLinea, clave + ".reduccion");
        int turnoEntrada = parsearEntero(campos[3].trim(), numLinea, clave + ".turnoEntrada");
        int ultimoEvo = parsearEntero(campos[4].trim(), numLinea, clave + ".ultimoEvo");

        Map<TipoEnergia, Integer> mapaEnergias = new EnumMap<>(TipoEnergia.class);
        if (!"NONE".equals(campos[5].trim()) && !campos[5].trim().isEmpty()) {
            String[] pares = campos[5].trim().split("\\|");
            for (String par : pares) {
                String[] kv = par.split(":");
                if (kv.length != 2) {
                    throw new ArchivoCorruptoException(
                            "Línea " + numLinea + ": energía inválida '" + par + "'.");
                }
                TipoEnergia tipo = parsearTipoEnergia(kv[0].trim(), numLinea, clave + ".energia");
                int cant = parsearEntero(kv[1].trim(), numLinea, clave + ".energiaCant");
                mapaEnergias.put(tipo, cant);
            }
        }

        return new PokemonEnJuego(pokemon, psActuales, mapaEnergias, reduccion, turnoEntrada, ultimoEvo);
    }

    private Jugador reconstruirJugador(
            int idx,
            String[] nombres,
            TipoEnergia[] zonas,
            TipoEnergia[] energiasDisp,
            int[] premios,
            boolean[] usoSoporte,
            boolean[] yaAtaco,
            List<Carta> mazoCartas,
            List<Carta> manoCartas,
            PokemonEnJuego activo,
            List<PokemonEnJuego> banco) throws ArchivoCorruptoException {
        if (nombres[idx] == null || nombres[idx].isEmpty() || zonas[idx] == null) {
            throw new ArchivoCorruptoException(
                    "Datos incompletos para el Jugador " + (idx + 1) + ".");
        }
        Mazo mazo = Mazo.desdeListaOrdenada(mazoCartas);
        return Jugador.reconstruir(
                nombres[idx],
                mazo,
                manoCartas,
                activo,
                banco,
                premios[idx],
                zonas[idx],
                energiasDisp[idx],
                usoSoporte[idx],
                yaAtaco[idx]);
    }

    private Carta crearCartaValidada(String nombre, int numLinea) throws ArchivoCorruptoException {
        if (nombre == null || nombre.isEmpty()) {
            throw new ArchivoCorruptoException("Línea " + numLinea + ": nombre de carta vacío.");
        }
        Carta carta = CartaFactory.crearCarta(nombre);
        if (carta == null) {
            throw new ArchivoCorruptoException(
                    "Línea " + numLinea + ": carta desconocida '" + nombre + "'.");
        }
        return carta;
    }

    private int parsearEntero(String texto, int numLinea, String campo)
            throws ArchivoCorruptoException {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new ArchivoCorruptoException(
                    "Línea " + numLinea + ": se esperaba un entero en " + campo
                    + " ('" + texto + "').", e);
        }
    }

    private int parsearRangoEntero(
            String texto, int min, int max, int numLinea, String campo)
            throws ArchivoCorruptoException {
        int val = parsearEntero(texto, numLinea, campo);
        if (val < min || val > max) {
            throw new ArchivoCorruptoException(
                    "Línea " + numLinea + ": valor fuera de rango en " + campo
                    + " (" + val + ").");
        }
        return val;
    }

    private boolean parsearBooleano(String texto, int numLinea, String campo)
            throws ArchivoCorruptoException {
        if ("true".equalsIgnoreCase(texto)) {
            return true;
        }
        if ("false".equalsIgnoreCase(texto)) {
            return false;
        }
        throw new ArchivoCorruptoException(
                "Línea " + numLinea + ": booleano inválido en " + campo + " ('" + texto + "').");
    }

    private TipoEnergia parsearTipoEnergia(String texto, int numLinea, String campo)
            throws ArchivoCorruptoException {
        try {
            return TipoEnergia.valueOf(texto);
        } catch (IllegalArgumentException e) {
            throw new ArchivoCorruptoException(
                    "Línea " + numLinea + ": tipo de energía inválido en " + campo
                    + " ('" + texto + "').", e);
        }
    }

    private void validarNombreArchivoSeguro(String nombreArchivo) throws ArchivoCorruptoException {
        if (nombreArchivo == null || nombreArchivo.trim().isEmpty()) {
            throw new ArchivoCorruptoException("El nombre del archivo no puede estar vacío.");
        }
        String raw = nombreArchivo.trim();
        if (raw.contains("/") || raw.contains("\\") || raw.contains("..")) {
            throw new ArchivoCorruptoException(
                    "Nombre de archivo inválido '" + nombreArchivo
                    + "': no se permiten '/', '\\' ni '..'.");
        }
        String sinExtension = raw;
        int punto = sinExtension.lastIndexOf('.');
        if (punto > 0) {
            sinExtension = sinExtension.substring(0, punto);
        }
        if (NOMBRES_RESERVADOS_WINDOWS.contains(sinExtension.toUpperCase(Locale.ROOT))) {
            throw new ArchivoCorruptoException(
                    "Nombre de archivo reservado no permitido: '" + nombreArchivo + "'.");
        }
    }

    private Path resolverRuta(String nombreArchivo, boolean crearCarpeta)
            throws ArchivoCorruptoException {
        validarNombreArchivoSeguro(nombreArchivo);
        String limpio = nombreArchivo.trim();
        if (!limpio.toLowerCase(Locale.ROOT).endsWith(".txt")) {
            limpio = limpio + ".txt";
        }
        Path ruta = Paths.get(limpio);

        if (crearCarpeta) {
            if (ruta.getParent() == null) {
                ruta = carpetaProyecto().resolve(CARPETA_GUARDADOS).resolve(ruta.getFileName());
            }
            try {
                if (ruta.getParent() != null && !Files.exists(ruta.getParent())) {
                    Files.createDirectories(ruta.getParent());
                }
            } catch (IOException e) {
                throw new ArchivoCorruptoException(
                        "No se pudo crear la carpeta de guardados.", e);
            }
            return ruta;
        }

        if (Files.exists(ruta)) {
            return ruta;
        }
        if (ruta.getParent() == null) {
            Path enProyectoGuardados = carpetaProyecto()
                    .resolve(CARPETA_GUARDADOS)
                    .resolve(ruta.getFileName());
            if (Files.exists(enProyectoGuardados)) {
                return enProyectoGuardados;
            }
            Path enGuardados = Paths.get(CARPETA_GUARDADOS).resolve(ruta.getFileName());
            if (Files.exists(enGuardados)) {
                return enGuardados;
            }
            Path enEjemplos = Paths.get("ejemplos").resolve(ruta.getFileName());
            if (Files.exists(enEjemplos)) {
                return enEjemplos;
            }
        }
        return ruta;
    }

    private String escaparTexto(String texto) {
        if (texto == null) {
            return "NONE";
        }
        return texto.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "");
    }

    private String desescaparTexto(String texto) {
        if (texto == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        boolean escapado = false;
        for (int i = 0; i < texto.length(); i++) {
            char ch = texto.charAt(i);
            if (escapado) {
                if (ch == 'n') {
                    sb.append('\n');
                } else {
                    sb.append(ch);
                }
                escapado = false;
            } else if (ch == '\\') {
                escapado = true;
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }
}