# NoMobZone

Plugin pro Paper **26.3** (Java 25). V oblastech, které si zadáš, se nespawnují **zombie, skeletoni, creepeři a pavouci**
(anglicky: zombie, skeleton, creeper, spider). Lze rozšířit na všechna nepřátelská moby v `config.yml`.

## Použití
| Příkaz | Co dělá |
|---|---|
| `/nomob pos1` / `/nomob pos2` | označí dva rohy tam, kde stojíš |
| `/nomob create <jméno>` | vytvoří zónu mezi pos1 a pos2 (celá výška světa) |
| `/nomob create <jméno> <x1> <z1> <x2> <z2>` | zóna zadaná **4 souřadnicemi** |
| `/nomob remove <jméno>` | smaže zónu |
| `/nomob list`, `/nomob info <jméno>`, `/nomob here` | přehled |
| `/nomob clear <jméno>` | smaže nepřátele, kteří v zóně už jsou |
| `/nomob reload` | načte znovu config a zones.yml |

Oprávnění: `nomobzone.admin` (výchozí OP). Aliasy: `/nomobzone`, `/nmz`.

Vajíčka (spawn egg), spawn přes `/summon` a spawnery admina zůstávají povolené, pokud je nepřidáš do `spawn-reasons`
v configu. Zóny se ukládají do `plugins/NoMobZone/zones.yml`.

## Build
GitHub Actions (JDK 25) nebo `mvn clean package` → `target/NoMobZone-1.0.0.jar`.
