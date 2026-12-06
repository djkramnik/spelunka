// Export two verified Spelunky HD functions as C-like pseudocode.
// @category Spelunka

import java.nio.file.Files;
import java.nio.file.Path;

import ghidra.app.decompiler.DecompInterface;
import ghidra.app.decompiler.DecompileResults;
import ghidra.app.script.GhidraScript;
import ghidra.program.model.listing.Function;

public class ExportSpelunkyExamples extends GhidraScript {
    private static final String EXECUTABLE_SHA256 =
        "110e3ed29fd0bddbc8a2ce4068f056bcaaa8cdb4195c54d20451d524cbcb6921";

    @Override
    public void run() throws Exception {
        String[] args = getScriptArgs();
        if (args.length != 1) {
            throw new IllegalArgumentException("Pass the local output directory as the script argument.");
        }
        if (!EXECUTABLE_SHA256.equalsIgnoreCase(currentProgram.getExecutableSHA256())) {
            throw new IllegalArgumentException("The example addresses are for a different Spelunky.exe build.");
        }
        Path output = Path.of(args[0]);
        DecompInterface decompiler = new DecompInterface();
        try {
            if (!decompiler.openProgram(currentProgram)) {
                throw new IllegalStateException(decompiler.getLastMessage());
            }
            String animation = decompile(decompiler, 0x00407fe0L);
            String save = decompile(decompiler, 0x0048c1f0L);
            Files.createDirectories(output);
            Files.writeString(output.resolve("FUN_00407fe0.c"), animation);
            Files.writeString(output.resolve("FUN_0048c1f0.c"), save);
            println("Exported both functions to " + output.toAbsolutePath());
        } finally {
            decompiler.dispose();
        }
    }

    private String decompile(DecompInterface decompiler, long entry) {
        Function function = getFunctionAt(toAddr(entry));
        if (function == null) {
            throw new IllegalStateException(String.format("Missing analyzed function at 0x%08x", entry));
        }
        DecompileResults result = decompiler.decompileFunction(function, 60, monitor);
        if (!result.decompileCompleted() || result.getDecompiledFunction() == null) {
            throw new IllegalStateException(function.getName() + ": " + result.getErrorMessage());
        }
        return result.getDecompiledFunction().getC();
    }
}
