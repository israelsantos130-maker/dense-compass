# Bússola Densa (Fabric, Minecraft 26.4)

## Compilar
1. Instale o **JDK 25** e confira com `java -version`.
2. Abra um terminal nesta pasta.
3. Windows: `gradlew.bat build` · Linux/macOS: `chmod +x gradlew && ./gradlew build`
4. O mod fica em `build/libs/bussola_densa-1.0.0.jar`.

A primeira compilação baixa o Gradle e o Minecraft, então precisa de internet e demora mais.
Para testar sem instalar: `gradlew.bat runClient` (ou `./gradlew runClient`).

Sem instalar nada: envie esta pasta para um repositório no GitHub; a ação em
`.github/workflows/build.yml` compila e publica o `.jar` em *Actions > Artifacts*.

## Instalar
Instale o Fabric Loader 0.20.1+ para 26.4 e coloque na pasta `mods` o `.jar` do mod
**e o Fabric API** (versão para 26.4).

## Usar
Receita: bússola no centro e 4 barras de ouro em cruz. Clique direito para escanear
(recarga de 5 s). Com a bússola na mão, o HUD mostra a agulha 3D, a distância e a direção.

Teste rápido no criativo: `/give @s bussola_densa:dense_compass`, coloque um minério de
diamante a até 2 blocos de você e clique com o botão direito olhando para o ar.

## Ajustes
Em `DenseCompassItem.java`: `SCAN_SIZE` (lado do cubo) e `COOLDOWN_TICKS`.
