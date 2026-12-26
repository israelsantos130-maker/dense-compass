# Bússola Densa

Mod Fabric para **Minecraft 26.4** que encontra diamantes perto de você e mostra uma seta 3D até eles.

![A seta em cada direção](docs/seta.png)

## Como usar
**Receita** (bancada): bússola no centro e 4 barras de ouro em cruz.

```
  .  Ouro    .
Ouro Bússola Ouro
  .  Ouro    .
```

Clique com o botão direito para escanear um cubo de 16×16×16 ao seu redor. A recarga é de 5 segundos.
Com a bússola na mão, a seta no centro da tela aponta na direção do diamante: siga a ponta com a mira.
Quando você estiver olhando para ele, a seta vira quatro cantos em volta da mira.

## Configurar
Aperte **K** no jogo (ou use o botão no menu de pausa) para mudar área, recarga, tamanho e cor da seta.
As escolhas ficam em `config/bussola_densa.json`. Em servidor dedicado, área e recarga seguem o arquivo do servidor.

## Instalar
1. Instale o Fabric Loader 0.20.1 ou mais novo para 26.4.
2. Coloque na pasta `mods` o **Fabric API** e o `.jar` deste mod.

## Compilar
- **Pelo GitHub:** cada envio gera o `.jar` em *Actions > (última execução) > Artifacts*.
- **No computador:** com JDK 25, rode `gradlew.bat build` (Windows) ou `./gradlew build`.
  O resultado fica em `build/libs/`.

## Onde mudar as coisas
| Quero mudar... | Arquivo |
|---|---|
| Área, recarga, cor e tamanho da seta | `src/main/java/.../Config.java` |
| Quais blocos são procurados e mensagens do clique | `src/main/java/.../DenseCompassItem.java` |
| Texto de distância abaixo da seta | `src/client/java/.../CompassHud.java` |
| Formato da seta | `src/client/java/.../ArrowRenderer.java` |
| Receita | `src/main/resources/data/bussola_densa/recipe/dense_compass.json` |
| Traduções | `src/main/resources/assets/bussola_densa/lang/` |
| Aparência do item | `src/main/resources/assets/bussola_densa/models/item/dense_compass.json` |

## Contribuir
Faça um *fork*, altere, confira se o build fica verde e abra um *pull request*.
Problemas e ideias vão em *Issues*.

## Licença
[CC0 1.0](LICENSE): domínio público. Pode usar, copiar, modificar e publicar sem pedir permissão.
