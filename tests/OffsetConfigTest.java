package local.monocreate.tradeoffset;

import java.nio.file.Files;

public final class OffsetConfigTest {
    public static void main(String[] args) throws Exception {
        var directory = Files.createTempDirectory("trade-offset-test-");
        var file = directory.resolve("offset.properties");
        try {
            var config = new OffsetConfig(file);
            config.reload();
            check(Files.exists(file) && config.yOffset() == 16, "create default");
            Files.writeString(file, "y_offset=24\n");
            config.reload();
            check(config.yOffset() == 24, "reload positive offset");
            Files.writeString(file, "y_offset=-8\n");
            config.reload();
            check(config.yOffset() == -8, "negative offset");
            Files.writeString(file, "y_offset=0\n");
            config.reload();
            check(config.yOffset() == 0, "zero offset");
            for (var invalid : new String[]{"oops", "1001", "-1001"}) {
                Files.writeString(file, "y_offset=" + invalid + "\n");
                config.reload();
                check(config.yOffset() == 0, "retain last valid value: " + invalid);
            }
            Files.writeString(file, "# no setting\n");
            config.reload();
            check(config.yOffset() == 16, "missing key uses default");
            System.out.println("PASS: defaults, hot reload, signed offsets, zero, invalid values");
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(directory);
        }
    }

    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
    }
}
