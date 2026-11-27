# Kodanda Bow (NeoForge 1.21.1)

Divine golden bow of Shree Ram with **108 astras** (8 originals + 100 from the Ramayana).

- Get it: Creative > Combat tab, `/give @s kodanda:kodanda_bow`, or craft it
  (gold block / nether star / blaze rod around a bow).
- Hold right-click to charge, release to fire. Infinite arrows.
- **R** next astra, **V** previous, **B** jump 10 ahead (all rebindable: Controls > Kodanda Bow).
- `/astra list` shows all names, `/astra <name or number>` picks one (tab-complete works), e.g. `/astra pashupatastra`.
- Flying OP (#8): hold right-click to fly and stream golden arrows that damage everything they pass through.
- Big explosions don't break terrain by default: set `DESTROY_BLOCKS = true` in `Astras.java`.
- Sun/Moon astras (Saurastra, Tejaprabhastra, Somastra) change the time of day.

## Shooting cutscene
When you release an astra, the camera swings around your body while you shoot, rides behind the arrow, then
orbits the spot where it landed. Press **N** to skip a running cutscene, or to turn the cutscene on/off.
(Flying OP has no cutscene.)
