package fr.noltox.livestockcraft.config;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;

import java.util.Map;
import java.util.regex.Pattern;

/** The config file is user input: any text must parse or fail with a {@link SimpleToml.ParseException}. */
// PMD does not know that @FuzzTest is a JUnit test.
@SuppressWarnings("PMD.TestClassWithoutTestCases")
class SimpleTomlFuzzTest {

	private static final Pattern KEY = Pattern.compile("([A-Za-z0-9_-]+\\.)?[A-Za-z0-9_-]+");

	@FuzzTest(maxDuration = "1m")
	void parseOnlyFailsWithParseException(FuzzedDataProvider data) {
		Map<String, Object> values;
		try {
			values = SimpleToml.parse(data.consumeRemainingAsString());
		} catch (SimpleToml.ParseException expected) {
			return;
		}
		values.keySet().forEach(key -> assertTrue(KEY.matcher(key).matches(), "unexpected key: " + key));
	}
}
