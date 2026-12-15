# Pokémon TCG Pocket - MP4

Proyecto desarrollado como parte del **Momento de Proyecto 4 (MP4)**. Consiste en una implementación de un juego de cartas inspirado en Pokémon TCG Pocket, utilizando Java y programación orientada a objetos.

## Integrantes

| Nombre | Código estudiantil |
|---|---|
| Juan Camilo Alvarez Medina | 2569416 |
| Joan Manuel Arcila Cano | 2569151 |
| Juan Jose Cardona Rodriguez | 2569066 |

---

## Requisitos

Para clonar, compilar y ejecutar el proyecto se requiere:

- **Java JDK 21** o superior.
- **Git** instalado y configurado.

## Clonar y ejecutar el proyecto

### 1. Clonar el repositorio

```bash
git clone https://github.com/juantails99/POKEMON_TCG_MP4.git
```

### 2. Acceder al directorio del proyecto

```bash
cd POKEMON_TCG_MP4/proyecto-pokemon-tcg
```

### 3. Compilar el proyecto

```bash
javac -d out src/App.java src/modelo/*.java src/modelo/excepciones/*.java src/controlador/*.java src/vista/*.java
```

### 4. Ejecutar la aplicación

```bash
java -cp out App
```

---

## Sistema de guardado

El proyecto utiliza un sistema de persistencia basado en archivos de texto plano con codificación **UTF-8**, empleando el formato `CLAVE=VALOR`.

La gestión de los archivos está centralizada en la clase `modelo/GestorGuardado.java`, manteniendo la responsabilidad de lectura y escritura dentro del modelo. Las vistas no acceden directamente a los archivos.

Los archivos de guardado se almacenan en el directorio `guardados/`.

### Archivos de ejemplo

- `guardados/mazo_fuego_ejemplo.txt`: ejemplo de configuración de un mazo.
- `guardados/partida_prueba.txt`: ejemplo de archivo de partida.

### Formato de los mazos (MAZO_V1)

Los archivos de mazo contienen una cabecera con la versión y la cantidad de cartas, seguida de una línea por cada carta, respetando el orden establecido.

Ejemplo:

```text
MAZO_V1
CANTIDAD=20
CARTA=Charmander
```

### Formato de las partidas (PARTIDA_V1)

Los archivos de partida almacenan el estado necesario para continuar una partida posteriormente.

La cabecera contiene los siguientes campos:

- `TURNO`: turno actual de la partida.
- `INDICE_ACTIVO`: índice del jugador activo.
- `INDICE_PRIMER_JUGADOR`: índice del jugador que comenzó la partida.
- `TURNOS_JUGADOR`: cantidad de turnos de cada jugador.
- `GANADOR_IDX`: índice del jugador ganador.
- `MOTIVO_VICTORIA`: motivo por el cual terminó la partida.

Posteriormente, se almacena la información individual de cada jugador utilizando los prefijos `J0_` y `J1_`.

Los datos de cada jugador incluyen:

- `NOMBRE`: nombre del jugador.
- `ZONA`: zona actual del jugador.
- `ENERGIA_DISP`: energía disponible.
- `PREMIOS`: cantidad de premios obtenidos.
- `USO_SOPORTE`: indica si se utilizó una carta de soporte.
- `YA_ATACO`: indica si el jugador ya realizó su ataque.
- `MAZO_CARTA`: una línea por cada carta del mazo.
- `MANO_CARTA`: una línea por cada carta de la mano.
- `ACTIVO`: Pokémon activo.
- `BANCO_PKMN`: una línea por cada Pokémon ubicado en el banco.

Finalmente, se almacena el registro de eventos de la partida mediante:

- `REGISTRO_CANTIDAD`: cantidad de eventos registrados.
- `REGISTRO`: una línea por cada evento.

### Representación de Pokémon en juego

Cada Pokémon se serializa utilizando la siguiente estructura:

```text
nombre;PS;reduccionRetirada;turnoEntrada;ultimoTurnoEvolucion;energias
```

El campo `energias` almacena los tipos y cantidades de energía asociados al Pokémon, separados mediante `|`, utilizando el formato:

```text
Tipo:cantidad
```

Cuando el Pokémon no tiene energías, se utiliza el valor `NONE`.

---

## Excepciones personalizadas

El proyecto implementa excepciones propias ubicadas en el paquete `modelo/excepciones/`, con el objetivo de controlar situaciones inválidas y mantener una gestión centralizada de errores.

El funcionamiento sigue este flujo:

1. El modelo detecta una condición excepcional y lanza la excepción correspondiente.
2. `ControladorPartida` captura la excepción.
3. La vista presenta al usuario el mensaje correspondiente.

Se implementan las siguientes excepciones:

| Excepción | Descripción |
|---|---|
| `MazoInvalidoException` | Se lanza cuando un mazo incumple las reglas establecidas para su construcción. |
| `ArchivoCorruptoException` | Se lanza cuando un archivo no existe o presenta un formato incorrecto. |
| `AccionNoPermitidaException` | Se lanza cuando un jugador intenta realizar una acción que no está permitida en el estado actual de la partida. Por ejemplo, atacar durante el primer turno. |

---

## Estructuras de datos utilizadas

El proyecto utiliza diferentes estructuras de datos de Java, seleccionadas de acuerdo con las operaciones que requiere cada componente.

| Estructura | Aplicación | Justificación |
|---|---|---|
| `ArrayDeque` | Mazo y registro de batalla | Permite gestionar cartas y eventos mediante operaciones eficientes en los extremos de la colección. |
| `EnumMap` | Energías de cada Pokémon | Almacena las cantidades de energía asociadas a cada tipo, utilizando un `enum` fijo. |
| `HashMap` | Validación de mazos | Permite contar las copias de cada carta mediante su nombre. |
| `Set` | Gestión de archivos reservados | Evita duplicados en los nombres de archivos utilizados. |
| `ArrayList` | Mano y banco de Pokémon | Facilita el acceso a los elementos mediante posiciones e índices. |

### Consideraciones de implementación

- **Mazo (`ArrayDeque`):** las cartas se roban desde el frente y se devuelven al fondo de la colección. Estas operaciones tienen un costo de tiempo O(1) amortizado.
- **Registro de batalla (`ArrayDeque`):** funciona como una cola con capacidad máxima de 50 eventos. Cuando se alcanza el límite, se elimina el evento más antiguo para incorporar uno nuevo.
- **Energías (`EnumMap`):** permite asociar cada tipo de energía con su cantidad correspondiente, aprovechando que los tipos están definidos mediante un `enum`.
- **Validación (`HashMap`):** `Mazo.validar()` utiliza un mapa para contabilizar las copias de cada carta y comprobar que se respeten las restricciones.
- **Archivos (`Set`):** `GestorGuardado` utiliza un conjunto para administrar los nombres de archivo reservados y evitar duplicaciones.
- **Mano y banco (`ArrayList`):** permiten consultar y manipular cartas y Pokémon mediante sus posiciones, facilitando las operaciones que requieren acceso por índice.

---

## Organización del proyecto

El código se encuentra organizado en paquetes que separan las responsabilidades de la aplicación:

```text
proyecto-pokemon-tcg/
│
├── src/
│   ├── App.java
│   │
│   ├── modelo/
│   │   ├── excepciones/
│   │   └── ...
│   │
│   ├── controlador/
│   │   └── ...
│   │
│   └── vista/
│       └── ...
│
├── guardados/
│   ├── mazo_fuego_ejemplo.txt
│   └── partida_prueba.txt
│
└── README.md
```


La arquitectura separa las responsabilidades principales mediante tres componentes:

- **Modelo:** contiene la lógica del juego, las estructuras de datos, las reglas y la gestión de archivos.
- **Controlador:** coordina las acciones del usuario con la lógica del modelo y gestiona las excepciones.
- **Vista:** se encarga de la interacción y presentación de información al usuario.

---

**Desarrollado por:** Juan Camilo Alvarez Medina, Joan Manuel Arcila Cano y Juan Jose Cardona Rodriguez.

**Proyecto académico - MP4**
