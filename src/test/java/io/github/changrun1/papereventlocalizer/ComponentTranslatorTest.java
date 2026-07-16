package io.github.changrun1.papereventlocalizer;

import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ComponentTranslatorTest {
    @Test
    void recursivelyTranslatesDeathComponent() {
        TranslationCatalog catalog = new TranslationCatalog("zh_tw", Map.of(
                "death.attack.mob", "%1$s 被 %2$s 殺死了",
                "entity.minecraft.zombie", "殭屍"));
        Component input = Component.translatable("death.attack.mob",
                Component.text("Alex"), Component.translatable("entity.minecraft.zombie"));

        assertEquals("Alex 被 殭屍 殺死了", new ComponentTranslator().render(input, catalog));
    }

    @Test
    void usesFallbackAndAppendsChildren() {
        Component input = Component.translatable("missing.key", "Fallback %s", Component.text("A"))
                .append(Component.text("!"));
        assertEquals("Fallback A!", new ComponentTranslator().render(input, new TranslationCatalog("zh_tw", Map.of())));
    }
}
