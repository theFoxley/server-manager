package fr.wildya.servermanager.common.utils;

import jakarta.annotation.Nonnull;

import java.util.Locale;
import java.util.ResourceBundle;

public interface IWithServerManagerCommonBundle {

    @Nonnull
    default ResourceBundle getResourceBundle(@Nonnull final Locale locale) {
        return ResourceBundle.getBundle("ServerManagerCommon", locale);
    }

    @Nonnull
    String getBundleKey();

    @Nonnull
    default String toLocalizedString(@Nonnull final Locale locale) {
        return getResourceBundle(locale).getString(getBundleKey());
    }
}
