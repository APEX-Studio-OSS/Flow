package com.flow.apex;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;

import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "SystemBarScrim")
public class SystemBarScrimPlugin extends Plugin {

    private View statusBarScrimView;
    private View navigationBarScrimView;
    private boolean isDimmed = false;
    private final float maxScrimOpacity = 0.42f;
    private final long animDurationIn = 180;
    private final long animDurationOut = 160;

    // Restore configurations (contrast enforcement)
    private boolean originalNavBarContrastEnforced;
    private boolean originalStatusBarContrastEnforced;
    private boolean isEdgeToEdgeSet = false;

    // Current transition state trackers
    private int lastBaseStatusColor;
    private int lastBaseNavColor;
    private int currentStatusBarColor;
    private int currentNavigationBarColor;
    private ValueAnimator activeAnimator;

    @Override
    public void load() {
        super.load();
        getBridge().getActivity().runOnUiThread(() -> {
            Activity activity = getBridge().getActivity();
            
            // Create non-interactive status bar scrim view
            statusBarScrimView = new View(activity);
            statusBarScrimView.setBackgroundColor(Color.TRANSPARENT);
            statusBarScrimView.setClickable(false);
            statusBarScrimView.setFocusable(false);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                statusBarScrimView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            }

            // Create non-interactive navigation bar scrim view
            navigationBarScrimView = new View(activity);
            navigationBarScrimView.setBackgroundColor(Color.TRANSPARENT);
            navigationBarScrimView.setClickable(false);
            navigationBarScrimView.setFocusable(false);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                navigationBarScrimView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            }
            navigationBarScrimView.setTag("navigation_bar_scrim");

            // Bind layout insets listener
            Window window = activity.getWindow();
            ViewGroup decorView = (ViewGroup) window.getDecorView();

            if (Build.VERSION.SDK_INT == 29) {
                int nightModeFlags = activity.getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
                boolean isNight = nightModeFlags == android.content.res.Configuration.UI_MODE_NIGHT_YES;
                int initialNavColor = isNight ? Color.parseColor("#121212") : Color.parseColor("#FAFAFA");
                navigationBarScrimView.setBackgroundColor(initialNavColor);
                if (navigationBarScrimView.getParent() == null) {
                    decorView.addView(navigationBarScrimView);
                }
            }

            ViewCompat.setOnApplyWindowInsetsListener(decorView, (v, insets) -> {
                updateScrimBounds(insets);
                
                // Track insets and notify JS
                notifyInsetsChanged(insets);

                return insets;
            });
        });
    }

    private void updateScrimBounds(WindowInsetsCompat insets) {
        if (statusBarScrimView == null || navigationBarScrimView == null || insets == null) {
            return;
        }

        Insets statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars());
        Insets navigationBarInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars());
        boolean isKeyboardVisible = insets.isVisible(WindowInsetsCompat.Type.ime());

        int statusBarHeight = statusBarInsets.top;

        // Position Status Bar scrim View
        FrameLayout.LayoutParams statusParams = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            statusBarHeight
        );
        statusParams.gravity = Gravity.TOP;
        statusBarScrimView.setLayoutParams(statusParams);

        // Position Navigation Bar scrim View
        FrameLayout.LayoutParams navParams;
        if (isKeyboardVisible) {
            navParams = new FrameLayout.LayoutParams(0, 0);
        } else {
            int navLeft = navigationBarInsets.left;
            int navRight = navigationBarInsets.right;
            int navBottom = navigationBarInsets.bottom;

            if (navBottom > 0) {
                navParams = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    navBottom
                );
                navParams.gravity = Gravity.BOTTOM;
            } else if (navRight > 0) {
                navParams = new FrameLayout.LayoutParams(
                    navRight,
                    ViewGroup.LayoutParams.MATCH_PARENT
                );
                navParams.gravity = Gravity.RIGHT;
            } else if (navLeft > 0) {
                navParams = new FrameLayout.LayoutParams(
                    navLeft,
                    ViewGroup.LayoutParams.MATCH_PARENT
                );
                navParams.gravity = Gravity.LEFT;
            } else {
                navParams = new FrameLayout.LayoutParams(0, 0);
            }
        }
        navigationBarScrimView.setLayoutParams(navParams);
    }

    @PluginMethod
    public void getInsets(PluginCall call) {
        getBridge().getActivity().runOnUiThread(() -> {
            try {
                Window window = getBridge().getActivity().getWindow();
                ViewGroup decorView = (ViewGroup) window.getDecorView();
                WindowInsetsCompat insets = ViewCompat.getRootWindowInsets(decorView);
                if (insets != null) {
                    float density = getContext().getResources().getDisplayMetrics().density;
                    Insets statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars());
                    Insets navigationBarInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars());
                    boolean isKeyboardVisible = insets.isVisible(WindowInsetsCompat.Type.ime());
                    int keyboardHeightPx = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
                    
                    JSObject data = new JSObject();
                    data.put("statusBarHeight", statusBarInsets.top / density);
                    data.put("navigationBarHeight", navigationBarInsets.bottom / density);
                    data.put("navigationBarInsetLeft", navigationBarInsets.left / density);
                    data.put("navigationBarInsetRight", navigationBarInsets.right / density);
                    data.put("navigationBarInsetBottom", navigationBarInsets.bottom / density);
                    data.put("keyboardHeight", isKeyboardVisible ? (keyboardHeightPx / density) : 0f);
                    data.put("keyboardVisible", isKeyboardVisible);
                    call.resolve(data);
                } else {
                    JSObject data = new JSObject();
                    data.put("statusBarHeight", 24f);
                    data.put("navigationBarHeight", 48f);
                    data.put("navigationBarInsetLeft", 0f);
                    data.put("navigationBarInsetRight", 0f);
                    data.put("navigationBarInsetBottom", 48f);
                    data.put("keyboardHeight", 0f);
                    data.put("keyboardVisible", false);
                    call.resolve(data);
                }
            } catch (Exception e) {
                call.reject("Failed to get insets: " + e.getMessage());
            }
        });
    }

    private void notifyInsetsChanged(WindowInsetsCompat insets) {
        if (insets == null) return;
        
        float density = getContext().getResources().getDisplayMetrics().density;
        
        Insets statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars());
        Insets navigationBarInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars());
        boolean isKeyboardVisible = insets.isVisible(WindowInsetsCompat.Type.ime());
        int keyboardHeightPx = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
        
        float statusBarHeight = statusBarInsets.top / density;
        float navigationBarHeight = navigationBarInsets.bottom / density;
        float navigationBarInsetLeft = navigationBarInsets.left / density;
        float navigationBarInsetRight = navigationBarInsets.right / density;
        float navigationBarInsetBottom = navigationBarInsets.bottom / density;
        float keyboardHeight = isKeyboardVisible ? (keyboardHeightPx / density) : 0f;
        
        JSObject data = new JSObject();
        data.put("statusBarHeight", statusBarHeight);
        data.put("navigationBarHeight", navigationBarHeight);
        data.put("navigationBarInsetLeft", navigationBarInsetLeft);
        data.put("navigationBarInsetRight", navigationBarInsetRight);
        data.put("navigationBarInsetBottom", navigationBarInsetBottom);
        data.put("keyboardHeight", keyboardHeight);
        data.put("keyboardVisible", isKeyboardVisible);
        
        notifyListeners("insetsChanged", data);
    }

    @PluginMethod
    public void show(PluginCall call) {
        getBridge().getActivity().runOnUiThread(() -> {
            try {
                Activity activity = getBridge().getActivity();
                Window window = activity.getWindow();

                String statusColorHex = call.getString("statusBarColor", "#FAFAFA");
                String navColorHex = call.getString("navigationBarColor", "#FAFAFA");
                int baseStatusColor = Color.parseColor(statusColorHex);
                int baseNavColor = Color.parseColor(navColorHex);

                int statusStart;
                int navStart;

                if (!isDimmed) {
                    // Save original contrast flags only
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        originalNavBarContrastEnforced = window.isNavigationBarContrastEnforced();
                        originalStatusBarContrastEnforced = window.isStatusBarContrastEnforced();
                    }

                    statusStart = baseStatusColor;
                    navStart = baseNavColor;
                } else {
                    // Cancel active animator
                    if (activeAnimator != null) {
                        activeAnimator.cancel();
                    }
                    statusStart = currentStatusBarColor;
                    navStart = currentNavigationBarColor;
                }

                // 4. Configure Activity edge-to-edge only on Android 15+ (API >= 35)
                if (!isEdgeToEdgeSet) {
                    if (Build.VERSION.SDK_INT >= 35) {
                        WindowCompat.setDecorFitsSystemWindows(window, false);
                    } else {
                        WindowCompat.setDecorFitsSystemWindows(window, true);
                    }
                    isEdgeToEdgeSet = true;
                }

                // 8. Disable contrast enforcement
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    window.setNavigationBarContrastEnforced(false);
                    window.setStatusBarContrastEnforced(false);
                }

                ViewGroup decorView = (ViewGroup) window.getDecorView();

                if (statusBarScrimView.getParent() == null) {
                    decorView.addView(statusBarScrimView);
                }
                if (navigationBarScrimView.getParent() == null) {
                    decorView.addView(navigationBarScrimView);
                }

                WindowInsetsCompat currentInsets = ViewCompat.getRootWindowInsets(decorView);
                if (currentInsets != null) {
                    updateScrimBounds(currentInsets);
                }

                statusBarScrimView.bringToFront();
                navigationBarScrimView.bringToFront();

                // Save parameters for dynamic color tracking
                lastBaseStatusColor = baseStatusColor;
                lastBaseNavColor = baseNavColor;

                // Calculate final target dimmed colors
                int statusEnd = compositeWithBlack(baseStatusColor, maxScrimOpacity);
                int navEnd = compositeWithBlack(baseNavColor, maxScrimOpacity);

                // Select system-icon appearance based on luminance of target dimmed colors
                boolean statusIconsDark = isColorLight(statusEnd);
                boolean navIconsDark = isColorLight(navEnd);
                setSystemBarIconsDark(window, statusIconsDark, navIconsDark);

                // Animate color change over 180ms
                ArgbEvaluator evaluator = new ArgbEvaluator();
                activeAnimator = ValueAnimator.ofFloat(0f, 1f);
                activeAnimator.setDuration(animDurationIn);
                activeAnimator.setInterpolator(new LinearInterpolator());
                activeAnimator.addUpdateListener(animation -> {
                    float fraction = animation.getAnimatedFraction();
                    int currentStatus = (int) evaluator.evaluate(fraction, statusStart, statusEnd);
                    int currentNav = (int) evaluator.evaluate(fraction, navStart, navEnd);

                    currentStatusBarColor = currentStatus;
                    currentNavigationBarColor = currentNav;

                    statusBarScrimView.setBackgroundColor(currentStatus);
                    navigationBarScrimView.setBackgroundColor(currentNav);

                    if (Build.VERSION.SDK_INT < 35) {
                        window.setStatusBarColor(currentStatus);
                        window.setNavigationBarColor(currentNav);
                    }
                });
                activeAnimator.start();

                isDimmed = true;
                call.resolve();
            } catch (Exception e) {
                call.reject("Failed to show native system-bar scrim: " + e.getMessage());
            }
        });
    }

    @PluginMethod
    public void hide(PluginCall call) {
        getBridge().getActivity().runOnUiThread(() -> {
            try {
                Activity activity = getBridge().getActivity();
                Window window = activity.getWindow();

                if (activeAnimator != null) {
                    activeAnimator.cancel();
                }

                // Do not restore stale captured states: read explicit targets passed from JS
                String statusColorHex = call.getString("statusBarColor", "#FAFAFA");
                String navColorHex = call.getString("navigationBarColor", "#FAFAFA");
                boolean statusBarIconsDark = call.getBoolean("statusBarIconsDark", true);
                boolean navBarIconsDark = call.getBoolean("navigationBarIconsDark", true);

                int targetStatusColor = Color.parseColor(statusColorHex);
                int targetNavColor = Color.parseColor(navColorHex);

                int statusStart = currentStatusBarColor;
                int statusEnd = targetStatusColor;
                int navStart = currentNavigationBarColor;
                int navEnd = targetNavColor;

                // Animate color restoration over 160ms
                ArgbEvaluator evaluator = new ArgbEvaluator();
                activeAnimator = ValueAnimator.ofFloat(0f, 1f);
                activeAnimator.setDuration(animDurationOut);
                activeAnimator.setInterpolator(new LinearInterpolator());
                activeAnimator.addUpdateListener(animation -> {
                    float fraction = animation.getAnimatedFraction();
                    int currentStatus = (int) evaluator.evaluate(fraction, statusStart, statusEnd);
                    int currentNav = (int) evaluator.evaluate(fraction, navStart, navEnd);

                    currentStatusBarColor = currentStatus;
                    currentNavigationBarColor = currentNav;

                    statusBarScrimView.setBackgroundColor(currentStatus);
                    navigationBarScrimView.setBackgroundColor(currentNav);

                    if (Build.VERSION.SDK_INT < 35) {
                        window.setStatusBarColor(currentStatus);
                        window.setNavigationBarColor(currentNav);
                    }
                });

                activeAnimator.addListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        if (!isDimmed) {
                            removeScrimViews();

                            // Restore original contrast configurations
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                window.setNavigationBarContrastEnforced(originalNavBarContrastEnforced);
                                window.setStatusBarContrastEnforced(originalStatusBarContrastEnforced);
                            }

                            if (Build.VERSION.SDK_INT < 35) {
                                window.setStatusBarColor(targetStatusColor);
                                window.setNavigationBarColor(targetNavColor);
                            }

                            // Explicitly restore the target icon styles
                            setSystemBarIconsDark(window, statusBarIconsDark, navBarIconsDark);
                        }
                    }
                });
                activeAnimator.start();

                isDimmed = false;
                call.resolve();
            } catch (Exception e) {
                call.reject("Failed to hide native system-bar scrim: " + e.getMessage());
            }
        });
    }

    @Override
    protected void handleOnResume() {
        super.handleOnResume();
        getBridge().getActivity().runOnUiThread(() -> {
            if (isDimmed) {
                ViewGroup decorView = (ViewGroup) getBridge().getActivity().getWindow().getDecorView();
                statusBarScrimView.bringToFront();
                navigationBarScrimView.bringToFront();
                WindowInsetsCompat currentInsets = ViewCompat.getRootWindowInsets(decorView);
                if (currentInsets != null) {
                    updateScrimBounds(currentInsets);
                }

                // Maintain dimmed color and state
                int statusEnd = compositeWithBlack(lastBaseStatusColor, maxScrimOpacity);
                int navEnd = compositeWithBlack(lastBaseNavColor, maxScrimOpacity);

                statusBarScrimView.setBackgroundColor(statusEnd);
                navigationBarScrimView.setBackgroundColor(navEnd);

                Activity activity = getBridge().getActivity();
                Window window = activity.getWindow();
                if (Build.VERSION.SDK_INT < 35) {
                    window.setStatusBarColor(statusEnd);
                    window.setNavigationBarColor(navEnd);
                }

                boolean statusIconsDark = isColorLight(statusEnd);
                boolean navIconsDark = isColorLight(navEnd);
                setSystemBarIconsDark(window, statusIconsDark, navIconsDark);
            }
        });
    }

    private int compositeWithBlack(int baseColor, float opacity) {
        int r = Color.red(baseColor);
        int g = Color.green(baseColor);
        int b = Color.blue(baseColor);
        int a = Color.alpha(baseColor);

        int newR = Math.round(r * (1.0f - opacity));
        int newG = Math.round(g * (1.0f - opacity));
        int newB = Math.round(b * (1.0f - opacity));

        return Color.argb(a, newR, newG, newB);
    }

    private boolean isColorLight(int color) {
        double r = Color.red(color) / 255.0;
        double g = Color.green(color) / 255.0;
        double b = Color.blue(color) / 255.0;

        // Relative luminance
        double luminance = 0.2126 * r + 0.7152 * g + 0.0722 * b;
        return luminance > 0.5;
    }

    private void setSystemBarIconsDark(Window window, boolean statusBarDark, boolean navBarDark) {
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, window.getDecorView());
        if (controller != null) {
            controller.setAppearanceLightStatusBars(statusBarDark);
            controller.setAppearanceLightNavigationBars(navBarDark);
        }
    }

    private void removeScrimViews() {
        if (statusBarScrimView != null && statusBarScrimView.getParent() != null) {
            ((ViewGroup) statusBarScrimView.getParent()).removeView(statusBarScrimView);
        }
        if (Build.VERSION.SDK_INT != 29) {
            if (navigationBarScrimView != null && navigationBarScrimView.getParent() != null) {
                ((ViewGroup) navigationBarScrimView.getParent()).removeView(navigationBarScrimView);
            }
        }
    }
}
