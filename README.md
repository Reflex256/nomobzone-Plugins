# NoMobZone

Plugin pro Paper **26.3** (Java 25).

**Co dělá:** v zónách, které si zadáš, **creeper nezničí okolí** (žádné díry v zemi, zničené bloky). Hráči a zvířata
v dosahu výbuchu zranění dostávají dál. Mobové se v zónách spawnují normálně.

Volitelně (v `config.yml` přepnout `spawn-blocking: true`) se v zónách přestanou spawnovat zombie, skeletoni,
creepeři a pavouci.

## Použití
| Příkaz | Co dělá |
|---|---|
| `/nomob pos1` / `/nomob pos2` | označí dva rohy tam, kde stojíš |
| `/nomob create <jméno>` | vytvoří zónu mezi pos1 a pos2 (celá výška světa) |
| `/nomob create <jméno> <x1> <z1> <x2> <z2>` | zóna zadaná **4 souřadnicemi** |
| `/nomob remove <jméno>` | smaže zónu |
| `/nomob list`, `/nomob info <jméno>`, `/nomob here` | přehled |
| `/nomob clear <jméno>` | smaže nepřátele, kteří v zóně právě jsou |
| `/nomob reload` | načte znovu config a zones.yml |

Oprávnění: `nomobzone.admin` (výchozí OP). Aliasy: `/nomobzone`, `/nmz`.

## Výbuchy
- `explosions.creeper-no-block-damage: true` – creeper v zóně (nebo těsně vedle) nezničí žádný blok v zóně.
- `explosions.all-explosions-no-block-damage: true` – to samé pro TNT, ghasty, wither, postele atd.

## Build
GitHub Actions (JDK 25) nebo `mvn clean package` → `target/NoMobZone-1.1.0.jar`.
