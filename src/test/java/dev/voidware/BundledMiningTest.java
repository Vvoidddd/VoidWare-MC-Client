package dev.voidware;

import java.io.ByteArrayInputStream;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BundledMiningTest {
    @Test void finalJarCarriesPinnedEngineAndItsNativeDependency() throws Exception {
        try (var jar = new ZipFile(Path.of(System.getProperty("voidware.testJar")).toFile())) {
            var entry = jar.getEntry("META-INF/jars/baritone-api-fabric-1.17.0.jar");
            assertNotNull(entry, "The downloadable JAR must work without a separate Baritone install");
            byte[] bytes;
            try (var input = jar.getInputStream(entry)) { bytes = input.readAllBytes(); }
            assertEquals("a1646893c2a6338ea6bf1a3bdecf2cd743ede61e31a4324bd79a82f3d03360f9", HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)));
            boolean nativeLibrary = false;
            try (var nested = new ZipInputStream(new ByteArrayInputStream(bytes))) {
                for (var item = nested.getNextEntry(); item != null; item = nested.getNextEntry()) {
                    if (item.getName().equals("META-INF/jars/nether-pathfinder-1.6.jar")) nativeLibrary = true;
                }
            }
            assertTrue(nativeLibrary, "Baritone's nested runtime dependency must be distributed too");
            assertNotNull(jar.getEntry("licenses/baritone-lgpl-3.0.txt"));
            assertNotNull(jar.getEntry("licenses/baritone-notice.txt"));
        }
    }
}
