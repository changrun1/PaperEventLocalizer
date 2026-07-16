package io.github.changrun1.papereventlocalizer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MojangTranslationDownloaderTest {
    @Test
    void parsesFlatMinecraftLanguageFile() {
        TranslationCatalog catalog = MojangTranslationDownloader.parseCatalog("zh_tw",
                "{\"advancements.story.mine_stone.title\":\"石器時代\",\"death.attack.fall\":\"%1$s 摔死了\"}");
        assertEquals(2, catalog.size());
        assertEquals("石器時代", catalog.find("advancements.story.mine_stone.title").orElseThrow());
    }
}
