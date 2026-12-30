package local.tvhome.launcher;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;

public class Home extends Activity {
    private LinearLayout page;
    private boolean collection;
    private String focused = "";
    private static final String BROWSER_SHORTCUT = "shortcut.web.browser";
    private static final String BROWSER_NAME = "TV Bro";
    private static final String BROWSER = "com.phlox.tvwebbrowser.gecko";
    private static final String POKEMON = "shortcut.pokemon.smeraldo";
    private static final String POKEMON_NAME = "Pokémon Smeraldo";
    private boolean pokemonAvailable;
    private FrameLayout screenHost;
    private View currentScreen;
    private ViewGroup favoriteRow;
    private ViewGroup collectionFirstApps;
    private ScrollView collectionScroll;
    private int slideDirection;

    private List<String> favorites;
    private final String live = "com.tcl.tv";
    private final int white = 0xfff3f6fa;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        draw();
    }

    private void open(Intent intent) {
        try { startActivity(intent); }
        catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(this, "Funzione non disponibile", Toast.LENGTH_SHORT).show();
        }
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }

    private TextView label(String text, int size) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(white);
        return view;
    }

    private GradientDrawable surface(int fill, boolean highlight) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fill);
        bg.setCornerRadius(dp(18));
        if (highlight) bg.setStroke(dp(3), 0xfff3f6fa);
        return bg;
    }

    private LinearLayout row() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setClipChildren(false);
        row.setClipToPadding(false);
        page.addView(row);
        return row;
    }

    private void heading(String text, int size) {
        TextView title = label(text, size);
        title.setTypeface(null, Typeface.BOLD);
        title.setPadding(0, dp(16), 0, dp(9));
        page.addView(title);
    }

    private void tile(LinearLayout row, String id, String name, ResolveInfo app, Runnable click, Runnable hold) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(8), dp(5), dp(8), dp(5));
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(0, dp(app == null ? 42 : 76), 1f);
        size.setMargins(0, 0, dp(16), dp(14));
        row.addView(card, size);
        int fill = app == null ? 0xff293844 : appColor(app.activityInfo.packageName);
        FrameLayout face = new FrameLayout(this);
        card.addView(face, new LinearLayout.LayoutParams(-1, -1));
        String key = app == null ? "" : app.activityInfo.packageName;
        android.graphics.drawable.Drawable banner = app == null ? null : app.activityInfo.loadBanner(getPackageManager());
        if (app != null) {
            card.setPadding(0, 0, 0, 0);
            GradientDrawable mask = new GradientDrawable();
            mask.setColor(fill);
            mask.setCornerRadius(dp(10));
            face.setBackground(mask);
            face.setClipToOutline(true);
        }
        boolean brandedText = key.contains("netflix") || key.contains("youtube")
            || key.equals("com.tcl.waterfall.overseas") || key.equals("com.tcl.partnercustomizer");
        if (id.endsWith(POKEMON)) {
            card.setPadding(0, 0, 0, 0);
            GradientDrawable mask = new GradientDrawable();
            mask.setColor(fill);
            mask.setCornerRadius(dp(10));
            face.setBackground(mask);
            face.setClipToOutline(true);
            TextView title = label(name, 18);
            title.setGravity(Gravity.CENTER);
            face.addView(title, -1, -1);
        } else if (id.endsWith(BROWSER_SHORTCUT)) {
            TextView title = label("TV Bro", 18);
            title.setGravity(Gravity.CENTER);
            face.addView(title, -1, -1);
        } else if (banner != null && !brandedText) {
            ImageView graphic = new ImageView(this);
            graphic.setImageDrawable(banner);
            graphic.setScaleType(ImageView.ScaleType.CENTER_CROP);
            face.addView(graphic, -1, -1);
        } else {
            String text = key.contains("netflix") ? "NETFLIX"
                : key.endsWith(".tvmusic") ? "♫  YouTube Music"
                : key.contains("youtube") ? "▶  YouTube" : name;
            TextView title = label(text, app == null ? 15 : 18);
            title.setTypeface(null, Typeface.BOLD);
            title.setGravity(Gravity.CENTER);
            title.setPadding(dp(6), 0, dp(6), 0);
            title.setMaxLines(2);
            if (key.contains("netflix")) title.setTextColor(0xffff293b);
            face.addView(title, -1, -1);
        }
        card.setContentDescription(name);
        card.setFocusable(true);
        card.setId(View.generateViewId());
        if (id.endsWith(BROWSER_SHORTCUT)) {
            GradientDrawable browserBackground = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{0xff148769, 0xff07564f, 0xff153753});
            browserBackground.setCornerRadius(dp(10));
            card.setBackground(browserBackground);
        } else {
            card.setBackground(surface(fill, false));
        }
        card.setOnFocusChangeListener((v, hasFocus) -> {
            GradientDrawable outline = new GradientDrawable();
            outline.setColor(Color.TRANSPARENT);
            outline.setCornerRadius(dp(app == null && !id.endsWith(POKEMON) && !id.endsWith(BROWSER_SHORTCUT) ? 18 : 10));
            if (hasFocus) outline.setStroke(dp(2), 0xffe0f6ff);
            card.setForeground(outline);
            if (app != null) {
                face.animate().cancel();
                face.setScaleX(hasFocus ? 0.93f : 1f);
                face.setScaleY(hasFocus ? 0.86f : 1f);
                if (hasFocus) {
                    face.animate().scaleX(1f).scaleY(1f).setDuration(210)
                        .setInterpolator(new android.view.animation.DecelerateInterpolator(2.1f)).start();
                }
            }
            if (hasFocus) focused = id;
        });
        card.setOnClickListener(v -> click.run());
        if (hold != null) card.setOnLongClickListener(v -> { hold.run(); return true; });
        if (id.equals(focused)) card.requestFocus();
    }

    private int appColor(String key) {
        if (key.contains("netflix")) return 0xff101010;
        if (key.endsWith(".tvmusic")) return 0xff65162c;
        if (key.equals("com.tcl.waterfall.overseas")) return 0xffaa2637;
        if (key.equals("com.tcl.partnercustomizer")) return 0xff1d5067;
        if (key.contains("youtube")) return 0xffdf1818;
        if (key.contains("rainet")) return 0xff123da3;
        if (key.contains("mediaset")) return 0xff572d83;
        if (key.contains("amazon")) return 0xff065984;
        int[] colors = {0xff255480, 0xff48347f, 0xff126459, 0xff853756, 0xff34546f};
        return colors[Math.floorMod(key.hashCode(), colors.length)];
    }

    private String appName(ResolveInfo app) {
        switch (app.activityInfo.packageName) {
            case "com.google.android.youtube.tvmusic": return "YouTube Music";
            case "com.tcl.waterfall.overseas": return "TCL Channel";
            case "com.tcl.partnercustomizer": return "TCL Channel · Tasto";
            default: return app.loadLabel(getPackageManager()).toString();
        }
    }

    private void appRows(Map<String, ResolveInfo> apps, List<String> keys, String section) {
        LinearLayout current = null;
        for (int i = 0; i < keys.size(); i++) {
            if (i % 6 == 0) {
                current = row();
                if (i == 0) collectionFirstApps = current;
            }
            String key = keys.get(i);
            if (key.equals(BROWSER_SHORTCUT)) {
                tile(current, section + key, BROWSER_NAME, null, this::openBrowser,
                    () -> edit(key, BROWSER_NAME));
                current.getChildAt(current.getChildCount() - 1).getLayoutParams().height = dp(76);
                continue;
            }
            if (key.equals(POKEMON)) {
                tile(current, section + key, POKEMON_NAME, null, this::openPokemon,
                    () -> edit(key, POKEMON_NAME));
                current.getChildAt(current.getChildCount() - 1).getLayoutParams().height = dp(76);
                continue;
            }
            if (key.equals("tcl-original-home")) {
                tile(current, section + key, "Home vecchia TCL", null, () -> open(
                    new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                        .setClassName("com.google.android.apps.tv.launcherx",
                            "com.google.android.apps.tv.launcherx.home.HomeActivity")
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)), null);
                current.getChildAt(current.getChildCount() - 1).getLayoutParams().height = dp(76);
                continue;
            }
            ResolveInfo app = apps.get(key);
            String name = appName(app);
            Intent launch = new Intent(Intent.ACTION_MAIN).setClassName(key, app.activityInfo.name);
            tile(current, section + key, name, app, () -> open(launch), () -> edit(key, name));
        }
        if (keys.size() % 6 != 0) {
            for (int i = keys.size() % 6; i < 6; i++) {
                View space = new View(this);
                LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(0, 1, 1);
                size.rightMargin = dp(16);
                current.addView(space, size);
            }
        }
    }

    private void edit(String key, String name) {
        boolean pinned = favorites.contains(key);
        String[] actions = pinned
            ? new String[]{"Togli da In evidenza", "Cambia ordine", "Annulla"}
            : new String[]{"Metti in evidenza", "Annulla"};
        new AlertDialog.Builder(this).setTitle(name).setItems(actions, (dialog, item) -> {
            if (pinned && item == 1) {
                changeFavoriteOrder(key, name);
            } else if (item == 0) {
                if (pinned) {
                    favorites.remove(key);
                    focused = collection ? "all" + key
                        : favorites.isEmpty() ? "all" : "pin" + favorites.get(0);
                } else {
                    favorites.add(key);
                }
                saveFavorites();
            }
        }).show();
    }

    private void changeFavoriteOrder(String key, String name) {
        int oldPosition = favorites.indexOf(key);
        String[] positions = new String[favorites.size()];
        for (int i = 0; i < positions.length; i++) {
            positions[i] = "Posizione " + (i + 1) + (i == oldPosition ? " · attuale" : "");
        }
        AlertDialog picker = new AlertDialog.Builder(this)
            .setTitle("Sposta " + name)
            .setSingleChoiceItems(positions, oldPosition, (dialog, position) -> {
                dialog.dismiss();
                if (position == oldPosition) return;
                favorites.remove(oldPosition);
                favorites.add(position, key);
                focused = (collection ? "all" : "pin") + key;
                saveFavorites();
            })
            .setNegativeButton("Annulla", null)
            .create();
        picker.show();
        picker.getListView().setSelection(oldPosition);
    }

    private void saveFavorites() {
        getPreferences(MODE_PRIVATE).edit()
            .putString("favorites", String.join(",", favorites)).apply();
        draw();
    }

    private void draw() {
        String restore = focused;
        PackageManager pm = getPackageManager();
        List<ResolveInfo> found = pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER), 0);
        found.sort(Comparator.comparing(app -> app.loadLabel(pm).toString(), String.CASE_INSENSITIVE_ORDER));
        Map<String, ResolveInfo> apps = new LinkedHashMap<>();
        for (ResolveInfo app : found) {
            String key = app.activityInfo.packageName;
            if (!key.equals(getPackageName())) apps.putIfAbsent(key, app);
        }
        favorites = new ArrayList<>(Arrays.asList(getPreferences(MODE_PRIVATE).getString("favorites",
            "it.rainet.androidtv,it.mediaset.infinitytv,com.google.android.youtube.tv,com.netflix.ninja").split(",")));
        pokemonAvailable = pm.getLaunchIntentForPackage("com.retroarch.ra32") != null
            || pm.getLeanbackLaunchIntentForPackage("com.retroarch.ra32") != null;
        favorites.removeIf(key -> !apps.containsKey(key)
            && !(pokemonAvailable && POKEMON.equals(key)) && !BROWSER_SHORTCUT.equals(key));
        if (!favorites.contains(BROWSER_SHORTCUT)) favorites.add(BROWSER_SHORTCUT);
        if (pokemonAvailable && !getPreferences(MODE_PRIVATE).getBoolean("pokemonFavoriteMigrated", false)) {
            if (!favorites.contains(POKEMON)) favorites.add(POKEMON);
            getPreferences(MODE_PRIVATE).edit()
                .putBoolean("pokemonFavoriteMigrated", true)
                .putString("favorites", String.join(",", favorites)).apply();
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{0xff30384d, 0xff181b2a, 0xff0b0c14}));
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setClipChildren(false);
        page.setClipToPadding(false);
        page.setPadding(dp(55), dp(15), dp(39), dp(35));
        scroll.addView(page);
        focused = restore;
        if (!collection) {
            cinema(apps);
            return;
        }
        heading("Tutte le app", 32);
        TextView hint = label("Seleziona un’app e tieni premuto OK (al centro delle frecce).", 13);
        hint.setTextColor(0xffb7bdd1);
        hint.setPadding(0, 0, 0, dp(12));
        page.addView(hint);
        collectionScroll = scroll;
        collectionFirstApps = null;
        List<String> grid = new ArrayList<>(apps.keySet());
        int music = grid.indexOf("com.google.android.youtube.tvmusic");
        grid.add(music >= 0 ? music + 1 : grid.size(), "tcl-original-home");
        grid.add(0, BROWSER_SHORTCUT);
        if (pokemonAvailable) grid.add(0, POKEMON);
        appRows(apps, grid, "all");
        showScreen(scroll);
        if (restore.isEmpty() && collectionFirstApps != null) {
            collectionFirstApps.getChildAt(0).requestFocus();
        }

    }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        int key = event.getKeyCode();
        boolean vertical = event.getAction() == KeyEvent.ACTION_DOWN
            && (key == KeyEvent.KEYCODE_DPAD_UP || key == KeyEvent.KEYCODE_DPAD_DOWN);
        View before = vertical ? getCurrentFocus() : null;
        if (!collection && key == KeyEvent.KEYCODE_DPAD_DOWN && before != null
                && before.getParent() == favoriteRow) {
            before.playSoundEffect(SoundEffectConstants.NAVIGATION_RIGHT);
            showCollection();
            return true;
        }
        if (collection && key == KeyEvent.KEYCODE_DPAD_UP && before != null
                && collectionScroll.getScrollY() == 0
                && before.getParent() == collectionFirstApps) {
            before.playSoundEffect(SoundEffectConstants.NAVIGATION_RIGHT);
            showCinema();
            return true;
        }
        boolean handled = super.dispatchKeyEvent(event);
        View after = vertical ? getCurrentFocus() : null;
        if (before != null && after != null && before != after) {
            after.playSoundEffect(SoundEffectConstants.NAVIGATION_RIGHT);
        }
        return handled;
    }

    private void showCollection() {
        collection = true;
        focused = "";
        slideDirection = 1;
        draw();
    }

    private void showScreen(View next) {
        if (screenHost == null) {
            screenHost = new FrameLayout(this);
            screenHost.setBackgroundColor(0xff101923);
            setContentView(screenHost);
        }
        View previous = currentScreen;
        currentScreen = next;
        int direction = slideDirection;
        slideDirection = 0;
        if (previous == null || direction == 0 || screenHost.getHeight() == 0) {
            screenHost.removeAllViews();
            screenHost.addView(next, -1, -1);
            return;
        }
        previous.clearFocus();
        previous.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        int distance = screenHost.getHeight() * direction;
        next.setTranslationY(distance);
        screenHost.addView(next, -1, -1);
        android.view.animation.Interpolator easing = new android.view.animation.DecelerateInterpolator(1.35f);
        previous.animate().translationY(-distance).setDuration(470).setInterpolator(easing)
            .withEndAction(() -> screenHost.removeView(previous)).start();
        next.animate().translationY(0).setDuration(470).setInterpolator(easing).start();
    }

    private void showCinema() {
        if (collection) slideDirection = -1;
        collection = false;
        focused = "";
        draw();
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (collection) showCinema();
    }

    @Override public void onBackPressed() {
        if (collection) showCinema();
        else super.onBackPressed();
    }

    private void openBrowser() {
        Intent browser = getPackageManager().getLeanbackLaunchIntentForPackage("com.phlox.tvwebbrowser.gecko");
        if (browser == null) Toast.makeText(this, "Installa TV Bro Gecko", Toast.LENGTH_SHORT).show();
        else open(browser);
    }

    private void openPokemon() {
        String retro = "com.retroarch.ra32";
        String storage = android.os.Environment.getExternalStorageDirectory().getAbsolutePath();
        String external = storage + "/Android/data/" + retro + "/files";
        try {
            ApplicationInfo installed = getPackageManager().getApplicationInfo(retro, 0);
            open(new Intent().setClassName(retro, "com.retroarch.browser.retroactivity.RetroActivityFuture")
                .putExtra("LIBRETRO", installed.dataDir + "/cores/mgba_libretro_android.so")
                .putExtra("ROM", storage + "/RetroArch/Giochi/Pokemon-Smeraldo.gba")
                .putExtra("CONFIGFILE", external + "/retroarch.cfg")
                .putExtra("DATADIR", installed.dataDir)
                .putExtra("APK", installed.sourceDir)
                .putExtra("SDCARD", storage)
                .putExtra("EXTERNAL", external)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (PackageManager.NameNotFoundException e) {
            Toast.makeText(this, "RetroArch non installato", Toast.LENGTH_SHORT).show();
        }
    }

    private void cinema(Map<String, ResolveInfo> apps) {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xff09141b);
        for (GradientDrawable shade : new GradientDrawable[]{
            new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0xff09141b, 0xfa09141b, 0x8509141b, 0x0009141b, 0x0009141b}),
            new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, new int[]{0xff09141b, 0xe809141b, 0x0009141b, 0x0009141b})}) {
            View layer = new View(this);
            layer.setBackground(shade);
            root.addView(layer, -1, -1);
        }
        TextView brand = label("TV Home", 19);
        brand.setTypeface(null, Typeface.BOLD);
        FrameLayout.LayoutParams brandSize = new FrameLayout.LayoutParams(-2, -2);
        brandSize.setMargins(dp(58), dp(37), 0, 0);
        root.addView(brand, brandSize);

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        FrameLayout.LayoutParams heroSize = new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER_VERTICAL);
        heroSize.leftMargin = dp(58);
        root.addView(hero, heroSize);
        hero.setTranslationY(-dp(44));
        TextView title = label("TV in diretta", 49);
        title.setTypeface(null, Typeface.BOLD);
        title.setLetterSpacing(-0.05f);
        title.setSingleLine(true);
        hero.addView(title, dp(410), -2);
        TextView watch = label("▶   Guarda", 17);
        watch.setGravity(Gravity.CENTER);
        watch.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams watchSize = new LinearLayout.LayoutParams(dp(120), dp(42));
        watchSize.topMargin = dp(13);
        hero.addView(watch, watchSize);
        watch.setFocusable(true);
        watch.setOnFocusChangeListener((v, hasFocus) -> {
            watch.setTextColor(hasFocus ? 0xff10181d : white);
            watch.setBackground(surface(hasFocus ? 0xfff8eedc : 0xff34434e, hasFocus));
        });
        watch.setOnClickListener(v -> open(new Intent(Intent.ACTION_MAIN).setClassName(live, "com.tcl.player.TVActivity")));

        LinearLayout utilities = new LinearLayout(this);
        FrameLayout.LayoutParams utilitiesSize = new FrameLayout.LayoutParams(dp(155), -2,
            Gravity.TOP | Gravity.RIGHT);
        utilitiesSize.setMargins(0, dp(30), dp(42), 0);
        root.addView(utilities, utilitiesSize);
        tile(utilities, "settings", "⚙  Impostazioni", null,
            () -> open(new Intent(Settings.ACTION_SETTINGS)), null);
        View settings = utilities.getChildAt(0);
        watch.setId(View.generateViewId());
        watch.setNextFocusRightId(settings.getId());
        settings.setNextFocusLeftId(watch.getId());

        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setClipChildren(false);
        page.setClipToPadding(false);
        FrameLayout.LayoutParams shelf = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        shelf.setMargins(dp(58), 0, dp(42), dp(32));
        root.addView(page, shelf);
        heading("In evidenza", 20);
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setFocusable(false);
        scroll.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);
        scroll.setClipToPadding(false);
        scroll.setPadding(0, dp(7), 0, dp(7));
        page.addView(scroll);
        LinearLayout tiles = new LinearLayout(this);
        tiles.setClipChildren(false);
        scroll.addView(tiles);
        favoriteRow = tiles;
        int shelfWidth = getResources().getDisplayMetrics().widthPixels - dp(58) - dp(42);
        int cardWidth = Math.max(dp(72), (shelfWidth - 6 * dp(16)) / 6);
        for (String key : favorites) {
            if (BROWSER_SHORTCUT.equals(key)) {
                tile(tiles, "pin" + key, BROWSER_NAME, null, this::openBrowser,
                    () -> edit(key, BROWSER_NAME));
            } else if (POKEMON.equals(key)) {
                tile(tiles, "pin" + key, POKEMON_NAME, null, this::openPokemon,
                    () -> edit(key, POKEMON_NAME));
            } else {
                ResolveInfo app = apps.get(key);
                String name = appName(app);
                Intent launch = new Intent(Intent.ACTION_MAIN).setClassName(key, app.activityInfo.name);
                tile(tiles, "pin" + key, name, app, () -> open(launch), () -> edit(key, name));
            }
            View card = tiles.getChildAt(tiles.getChildCount() - 1);
            card.getLayoutParams().width = cardWidth;
            card.getLayoutParams().height = dp(76);
        }
        TextView more = label("↓   Scorri verso il basso per vedere tutte le app", 14);
        more.setId(View.generateViewId());
        more.setGravity(Gravity.CENTER);
        more.setPadding(dp(16), 0, dp(16), 0);
        more.setBackground(surface(0x70293844, false));
        more.setOnFocusChangeListener((view, hasFocus) ->
            more.setBackground(surface(hasFocus ? 0xff293844 : 0x70293844, hasFocus)));
        more.setFocusable(true);
        more.setOnClickListener(view -> showCollection());
        LinearLayout.LayoutParams moreSize = new LinearLayout.LayoutParams(-2, dp(32));
        moreSize.gravity = Gravity.CENTER_HORIZONTAL;
        moreSize.topMargin = dp(2);
        page.addView(more, moreSize);
        showScreen(root);
        watch.setNextFocusDownId(tiles.getChildCount() == 0 ? more.getId() : tiles.getChildAt(0).getId());
        if (!tiles.hasFocus() && !utilities.hasFocus()) watch.requestFocus();
    }
}
