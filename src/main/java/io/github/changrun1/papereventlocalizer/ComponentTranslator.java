package io.github.changrun1.papereventlocalizer;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.KeybindComponent;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.TranslationArgument;
import net.kyori.adventure.text.TranslatableComponent;

import java.util.ArrayList;
import java.util.List;

public final class ComponentTranslator {
    public String render(Component component, TranslationCatalog catalog) {
        StringBuilder result = new StringBuilder(renderSelf(component, catalog));
        for (Component child : component.children()) {
            result.append(render(child, catalog));
        }
        return result.toString();
    }

    private String renderSelf(Component component, TranslationCatalog catalog) {
        if (component instanceof TextComponent text) {
            return text.content();
        }
        if (component instanceof TranslatableComponent translatable) {
            List<String> args = new ArrayList<>();
            for (TranslationArgument argument : translatable.arguments()) {
                Object value = argument.value();
                args.add(value instanceof Component child ? render(child, catalog) : String.valueOf(value));
            }
            String pattern = catalog.find(translatable.key())
                    .orElseGet(() -> translatable.fallback() == null ? translatable.key() : translatable.fallback());
            return MinecraftFormat.format(pattern, args);
        }
        if (component instanceof KeybindComponent keybind) {
            return catalog.find(keybind.keybind()).orElse(keybind.keybind());
        }
        return "";
    }
}
