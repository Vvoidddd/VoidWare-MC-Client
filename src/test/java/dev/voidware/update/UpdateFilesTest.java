package dev.voidware.update;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class UpdateFilesTest {
    @TempDir Path root;

    @Test void rejectsForeignOriginsAndUnboundedDownloads() throws Exception {
        String hash = "a".repeat(64);
        String url = "https://vvoidddd.github.io/VoidWare-MC-Client/downloads/voidware-" + hash + ".jar";
        AutoUpdater.validateArtifact(url, hash, 1024);
        assertThrows(java.io.IOException.class, () -> AutoUpdater.validateArtifact(url.replace("https:", "http:"), hash, 1024));
        assertThrows(java.io.IOException.class, () -> AutoUpdater.validateArtifact(url + "?redirect=evil", hash, 1024));
        assertThrows(java.io.IOException.class, () -> AutoUpdater.validateArtifact(url, hash, 33L * 1024 * 1024));
        assertThrows(java.io.IOException.class, () -> AutoUpdater.validateArtifact(url, "../other", 1024));
        Path wrongJar = root.resolve("wrong.jar");
        try (var zip = new java.util.zip.ZipOutputStream(Files.newOutputStream(wrongJar))) {
            zip.putNextEntry(new java.util.zip.ZipEntry("fabric.mod.json"));
            zip.write("{\"id\":\"another_mod\"}".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            zip.closeEntry();
            zip.putNextEntry(new java.util.zip.ZipEntry("voidware-build.properties"));
            zip.write("build=123".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            zip.closeEntry();
        }
        assertThrows(java.io.IOException.class, () -> AutoUpdater.buildInfo(wrongJar));
    }

    @Test void replacesOnlyTheExpectedJarAndKeepsBackup() throws Exception {
        Path mods = Files.createDirectories(root.resolve("mods"));
        Path target = Files.writeString(mods.resolve("voidware.jar"), "old build");
        Path other = Files.writeString(mods.resolve("another-mod.jar"), "leave alone");
        Path next = Files.writeString(root.resolve("next.download"), "new build");
        String oldHash = UpdateFiles.hash(target), newHash = UpdateFiles.hash(next);
        assertThrows(java.io.IOException.class, () -> UpdateFiles.apply(target, next, oldHash, "0".repeat(64)));
        assertEquals("old build", Files.readString(target));
        UpdateFiles.apply(target, next, oldHash, newHash);
        assertEquals("new build", Files.readString(target));
        assertEquals("old build", Files.readString(mods.resolve("voidware.jar.previous")));
        assertEquals("leave alone", Files.readString(other));
        // A second installer or updater changed the target: never overwrite that newer version.
        assertThrows(java.io.IOException.class, () -> UpdateFiles.apply(target, next, oldHash, newHash));
    }

    @Test void helperWaitsForParentBeforeReplacingJar() throws Exception {
        Path mods = Files.createDirectories(root.resolve("mods"));
        Path target = Files.writeString(mods.resolve("voidware.jar"), "old");
        Path next = Files.writeString(root.resolve("next.download"), "new");
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        String testClasses = Path.of(Sleeper.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
        String mainClasses = System.getProperty("voidware.testJar");
        assertNotNull(mainClasses, "Run through Gradle to test the final remapped JAR helper");
        Process parent = new ProcessBuilder(java, "-cp", testClasses, Sleeper.class.getName()).start();
        Process helper = new ProcessBuilder(java, "-cp", mainClasses, UpdateFiles.class.getName(), Long.toString(parent.pid()),
                target.toString(), next.toString(), UpdateFiles.hash(target), UpdateFiles.hash(next))
                .redirectErrorStream(true).redirectOutput(root.resolve("helper.log").toFile()).start();
        try {
            Thread.sleep(500);
            assertTrue(parent.isAlive());
            assertEquals("old", Files.readString(target), "Must not replace the running client's JAR");
            parent.destroy();
            assertTrue(helper.waitFor(20, TimeUnit.SECONDS));
            assertEquals(0, helper.exitValue(), Files.readString(root.resolve("helper.log")));
            assertEquals("new", Files.readString(target));
            assertFalse(Files.exists(next), "Completed update must remove its staged download");
        } finally { parent.destroyForcibly(); helper.destroyForcibly(); }
    }

    public static final class Sleeper {
        private Sleeper() { }
        public static void main(String[] args) throws Exception { Thread.sleep(30_000); }
    }
}
