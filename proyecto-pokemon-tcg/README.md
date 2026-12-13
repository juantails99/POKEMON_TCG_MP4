## Pokémon TCG Pocket - MP3

Simulador de duelos 1 vs 1 de Pokémon TCG en Java.

Esta versión se hizo de nuevo desde cero: se reorganizó con MVC (modelo, vista, controlador) y se agregó modo consola y modo gráfico, rendirse, primer turno al azar, más energías y más cartas.

## Cómo se juega

Cada jugador elige un mazo de 20 cartas (Fuego, Agua, Eléctrico, Psíquico o uno personalizado) y un Pokémon activo inicial. Se escoje al azar que jugador actuará primero, quién empieza puede adjuntar energía, jugar entrenadores, colocar Pokémon en el banco, evolucionar, retirar el activo, o rendirse, pero no se podrá atacar en el turno 1. Termina el turno, y gana quien consiga 3 puntos de premio, deje al rival sin Pokémon en juego o vea rendirse a su oponente.

## Integrantes

Juan Camilo Alvarez Medina - 2569416

Joan Manuel Arcila Cano - 2569151

Juan Jose Cardona Rodriguez - 2569066

## Clonar y ejecutar

Requiere Java 21.


    git clone https://github.com/juantails99/POKEMON_TCG_MP3.git
    cd POKEMON_TCG_MP3/proyecto-pokemon-tcg
    javac -d out src/App.java src/modelo/*.java src/controlador/*.java src/vista/*.java
    java -cp out App