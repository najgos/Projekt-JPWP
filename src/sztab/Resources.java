package sztab;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;

public final class Resources {

    private Resources() {
    }

    public static BufferedImage image(String name) {
        try {
            URL url = Resources.class.getResource("/zasoby/" + name);
            if (url != null) {
                return ImageIO.read(url);
            }
            File file = new File("src/zasoby/" + name);
            if (file.isFile()) {
                return ImageIO.read(file);
            }
        } catch (IOException e) {
            System.err.println("Nie udało się wczytać zasobu " + name + ": " + e.getMessage());
        }
        return null;
    }
}
