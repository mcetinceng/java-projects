# Dungeon Simulation

A Java dungeon pathfinding simulation that uses recursive backtracking to find the optimal path from a starting room to the exit. The algorithm maximizes remaining health (breaking ties by fewest steps) while collecting a required key and handling room effects.

## Room Types
- `H` — Healing Room (+15 HP)
- `T` — Trap Room (-20 HP, reduced by active shield)
- `M` — Monster Room (-30 HP, reduced by active shield)
- `K` — Key Room (collects the exit key)
- `A` / `B` / `L` — Artifact Rooms (shield +6, shield +4, or +10 HP)
- `E` — Empty Room
- `X` — Exit / Goal Room

## How to Compile and Run

```bash
javac Main.java Player.java Room.java
java Main samples/<input_file> <output_file>