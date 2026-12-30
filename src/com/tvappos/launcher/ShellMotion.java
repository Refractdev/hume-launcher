package com.tvappos.launcher;

/** Shell-only motion values. Timings and the focus ratio are visual approximations. */
final class ShellMotion {
    private ShellMotion() { }
    // Approximation from the focused and neighbouring icons in the same tvOS 26 Home image.
    static final float HOME_FOCUS_SCALE = 1.23f;
    static final float BUTTON_FOCUS_SCALE = 1.035f;
    static final float CONTROL_FOCUS_SCALE = 1.045f;
    static final float SHELF_TRAVEL = 80f;
    static final float RECENT_REST_SCALE = 0.94f;
    static final float RECENT_FOCUS_SCALE = 1.08f;
    static final long FOCUS_FAST_INPUT_MS = 120;
    static final long HOME_LABEL_MS = 160;
    static final long HOME_BLUR_MS = 300;
    static final long HOME_MOVE_MS = 220;
    static final long SHELF_CROSSFADE_MS = 300;
    static final long SHELF_ROTATE_MS = 12000;
    static final long OVERLAY_ENTER_MS = 220;
    static final long OVERLAY_EXIT_MS = 180;
    static final long OVERLAY_CLEANUP_MS = 260;
    static final long SEARCH_ENTER_MS = 220;
    static final long SEARCH_EXIT_MS = 160;
    static final long SEARCH_CLEANUP_MS = 240;
    static final long SEARCH_ITEM_MS = 200;
    static final long SEARCH_IMAGE_MS = 160;
    static final long SEARCH_DETAIL_ENTER_MS = 220;
    static final long SEARCH_DETAIL_EXIT_MS = 180;
    static final long LAUNCH_MS = 180;
    static final long BACKDROP_FADE_MS = 260;
    static final long SCREENSAVER_FADE_MS = 800;
    static final long SCREENSAVER_HOLD_MS = 25000;
    static final long MEDIA_REFRESH_MS = 1000;
    static final long MENU_TAP_MS = 350;
    static final long MENU_HOLD_MS = 600;
    static final long LAUNCH_UNLOCK_MS = 500;
    static final long SCREENSAVER_ADVANCE_MS = 1000;
    static final long PACKAGE_RELOAD_MS = 350;
    static final long ITEM_CASCADE_MS = 320;
    // Shared engine defaults retain the existing placeholder behaviour.
    static final float SPRING_FULL = 430f, SPRING_REDUCED = 750f;
    static final float DAMPING_FULL = 39f, DAMPING_REDUCED = 55f;
    static final long PAGE_ENTER_MS = 280;
    static final long EDIT_WOBBLE_MS = 190;
}
