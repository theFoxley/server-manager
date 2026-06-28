package fr.wildya.servermanager.velocity.localization;

import jakarta.annotation.Nonnull;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.*;

public final class ServerManagerVelocityBundle {

    private static final String BUNDLE_NAME = "localization/ServerManagerVelocityBundle";

    private static final ResourceBundle.Control UTF8_CONTROL = new ResourceBundle.Control() {
        @Override
        public ResourceBundle newBundle(String baseName, Locale locale, String format,
                                        ClassLoader loader, boolean reload) throws IOException {
            final String bundleName = toBundleName(baseName, locale);
            final String resourceName = toResourceName(bundleName, "properties");
            final URL url = loader.getResource(resourceName);
            if (url == null) {
                return null;
            }
            final URLConnection connection = url.openConnection();
            if (reload) {
                connection.setUseCaches(false);
            }
            try (InputStream stream = connection.getInputStream();
                 InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                return new PropertyResourceBundle(reader);
            }
        }
    };

    private ServerManagerVelocityBundle() {
    }

    @Nonnull
    public static String getString(@Nonnull final Locale locale, @Nonnull final String key, final Object... args) {
        try {
            final String pattern = ResourceBundle.getBundle(BUNDLE_NAME, locale, UTF8_CONTROL).getString(key);
            return args.length == 0 ? pattern : MessageFormat.format(pattern, args);
        } catch (final MissingResourceException e) {
            return key + (args.length > 0 ? " " + Arrays.toString(args) : "");
        }
    }
}
