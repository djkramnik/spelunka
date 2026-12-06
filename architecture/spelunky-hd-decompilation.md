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

## Reading two game functions

Beads task `spelunka-qxg.2` verified both functions with the command-line
decompiler. The function names below are Ghidra's default labels for their
entry addresses.

| Function | Logic visible in the decompiler |
| --- | --- |
| `FUN_00407fe0` | Opens `Data/Animations/allanimations.wad`, checks for a `!` marker, and reads six integers on the record branch. |
| `FUN_0048c1f0` | Calls a helper with the `.sav` and `.bak` paths, then with the `.tmp` and `.sav` paths. Each call is retried once if it returns a nonzero result. |

To regenerate the two local `.c` files, close this project in the desktop app
to release its lock. From the repository root, run the following in PowerShell
with the installed JDK available through `JAVA_HOME` or `PATH`.

```powershell
$analyzer = Join-Path $env:LOCALAPPDATA 'Programs\ghidra_12.2_PUBLIC\support\analyzeHeadless.bat'
$projects = Join-Path ([Environment]::GetFolderPath('MyDocuments')) 'Ghidra Projects'
$scripts = (Resolve-Path 'tools\ghidra').Path
$output = Join-Path (Get-Location).Path '.local\spelunky-hd\decompiled'
$options = @('-process', 'Spelunky.exe', '-readOnly', '-noanalysis', '-scriptPath', $scripts,
             '-postScript', 'ExportSpelunkyExamples.java', $output)
& $analyzer $projects Spelunka @options
```

The script checks the executable hash before using the recorded addresses.
It writes `FUN_00407fe0.c` and `FUN_0048c1f0.c` in the output directory,
replacing earlier exports. The files contain Ghidra's reconstructed pseudocode.
Types and helper names can change as the project is annotated.
