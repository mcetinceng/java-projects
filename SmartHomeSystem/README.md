# Smart Home System

A Java simulation of a smart home management system that controls smart devices over a timeline, handles scheduled on/off events, and tracks energy and storage consumption.

## Supported Devices
- **SmartPlug:** Tracks power consumption ($E = V \cdot I \cdot t$) based on plug-in state, ampere value, and active duration.
- **SmartCamera:** Tracks storage usage ($\text{MB/min} \times t$) while switched on.
- **SmartLamp:** Supports adjustable kelvin (`2000K–6500K`) and brightness (`0%–100%`).
- **SmartColorLamp:** Extends `SmartLamp` with hexadecimal RGB color mode (`0x000000–0xFFFFFF`).

## Key Features
- Event-driven time progression (`SetInitialTime`, `SetTime`, `SkipMinutes`, `Nop`, `SetSwitchTime`)
- Automatic device ordering by next scheduled switch time (`Comparable`)
- Full device lifecycle management (`Add`, `Remove`, `Switch`, `ChangeName`, `PlugIn`, `PlugOut`)
- Status reporting via `ZReport`

## How to Compile and Run

```bash
javac SmartDevice.java SmartHomeSystem.java
java SmartHomeSystem samples/<input_file> <output_file>