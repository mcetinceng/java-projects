# 2D Platform Game

A 2D side-scrolling platformer game built with Java and JavaFX. The player navigates platforms, collects apples to earn score and clear spikes, uses a temporary magnet power-up, and activates a spike destroyer skill while avoiding hazards.

## Controls
- **`A` / `D`** or **`Left` / `Right`**: Move horizontally
- **`W`** or **`Up`**: Jump
- **`Space`**: Destroy the closest spike (costs 5 score)

## Features
- Tile-based level loading from `level.txt` and sprite-sheet animation (`GameObject`)
- Dynamic camera tracking across the game world
- Periodic spawning of apples, spikes, and magnet power-ups (25% chance)
- Magnet radius effect that pulls nearby apples for 10 seconds with a countdown timer
- Every 2 apples collected increases score by 1 and removes a random spike

## Requirements
- Java JDK (with JavaFX SDK configured)

## How to Compile and Run

Run from inside the `PlatformGame` directory so `level.txt` and `assets/` paths resolve correctly:

```bash
javac --module-path <path-to-javafx-lib> --add-modules javafx.controls *.java
java --module-path <path-to-javafx-lib> --add-modules javafx.controls GameEngine