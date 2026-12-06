package local.monocreate.tradeoffset;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

final class OffsetConfig {
    private static final System.Logger LOGGER = System.getLogger("monocreate_trade_offset");
    private final Path path;
    private int yOffset = 16;

    OffsetConfig(Path path) {
        this.path = path;
    }

    int yOffset() {
        return yOffset;
    }

    void reload() {
        try {
            if (Files.notExists(path)) {
                Files.createDirectories(path.getParent());
                Files.writeString(path, """
                        # Trade Cycling button vertical offset in GUI pixels.
                        # Positive = down, negative = up, 0 = original position.
                        # Save, then close and reopen the trading screen to apply.
                        # Allowed range: -1000 to 1000. Default: 16.
                        y_offset=16
                        """, StandardCharsets.UTF_8);
            }
            var properties = new Properties();
            try (var reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
            int value = Integer.parseInt(properties.getProperty("y_offset", "16").trim());
            if (value < -1000 || value > 1000) {
                throw new IllegalArgumentException("y_offset must be between -1000 and 1000");
            }
            yOffset = value;
        } catch (IOException | IllegalArgumentException exception) {
            LOGGER.log(System.Logger.Level.WARNING,
                    "Cannot read " + path + "; keeping y_offset=" + yOffset, exception);
        }
    }
}
