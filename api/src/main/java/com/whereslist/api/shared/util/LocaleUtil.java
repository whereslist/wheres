package com.whereslist.api.shared.util;

import org.springframework.context.i18n.LocaleContextHolder;

/**
 * Util class for Locale.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public class LocaleUtil {

    public static final String DEFAULT_LOCALE = "en-US";

    /**
     * The language code in accordance with BCP 47 (Best Current Practice).
     * See also: ISO 639-1 and ISO 3166-1 Alpha-2.
     *
     * @return the language code
     */
    public static String getLocaleFull() {
        String lang = LocaleContextHolder.getLocale().getLanguage();
        String country = LocaleContextHolder.getLocale().getCountry();
        return lang + "-" + country;
    }
}
