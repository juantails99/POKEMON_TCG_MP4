## Pokémon TCG Pocket - MP4

Integrantes

Juan Camilo Alvarez Medina - 2569416

Joan Manuel Arcila Cano - 2569151

Juan Jose Cardona Rodriguez - 2569066

## Clonar y ejecutar

Requiere Java 21 y Git.

    git clone https://github.com/juantails99/POKEMON_TCG_MP4.git

    cd POKEMON_TCG_MP4/proyecto-pokemon-tcg

    javac -d out src/App.java src/modelo/*.java src/modelo/excepciones/*.java src/controlador/*.java src/vista/*.java

    java -cp out App

## Archivos de guardado

Texto plano UTF-8 con líneas CLAVE=VALOR, guardado en guardados/ por modelo/GestorGuardado.java (las vistas no tocan archivos). 

Ejemplos: guardados/mazo_ejemplo.txt y guardados/pp.txt.

Mazo (MAZO_V1): una línea CARTA=nombre por carta, en orden.

MAZO_V1

CANTIDAD=20

CARTA=Charmander

Partida (PARTIDA_V1): cabecera con TURNO, INDICE_ACTIVO, INDICE_PRIMER_JUGADOR, TURNOS_JUGADOR, GANADOR_IDX y MOTIVO_VICTORIA. 

Luego, por cada jugador (prefijo J0_ o J1_): NOMBRE, ZONA, ENERGIA_DISP, PREMIOS, USO_SOPORTE, YA_ATACO, una línea por carta en MAZO_CARTA y MANO_CARTA, ACTIVO y una línea BANCO_PKMN por Pokémon del banco. Al final, el registro (REGISTRO_CANTIDAD y líneas REGISTRO=).

Un Pokémon en juego se escribe nombre;PS;reduccionRetirada;turnoEntrada;ultimoTurnoEvolucion;energias, donde energias es Tipo:cantidad separadas por | o NONE.

## Excepciones propias

Están en modelo/excepciones: el modelo las lanza, el ControladorPartida las atrapa y la vista muestra el mensaje. MazoInvalidoException aplica cuando el mazo incumple las reglas, ArchivoCorruptoException cuando un archivo no existe o está mal formado, y AccionNoPermitidaException cuando una acción no está permitida en ese momento, como atacar en el turno 1.

## Estructuras de datos

El mazo y el registro de batalla son ArrayDeque: el mazo se roba del frente y devuelve cartas al fondo en O(1), y el registro es una cola de máximo 50 eventos que descarta el más antiguo. Las energías de cada Pokémon van en un EnumMap, por ser un enum fijo y mantener un orden estable al guardar. Mazo.validar() usa un HashMap para contar copias por nombre, GestorGuardado un Set de nombres de archivo reservados, y la mano y el banco son ArrayList por el acceso por posición.
