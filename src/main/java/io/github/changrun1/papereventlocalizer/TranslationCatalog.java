package io.github.changrun1.papereventlocalizer;

import java.util.Map;
import java.util.Optional;

public final class TranslationCatalog {
    private final String locale;
    private final Map<String, String> entries;

    public TranslationCatalog(String locale, Map<String, String> entries) {
        this.locale = locale;
        this.entries = Map.copyOf(entries);
    }

    public String locale() {
        return locale;
    }

    public int size() {
        return entries.size();
    }

    public Optional<String> find(String key) {
        return Optional.ofNullable(entries.get(key));
    }
}
