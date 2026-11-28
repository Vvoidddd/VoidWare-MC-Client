package dev.voidware.update;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.concurrent.TimeUnit;

/** Standalone JDK-only helper, launched from a copied JAR so Windows can unlock the installed JAR. */
public final class UpdateFiles {
    private UpdateFiles() { }

    public static void safe(Path path) throws IOException {
        for (Path part = path.toAbsolutePath(); part != null; part = part.getParent())
            if (Files.isSymbolicLink(part) || Files.exists(part) && java.util.Objects.requireNonNull(Files.readAttributes(part, java.nio.file.attribute.BasicFileAttributes.class,
                    java.nio.file.LinkOption.NOFOLLOW_LINKS)).isOther()) throw new IOException("Update path contains a link or special file");
    }

    public static String hash(Path path) throws IOException {
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            try (var input = Files.newInputStream(path)) {
                byte[] buffer = new byte[8192];
                for (int count = input.read(buffer); count != -1; count = input.read(buffer)) digest.update(buffer, 0, count);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException exception) { throw new IllegalStateException(exception); }
    }

    public static void apply(Path target, Path staged, String previousHash, String nextHash) throws IOException {
        safe(target); safe(staged);
        if (!target.getFileName().toString().endsWith(".jar") || !target.getParent().getFileName().toString().equals("mods"))
            throw new IOException("Expected the installed mod JAR");
        if (!hash(target).equals(previousHash) || !hash(staged).equals(nextHash)) throw new IOException("Update checksum changed; keeping installed version");
        Path backup = target.resolveSibling(target.getFileName() + ".previous");
        safe(backup);
        Files.copy(target, backup, StandardCopyOption.REPLACE_EXISTING);
        // Copy next to the destination to guarantee the final rename stays on one filesystem.
        Path incoming = Files.createTempFile(target.getParent(), "voidware-update-", ".tmp");
        try {
            Files.copy(staged, incoming, StandardCopyOption.REPLACE_EXISTING);
            if (!hash(incoming).equals(nextHash)) throw new IOException("Update copy checksum mismatch");
            if (!hash(target).equals(previousHash)) throw new IOException("Installed JAR changed during update");
            try { Files.move(incoming, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
            catch (java.nio.file.AtomicMoveNotSupportedException exception) {
                Files.move(incoming, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally { Files.deleteIfExists(incoming); }
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 5) throw new IllegalArgumentException("Expected parent PID, installed JAR, staged JAR and checksums");
        var parent = ProcessHandle.of(Long.parseLong(args[0]));
        if (parent.isPresent()) parent.get().onExit().get(120, TimeUnit.SECONDS);
        IOException last = null;
        for (int attempt = 0; attempt < 20; attempt++) {
            try {
                apply(Path.of(args[1]), Path.of(args[2]), args[3], args[4]);
                Path.of(args[2]).toFile().deleteOnExit();
                return;
            }
            catch (IOException exception) { last = exception; Thread.sleep(500); }
        }
        throw last == null ? new IOException("Update failed") : last;
    }
}
