package com.enthusia.donors.sandbox;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StoreLinkTest {
    @Test void publicStoreLinkHasNoSandboxPrefix() throws Exception {
        var runtime = mock(TestRuntime.class, CALLS_REAL_METHODS);
        var settings = mock(TestSettings.class);
        when(settings.storeUrl()).thenReturn("https://store.example.org/");
        var field = TestRuntime.class.getDeclaredField("settings");
        field.setAccessible(true);
        field.set(runtime, settings);
        var player = mock(Player.class);
        runtime.storeLink(player);
        var sent = ArgumentCaptor.forClass(Component.class);
        verify(player).sendMessage(sent.capture());
        assertEquals("Visit the Enthusia Store", ((TextComponent) sent.getValue()).content());
        assertEquals(settings.storeUrl(), sent.getValue().clickEvent().value());
        var tester = mock(Player.class);
        runtime.storeLink(tester, true);
        verify(tester).sendMessage(sent.capture());
        assertEquals("[TEST] Visit the Enthusia Store", ((TextComponent) sent.getValue()).content());
    }
}
