# Backlog MVP - Kayab: Hijo del Trueno

Revision BA basada en:
- `KAYAB_GDD_SIMPLIFICADO.md`
- `KAYAB_TDD_SIMPLIFICADO.md`
- `KAYAB_VS_JDD_COMPARISON.md`

## Objetivo del MVP

Construir un primer slice vertical del Capitulo 1 que permita:
- cargar un nivel simple desde TMX/Tiled,
- mover y saltar con doble salto,
- disparar flechas horizontales,
- enfrentar un enemigo basico,
- ver HUD de vida y puntaje,
- validar que el juego corre en Desktop sin crashear.

## Reglas de alcance

- El nivel se carga desde `.tmx`, no desde JSON.
- El primer slice no incluye bosses, cinematicas, guardado SQLite ni mundos 2-4.
- El disparo diagonal y el enemigo escudo quedan para un slice posterior.
- El checkpoint dentro del nivel no entra en el MVP; el progreso persistente se maneja al terminar un mundo o boss.
- El guardado persistente debe hacerse en una base de datos SQLite nativa de Android; no se usa un archivo plano para almacenar el progreso.

## Historias de usuario priorizadas

| ID | Historia | Criterios de aceptacion | Prioridad | Dependencias |
|---|---|---|---|---|
| MVP-01 | Como desarrollador quiero cargar un nivel simple desde un archivo `.tmx` del mapa para que el escenario no quede hardcodeado en codigo. | El juego carga un mapa de prueba; detecta tiles solidos; spawnea al jugador desde OBJECTS; cambiar el `.tmx` no exige tocar `Level.java`. | P0 | Base del juego |
| MVP-02 | Como jugador quiero moverme izquierda/derecha, saltar y hacer doble salto para que pueda recorrer plataformas y superar huecos. | Movimiento y salto funcionan al mismo tiempo; el doble salto solo ocurre una vez en el aire; al tocar suelo se reinicia. | P0 | MVP-01 |
| MVP-03 | Como jugador quiero disparar una flecha horizontal para derrotar enemigos y probar el combate basico. | La flecha sale en la direccion actual; tiene rango/caducidad; respeta cooldown; impacta y daña al enemigo. | P0 | MVP-02 |
| MVP-04 | Como jugador quiero enfrentar un enemigo basico para validar patrulla, ataque y puntuacion. | Patrulla horizontal; al detectar al jugador se detiene y dispara; recibe dano; al morir suma puntos. | P0 | MVP-03 |
| MVP-05 | Como jugador quiero ver HUD basico para entender vida y puntaje durante la partida. | Se muestran corazones y score en pantalla; los valores cambian al recibir dano y sumar puntos. | P0 | MVP-02, MVP-04 |
| MVP-06 | Como desarrollador quiero un smoke test en Desktop para verificar que el juego abre, carga el nivel y no crashea en una corrida corta. | Compila y arranca en Desktop; llega a una pantalla jugable o al primer nivel; no hay crash en la ruta feliz. | P0 | MVP-01 a MVP-05 |
| MVP-07 | Como jugador quiero disparar en diagonal para poder atacar enemigos en altura y desde angulos no horizontales. | Se define una sola variante consistente con los docs base; si se mantiene el TDD, es diagonal ascendente. | P1 | MVP-03 |
| MVP-08 | Como jugador quiero un enemigo con escudo para obligar a usar el disparo diagonal o una posicion distinta. | Bloquea flechas horizontales frontales; recibe dano por diagonal; tiene HP mayor que el basico. | P1 | MVP-07 |
| MVP-09 | Como jugador quiero que el progreso se guarde al terminar un mundo para retomar la partida sin perder todo el avance. | Se crea/carga un registro SQLite; guarda `current_world`, `score`, `hp` y `worlds_complete`; no guarda dentro del nivel. | P1 | MVP-06 |
| MVP-10 | Como jugador quiero feedback minimo de accion para sentir respuesta inmediata al jugar. | Hay al menos una respuesta visible y una sonora por salto, disparo, impacto y muerte; sin sistema complejo de efectos. | P1 | MVP-02, MVP-03, MVP-04 |
| MVP-11 | Como usuario quiero una nota corta de build y playtest para poder ejecutar el prototipo y probarlo rapido. | Documento breve con build, run y checklist de prueba; no mezcla diseno ni historia. | P2 | MVP-06 |

## Orden sugerido para construir el primer prototipo

1. MVP-01 - Carga de nivel TMX.
2. MVP-02 - Movimiento, salto y doble salto.
3. MVP-03 - Disparo horizontal.
4. MVP-04 - Enemigo basico.
5. MVP-05 - HUD basico.
6. MVP-06 - Smoke test Desktop.

Con ese orden se obtiene un vertical slice jugable y verificable en pocas horas.

## Historias fuera del primer slice

- MVP-07 disparo diagonal.
- MVP-08 enemigo escudo.
- MVP-09 guardado SQLite y continuar partida.
- Cinematicas.
- Bosses.
- Mundos 2, 3 y 4.
- Efectos fakeados complejos como lluvia, humo, parallax y shake.

## Notas BA

- El backlog debe mantenerse alineado con los documentos base.
- Si se cambia la mecanica de disparo diagonal, debe actualizarse tanto el GDD como el TDD.
- El primer objetivo no es completar el juego, sino dejar un slice vertical estable y ampliable.
