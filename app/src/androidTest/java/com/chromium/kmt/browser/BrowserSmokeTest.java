package com.chromium.kmt.browser;

import android.webkit.WebView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

@RunWith(AndroidJUnit4.class)
public class BrowserSmokeTest {
    @Test public void opensOfflineHomeAndSurvivesRecreation() throws Exception {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            // Wait for the asynchronous WebView load instead of relying on a fixed startup delay.
            long deadline = System.currentTimeMillis() + 20000;
            boolean[] loaded = {false};
            while (!loaded[0] && System.currentTimeMillis() < deadline) {
                scenario.onActivity(activity -> {
                    WebView view = activity.findViewById(R.id.web_view);
                    loaded[0] = Navigation.HOME.equals(view.getUrl()) && view.getProgress() == 100;
                });
                if (!loaded[0]) Thread.sleep(100);
            }
            assertTrue("Offline home must finish loading", loaded[0]);
            CountDownLatch stylesReady = new CountDownLatch(1);
            AtomicReference<String> homeStyle = new AtomicReference<>();
            scenario.onActivity(activity -> {
                WebView view = activity.findViewById(R.id.web_view);
                view.evaluateJavascript("(function(){var logo=document.querySelector('.flag');"
                        + "return getComputedStyle(document.documentElement).backgroundColor==='rgb(0, 0, 148)'"
                        + "&&logo.naturalWidth>0&&getComputedStyle(logo).animationName==='rotate-sun'"
                        + "&&getComputedStyle(logo).animationPlayState==='running';})()",
                        value -> { homeStyle.set(value); stylesReady.countDown(); });
            });
            assertTrue(stylesReady.await(5, TimeUnit.SECONDS));
            assertEquals("Blue home and rotating sun must be preserved", "true", homeStyle.get());
            scenario.recreate();
            scenario.onActivity(activity -> {
                WebView view = activity.findViewById(R.id.web_view);
                assertEquals(Navigation.HOME, view.getUrl());
                assertTrue(view.getSettings().getJavaScriptEnabled());
                assertFalse(view.getSettings().getAllowUniversalAccessFromFileURLs());
            });
        }
    }
}
