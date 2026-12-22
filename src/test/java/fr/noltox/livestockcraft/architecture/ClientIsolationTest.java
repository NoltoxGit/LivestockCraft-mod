package fr.noltox.livestockcraft.architecture;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Common code must never load client-only classes: a dedicated server has none of them and crashes. Client code lives
 * in a {@code client} package, a client entrypoint ({@code *Client*} or {@code *ModMenu*} class under
 * {@code platform}) or a {@code MixinEnvironment.Env.CLIENT} mixin.
 */
class ClientIsolationTest {

	private static final Path SOURCES = Path.of(Objects.requireNonNull(System.getProperty("livestockcraft.resources"),
		"System property livestockcraft.resources is not set: run the tests through Gradle")).resolveSibling("java");
	private static final Pattern CLIENT_IMPORT = Pattern.compile(
		"^import (static )?(net\\.minecraft\\.client|com\\.mojang\\.blaze3d|software\\.bernie\\.geckolib\\.(renderer|model)"
			+ "|fr\\.noltox\\.livestockcraft\\.client)\\.", Pattern.MULTILINE);

	@Test
	void commonCodeHasNoClientImports() throws IOException {
		List<Path> files;
		try (Stream<Path> walk = Files.walk(SOURCES)) {
			files = walk.filter(path -> path.toString().endsWith(".java")).toList();
		}
		assertFalse(files.isEmpty(), "No Java source found under " + SOURCES);
		List<String> offenders = files.stream().filter(path -> !isClientSide(path)).filter(ClientIsolationTest::importsClient)
			.map(path -> SOURCES.relativize(path).toString().replace('\\', '/')).sorted().toList();
		assertEquals(List.of(), offenders, "Common code imports client-only classes");
	}

	/** Jade is optional: only the compat package may load its classes, so the mod still starts without it. */
	@Test
	void onlyTheJadeCompatPackageImportsJade() throws IOException {
		assertOnlyImportedFrom("/compat/jade/", "import snownee.jade.");
	}

	/** Advanced Loot Info is optional too. */
	@Test
	void onlyTheAliCompatPackageImportsAli() throws IOException {
		assertOnlyImportedFrom("/compat/ali/", "import com.yanny.");
	}

	private static void assertOnlyImportedFrom(String compatPackage, String apiImport) throws IOException {
		List<String> offenders;
		try (Stream<Path> walk = Files.walk(SOURCES)) {
			offenders = walk.filter(path -> path.toString().endsWith(".java"))
				.map(path -> SOURCES.relativize(path).toString().replace('\\', '/'))
				.filter(relative -> !relative.contains(compatPackage))
				.filter(relative -> read(SOURCES.resolve(relative)).contains(apiImport)).sorted().toList();
		}
		assertEquals(List.of(), offenders, "Code outside " + compatPackage + " has: " + apiImport);
	}

	private static boolean isClientSide(Path path) {
		String relative = SOURCES.relativize(path).toString().replace('\\', '/');
		return relative.contains("/client/")
			// Mod Menu only loads on the client.
			|| (relative.contains("/platform/") && path.getFileName().toString().matches(".*(Client|ModMenu).*"))
			|| read(path).contains("MixinEnvironment.Env.CLIENT");
	}

	private static boolean importsClient(Path path) {
		return CLIENT_IMPORT.matcher(read(path)).find();
	}

	private static String read(Path path) {
		try {
			return Files.readString(path, UTF_8);
		} catch (IOException e) {
			throw new IllegalStateException("Cannot read " + path, e);
		}
	}
}
