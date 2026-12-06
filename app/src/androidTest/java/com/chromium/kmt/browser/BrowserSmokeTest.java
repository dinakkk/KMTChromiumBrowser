package com.chromium.kmt.browser;

import android.content.Intent;
import android.webkit.WebView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class BrowserSmokeTest {
    // A continuously animated WebView on Android 6 may never satisfy ActivityScenario's
    // wait-for-idle launch condition. Observe lifecycle/content directly instead.
    private MainActivity awaitHome(MainActivity previous) throws Exception {
        AtomicReference<MainActivity> found = new AtomicReference<>();
        long deadline = System.currentTimeMillis() + 30000;
        while (found.get() == null && System.currentTimeMillis() < deadline) {
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                for (android.app.Activity activity : ActivityLifecycleMonitorRegistry.getInstance()
                        .getActivitiesInStage(Stage.RESUMED)) {
                    if (activity instanceof MainActivity && activity != previous) {
                        WebView view = activity.findViewById(R.id.web_view);
                        if (Navigation.HOME.equals(view.getUrl()) && view.getProgress() == 100)
                            found.set((MainActivity) activity);
                    }
                }
            });
            if (found.get() == null) Thread.sleep(100);
        }
        assertNotNull("Offline home must finish loading in a resumed activity", found.get());
        return found.get();
    }
    @Test public void opensOfflineHomeAndSurvivesRecreation() throws Exception {
        var instrumentation = InstrumentationRegistry.getInstrumentation();
        var context = instrumentation.getTargetContext();
        context.startActivity(new Intent(context, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        MainActivity first = awaitHome(null);
        try {
            CountDownLatch stylesReady = new CountDownLatch(1);
            AtomicReference<String> homeStyle = new AtomicReference<>();
            instrumentation.runOnMainSync(() -> {
                WebView view = first.findViewById(R.id.web_view);
                assertTrue(view.getSettings().getJavaScriptEnabled());
                assertFalse(view.getSettings().getAllowUniversalAccessFromFileURLs());
                view.evaluateJavascript("(function(){var logo=document.querySelector('.flag');"
                        + "return getComputedStyle(document.documentElement).backgroundColor==='rgb(0, 0, 148)'"
                        + "&&logo.naturalWidth>0&&getComputedStyle(logo).animationName==='rotate-sun'"
                        + "&&getComputedStyle(logo).animationPlayState==='running';})()",
                        value -> { homeStyle.set(value); stylesReady.countDown(); });
            });
            assertTrue(stylesReady.await(5, TimeUnit.SECONDS));
            assertEquals("Blue home and rotating sun must be preserved", "true", homeStyle.get());
            instrumentation.runOnMainSync(first::recreate);
            MainActivity restored = awaitHome(first);
            instrumentation.runOnMainSync(restored::finish);
        } finally {
            instrumentation.runOnMainSync(() -> { if (!first.isDestroyed()) first.finish(); });
        }
    }
}
