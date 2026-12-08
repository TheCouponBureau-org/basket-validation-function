package org.thecouponbureau.validate.basket;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Provides metadata about the Basket Validation SDK build.
 */
public final class BasketValidationSdk {

    private static final String VERSION_RESOURCE = "/basket-validator-version.properties";
    private static final String VERSION = loadVersion();

    private BasketValidationSdk() {
    }

    public static String getVersion() {
        return VERSION;
    }

    private static String loadVersion() {
        Package sdkPackage = BasketValidationSdk.class.getPackage();
        if (sdkPackage != null && !isBlank(sdkPackage.getImplementationVersion())) {
            return sdkPackage.getImplementationVersion();
        }

        Properties properties = new Properties();
        try (InputStream input = BasketValidationSdk.class.getResourceAsStream(VERSION_RESOURCE)) {
            if (input != null) {
                properties.load(input);
                String resourceVersion = properties.getProperty("version");
                if (!isBlank(resourceVersion)) {
                    return resourceVersion.trim();
                }
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read Basket Validation SDK version.", exception);
        }

        return "unknown";
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
