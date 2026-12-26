package labs.fecai.deserf.cli;

import labs.fecai.deserf.core.ProbeCountingFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeserfCliTest {

    @BeforeAll
    static void installSilentFactory() {
        ProbeCountingFactory.installOnce();
    }

    @Test
    void helpPrintsModesAndFlags() {
        CliRunner.CliResult result = CliRunner.run("-h");
        assertEquals(0, result.exit());
        assertTrue(result.stdout().contains("usage:"));
        assertTrue(result.stdout().contains("list"));
        assertTrue(result.stdout().contains("forge"));
        assertTrue(result.stdout().contains("verify"));
        assertTrue(result.stdout().contains("magic"));
        assertTrue(result.stdout().contains("--json"));
    }

    @Test
    void helpFlagWinsOverMode() {
        CliRunner.CliResult result = CliRunner.run("list", "-h");
        assertEquals(0, result.exit());
        assertTrue(result.stdout().contains("usage:"));
    }

    @Test
    void versionPrintsVersion() {
        CliRunner.CliResult result = CliRunner.run("-version");
        assertEquals(0, result.exit());
        assertTrue(result.stdout().contains("deserf 0.1.0"));
    }

    @Test
    void noArgumentsIsUsageError() {
        CliRunner.CliResult result = CliRunner.run();
        assertEquals(2, result.exit());
        assertTrue(result.stderr().contains("usage:"));
    }

    @Test
    void unknownModeIsUsageError() {
        CliRunner.CliResult result = CliRunner.run("explode");
        assertEquals(2, result.exit());
        assertTrue(result.stderr().contains("unknown mode: explode"));
    }

    @Test
    void positionalArgumentAfterModeIsUsageError() {
        CliRunner.CliResult result = CliRunner.run("list", "extra");
        assertEquals(2, result.exit());
        assertTrue(result.stderr().contains("unexpected argument"));
    }

    @Test
    void unknownFlagIsUsageError() {
        CliRunner.CliResult result = CliRunner.run("list", "--stealth");
        assertEquals(2, result.exit());
        assertTrue(result.stderr().contains("unknown flag: --stealth"));
    }

    @Test
    void listPrintsUrldns() {
        CliRunner.CliResult result = CliRunner.run("list");
        assertEquals(0, result.exit());
        assertTrue(result.stdout().contains("urldns"));
        assertTrue(result.stdout().contains("HashMap"));
    }

    @Test
    void listQuietStillPrintsRegistry() {
        CliRunner.CliResult result = CliRunner.run("list", "-q");
        assertEquals(0, result.exit());
        assertTrue(result.stdout().contains("urldns"));
    }
}
