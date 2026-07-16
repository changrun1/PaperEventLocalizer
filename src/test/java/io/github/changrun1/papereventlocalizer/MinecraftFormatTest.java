package io.github.changrun1.papereventlocalizer;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MinecraftFormatTest {
    @Test
    void supportsSequentialAndIndexedArguments() {
        assertEquals("Alex 被 Zombie 殺死了", MinecraftFormat.format("%1$s 被 %2$s 殺死了", List.of("Alex", "Zombie")));
        assertEquals("Alex fell", MinecraftFormat.format("%s %s", List.of("Alex", "fell")));
    }

    @Test
    void preservesPercentAndMissingArguments() {
        assertEquals("100% %2$s", MinecraftFormat.format("100%% %2$s", List.of("Alex")));
    }
}
