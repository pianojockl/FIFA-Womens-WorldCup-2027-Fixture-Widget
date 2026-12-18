package org.pianojockl.worldcupbrazil2027;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.view.View;
import android.view.Window;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

/**
 * Draws the app edge-to-edge on every Android version while keeping toolbars
 * below the status bar and content clear of the navigation bar.
 */
final class EdgeToEdge {
    private EdgeToEdge() {
    }

    static void apply(Activity activity, View root, View appBar) {
        Window window = activity.getWindow();
        WindowCompat.setDecorFitsSystemWindows(window, false);
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.setNavigationBarContrastEnforced(false);
        }

        final int baseLeft = root.getPaddingLeft();
        final int baseRight = root.getPaddingRight();
        final int baseBottom = root.getPaddingBottom();
        final int appBarBaseLeft = appBar == null ? 0 : appBar.getPaddingLeft();
        final int appBarBaseTop = appBar == null ? 0 : appBar.getPaddingTop();
        final int appBarBaseRight = appBar == null ? 0 : appBar.getPaddingRight();

        ViewCompat.setOnApplyWindowInsetsListener(root, new androidx.core.view.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsetsCompat onApplyWindowInsets(View view, WindowInsetsCompat insets) {
                Insets bars = insets.getInsets(
                        WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
                );
                view.setPadding(
                        baseLeft + bars.left,
                        root.getPaddingTop(),
                        baseRight + bars.right,
                        baseBottom + bars.bottom
                );
                if (appBar != null) {
                    appBar.setPadding(
                            appBarBaseLeft + bars.left,
                            appBarBaseTop + bars.top,
                            appBarBaseRight + bars.right,
                            appBar.getPaddingBottom()
                    );
                }
                return insets;
            }
        });
        ViewCompat.requestApplyInsets(root);

        boolean isNight = (activity.getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, root);
        if (controller != null) {
            controller.setAppearanceLightStatusBars(!isNight);
            controller.setAppearanceLightNavigationBars(!isNight);
        }
    }
}
