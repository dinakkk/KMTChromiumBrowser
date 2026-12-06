package com.chromium.kmt.browser;
import org.junit.Test;
import static org.junit.Assert.*;

public class NavigationTest {
    @Test public void resolvesHomeWebsitesAndEncodedSearch() {
        assertEquals(Navigation.HOME, Navigation.resolve("  "));
        assertEquals("https://example.com/path?q=a", Navigation.resolve("example.com/path?q=a"));
        assertEquals("HTTP://example.com", Navigation.resolve("HTTP://example.com"));
        assertEquals("https://www.kmt.org.tw/search?q=%E6%B0%91%E6%AC%8A%20%26%20a", Navigation.resolve("民權 & a"));
        assertEquals("https://localhost:8080", Navigation.resolve("localhost:8080"));
    }
    @Test public void blocksActiveSchemesAndMalformedExplicitUrls() {
        assertNull(Navigation.resolve("javascript:alert(1)"));
        assertNull(Navigation.resolve("file:///etc/passwd"));
        assertNull(Navigation.resolve("https://"));
        assertFalse(Navigation.isWebUrl("content://private/data"));
    }
}
