# Spelunky HD executable analysis

## Saved Ghidra project

Beads task `spelunka-qxg.1` analyzed the Steam installation of `Spelunky.exe`
using Ghidra 12.2 and Eclipse Temurin JDK 25.0.5.1+2 on Windows. Ghidra
identified the executable as 32-bit little-endian x86 with the Windows
compiler specification. The input SHA-256 was
`110e3ed29fd0bddbc8a2ce4068f056bcaaa8cdb4195c54d20451d524cbcb6921`.

On the analysis machine, open `Documents\Ghidra Projects\Spelunka.gpr` in
Ghidra, then open `/Spelunky.exe` in the project. The adjacent `Spelunka.rep`
directory contains the analysis database. Keep both together when moving the
project.

The default auto-analysis completed and the saved program reopened read-only.
Ghidra found no PDB metadata and reported unreadable target addresses in four
functions. The local `Spelunka-auto-analysis.log` next to the project records
the warnings and the successful save.
