package org.telegram.ui;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.DropMod;
import org.telegram.messenger.DropModCloud;
import org.telegram.messenger.DropModUpdater;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.INavigationLayout;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.IconBackgroundColors;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;

import static org.telegram.messenger.LocaleController.getString;

// DropGram settings: a hub with one page per feature.
public class DropModSettingsActivity extends UniversalFragment {

    private static final int PAGE_HUB = 0, PAGE_GLASS = 1, PAGE_GHOST = 2, PAGE_MESSAGES = 3, PAGE_COUPLE = 4, PAGE_THEMES = 5, PAGE_BANNER = 6, PAGE_LOOK = 7, PAGE_OTHER = 8;
    private static final int OPEN_LOOK = 8, OPEN_OTHER = 9;
    private static final int GLASS_ANIMATED = 13;
    private static final int LOOK_ICONS = 60, LOOK_RESTART = 61, FONT_BASE = 70;
    private static final int OTHER_KEEPALIVE = 80, OTHER_CALLS = 81, OTHER_BADGES = 82, OTHER_EXPORT = 83, OTHER_IMPORT = 84;
    private static final int REQUEST_EXPORT = 2028, REQUEST_IMPORT = 2029, REQUEST_PLUGIN = 2030;
    private static final int OPEN_PLUGINS = 90, PLUGIN_INSTALL = 91;
    private boolean fontChanged;

    private static final int OPEN_GLASS = 1, OPEN_GHOST = 2, OPEN_MESSAGES = 3, OPEN_COUPLE = 4, OPEN_THEMES = 5, OPEN_BANNER = 6, CHECK_UPDATE = 7;
    private static final int GLASS_TOGGLE = 10, GLASS_PICK = 11, GLASS_RESET = 12, GLASS_LIQUID = 14;
    private static final int GHOST_ONLINE = 20, GHOST_TYPING = 21, GHOST_READ = 22, GHOST_STORIES = 23, GHOST_SCHEDULED = 24;
    private static final int KEEP_DELETED = 30, KEEP_EDITS = 31, CLEAR_STORE = 32;
    private static final int COUPLE_VISIBLE = 40, COUPLE_BREAK = 41, COUPLE_PARTNER = 42;
    private static final int BANNER_PICK = 50, BANNER_DELETE = 51;
    private static final int THEME_BASE = 100, INVITE_BASE = 1000, IGNORED_BASE = 5000;

    private static final int REQUEST_BACKGROUND = 2026, REQUEST_BANNER = 2027;

    private static final String[][] THEMES = {
        {"drop_lilac.attheme", "DropGram Lilac"},
        {"drop_mint.attheme", "DropGram Mint"},
        {"drop_amoled.attheme", "DropGram AMOLED"},
        {"drop_crimson.attheme", "DropGram Crimson"},
    };

    private final int page;
    private boolean bannerUploading;

    public DropModSettingsActivity() {
        this(PAGE_HUB);
    }

    public DropModSettingsActivity(int page) {
        this.page = page;
    }

    @Override
    protected CharSequence getTitle() {
        switch (page) {
            case PAGE_GLASS: return getString(R.string.DropModGlassTitle);
            case PAGE_GHOST: return getString(R.string.DropModGhostHeader);
            case PAGE_MESSAGES: return getString(R.string.DropModMessagesHeader);
            case PAGE_COUPLE: return getString(R.string.DropModCoupleHeader);
            case PAGE_THEMES: return getString(R.string.DropModThemesHeader);
            case PAGE_BANNER: return getString(R.string.DropModBannerTitle);
            case PAGE_LOOK: return getString(R.string.DropModLookTitle);
            case PAGE_OTHER: return getString(R.string.DropModOtherTitle);
            default: return getString(R.string.DropModTitle);
        }
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        DropMod.load();
        switch (page) {
            case PAGE_GLASS: fillGlass(items); break;
            case PAGE_GHOST: fillGhost(items); break;
            case PAGE_MESSAGES: fillMessages(items); break;
            case PAGE_COUPLE: fillCouple(items); break;
            case PAGE_THEMES: fillThemes(items); break;
            case PAGE_BANNER: fillBanner(items); break;
            case PAGE_LOOK: fillLook(items); break;
            case PAGE_OTHER: fillOther(items); break;
            default: fillHub(items);
        }
    }

    private static UItem row(int id, IconBackgroundColors color, int icon, CharSequence title, CharSequence subtitle) {
        return SettingsActivity.SettingCell.Factory.of(id, color.top, color.bottom, icon, title, subtitle);
    }

    private void fillHub(ArrayList<UItem> items) {
        items.add(UItem.asShadow(null));
        items.add(row(OPEN_GLASS, IconBackgroundColors.PURPLE, R.drawable.settings_features, getString(R.string.DropModGlassTitle), getString(R.string.DropModGlassSubtitle)));
        items.add(row(OPEN_BANNER, IconBackgroundColors.BLUE_LIGHT, R.drawable.settings_account, getString(R.string.DropModBannerTitle), getString(R.string.DropModBannerSubtitle)));
        items.add(row(OPEN_LOOK, IconBackgroundColors.CYAN, R.drawable.settings_language, getString(R.string.DropModLookTitle), getString(R.string.DropModLookSubtitle)));
        items.add(row(OPEN_THEMES, IconBackgroundColors.ORANGE, R.drawable.settings_chat, getString(R.string.DropModThemesHeader), getString(R.string.DropModThemesSubtitle)));
        items.add(UItem.asShadow(null));
        int invites = DropModCloud.myCouple(currentAccount) == null ? DropModCloud.invites(currentAccount).size() : 0;
        DropModCloud.Couple couple = DropModCloud.myCouple(currentAccount);
        CharSequence coupleSubtitle = couple != null ? "💞 " + userName(couple.partnerId) + " · " + LocaleController.formatPluralString("DropModTogetherDays", couple.days())
            : invites > 0 ? "💌 " + LocaleController.formatPluralString("DropModCoupleInvites", invites) : getString(R.string.DropModCoupleSubtitle);
        items.add(row(OPEN_COUPLE, IconBackgroundColors.RED, R.drawable.settings_gift, getString(R.string.DropModCoupleHeader), coupleSubtitle));
        items.add(row(OPEN_GHOST, IconBackgroundColors.GRAY, R.drawable.settings_privacy, getString(R.string.DropModGhostHeader), ghostSummary()));
        items.add(row(OPEN_MESSAGES, IconBackgroundColors.GREEN, R.drawable.settings_data, getString(R.string.DropModMessagesHeader), getString(R.string.DropModMessagesSubtitle)));
        items.add(row(OPEN_OTHER, IconBackgroundColors.BLUE_DEEP, R.drawable.settings_devices, getString(R.string.DropModOtherTitle), getString(R.string.DropModOtherSubtitle)));
        items.add(UItem.asShadow(null));
        items.add(row(OPEN_PLUGINS, IconBackgroundColors.PURPLE, R.drawable.settings_features, getString(R.string.DropModPluginsTitle), getString(R.string.DropModPluginsSubtitle)));
        items.add(UItem.asButton(PLUGIN_INSTALL, R.drawable.msg_download, getString(R.string.DropModPluginInstall)));
        items.add(UItem.asShadow(getString(R.string.DropModPluginWarning)));
        items.add(row(CHECK_UPDATE, IconBackgroundColors.BLUE, R.drawable.settings_faq, getString(R.string.DropModCheckUpdate), LocaleController.formatString(R.string.DropModVersion, DropModUpdater.currentVersionCode())));
        items.add(UItem.asShadow(null));
    }

    private CharSequence ghostSummary() {
        int on = (DropMod.ghostOnline ? 1 : 0) + (DropMod.ghostTyping ? 1 : 0) + (DropMod.ghostRead ? 1 : 0) + (DropMod.ghostStories ? 1 : 0);
        return on == 0 ? getString(R.string.DropModGhostOff) : LocaleController.formatString(R.string.DropModGhostOn, on, 4);
    }

    private void fillGlass(ArrayList<UItem> items) {
        items.add(UItem.asCheck(GLASS_LIQUID, getString(R.string.DropModLiquidGlass)).setChecked(DropMod.liquidGlass()));
        items.add(UItem.asShadow(getString(R.string.DropModLiquidGlassInfo)));
        items.add(UItem.asCheck(GLASS_TOGGLE, getString(R.string.DropModGlassToggle)).setChecked(DropMod.glassEnabled()));
        items.add(UItem.asShadow(getString(R.string.DropModGlassInfo)));
        if (!DropMod.glassEnabled()) {
            return;
        }
        items.add(UItem.asHeader(getString(R.string.DropModGlassOpacity)));
        items.add(UItem.asIntSlideView(1, 0, DropMod.glassOpacity(), 100, v -> v + "%", v -> setGlassInt("glass_opacity", v, false)));
        items.add(UItem.asHeader(getString(R.string.DropModBackgroundBlur)));
        items.add(UItem.asIntSlideView(1, 0, DropMod.backgroundBlur(), 100, v -> v + "%", v -> setGlassInt("glass_blur", v, true)));
        items.add(UItem.asHeader(getString(R.string.DropModBackgroundDim)));
        items.add(UItem.asIntSlideView(1, 0, DropMod.backgroundDim(), 100, v -> v + "%", v -> setGlassInt("glass_dim", v, true)));
        if (!DropMod.hasCustomBackground()) {
            items.add(UItem.asCheck(GLASS_ANIMATED, getString(R.string.DropModGlassAnimated)).setChecked(DropMod.prefs().getBoolean("glass_animated", false)));
        }
        items.add(UItem.asShadow(null));
        items.add(UItem.asButton(GLASS_PICK, R.drawable.msg_photos, getString(DropMod.hasCustomBackground() ? R.string.DropModBackgroundChange : R.string.DropModBackgroundPick)).accent());
        if (DropMod.hasCustomBackground()) {
            items.add(UItem.asButton(GLASS_RESET, R.drawable.msg_reset, getString(R.string.DropModBackgroundDefault)));
        }
        items.add(UItem.asShadow(getString(R.string.DropModBackgroundInfo)));
    }

    private void fillLook(ArrayList<UItem> items) {
        items.add(UItem.asHeader(getString(R.string.DropModLookTextSize)));
        items.add(UItem.asIntSlideView(1, 12, org.telegram.messenger.SharedConfig.fontSize, 30, v -> String.valueOf(v), this::setTextSize));
        items.add(UItem.asHeader(getString(R.string.DropModLookBubbles)));
        items.add(UItem.asIntSlideView(1, 0, org.telegram.messenger.SharedConfig.bubbleRadius, 17, v -> String.valueOf(v), this::setBubbleRadius));
        items.add(UItem.asShadow(getString(R.string.DropModLookSizesInfo)));
        items.add(UItem.asHeader(getString(R.string.DropModLookFont)));
        String current = DropMod.fontName();
        for (int i = 0; i < DropMod.FONTS.length; i++) {
            String title = i == 0 ? getString(R.string.DropModLookFontSystem) : DropMod.FONTS[i][1];
            items.add(UItem.asRadio(FONT_BASE + i, title).setChecked(current.equals(DropMod.FONTS[i][0])));
        }
        if (fontChanged) {
            items.add(UItem.asButton(LOOK_RESTART, R.drawable.msg_retry, getString(R.string.DropModLookRestart)).accent());
        }
        items.add(UItem.asShadow(getString(R.string.DropModLookFontInfo)));
        items.add(UItem.asButton(LOOK_ICONS, R.drawable.msg_customize, getString(R.string.DropModLookIcons)));
        items.add(UItem.asShadow(getString(R.string.DropModLookIconsInfo)));
    }

    private void fillOther(ArrayList<UItem> items) {
        items.add(UItem.asHeader(getString(R.string.DropModOtherTitle)));
        items.add(UItem.asCheck(OTHER_KEEPALIVE, getString(R.string.DropModKeepAlive)).setChecked(keepAliveEnabled()));
        items.add(UItem.asCheck(OTHER_CALLS, getString(R.string.DropModConfirmCalls)).setChecked(DropMod.prefs().getBoolean("confirm_calls", true)));
        items.add(UItem.asCheck(OTHER_BADGES, getString(R.string.DropModBadges)).setChecked(DropMod.prefs().getBoolean("show_badges", true)));
        items.add(UItem.asShadow(getString(R.string.DropModOtherInfo)));
        items.add(UItem.asHeader(getString(R.string.DropModBackupHeader)));
        items.add(UItem.asButton(OTHER_EXPORT, R.drawable.msg_download, getString(R.string.DropModBackupExport)));
        items.add(UItem.asButton(OTHER_IMPORT, R.drawable.msg_reset, getString(R.string.DropModBackupImport)));
        items.add(UItem.asShadow(getString(R.string.DropModBackupInfo)));
    }

    private static boolean keepAliveEnabled() {
        android.content.SharedPreferences p = org.telegram.messenger.MessagesController.getGlobalNotificationsSettings();
        return p.getBoolean("pushService", true);
    }

    private void setTextSize(int size) {
        if (size == org.telegram.messenger.SharedConfig.fontSize) {
            return;
        }
        org.telegram.messenger.SharedConfig.fontSize = size;
        org.telegram.messenger.SharedConfig.fontSizeIsDefault = false;
        ApplicationLoader.applicationContext.getSharedPreferences("mainconfig", Activity.MODE_PRIVATE).edit().putInt("fons_size", size).apply();
        Theme.createCommonMessageResources();
    }

    private void setBubbleRadius(int radius) {
        if (radius == org.telegram.messenger.SharedConfig.bubbleRadius) {
            return;
        }
        org.telegram.messenger.SharedConfig.bubbleRadius = radius;
        org.telegram.messenger.MessagesController.getGlobalMainSettings().edit().putInt("bubbleRadius", radius).apply();
    }

    private void fillGhost(ArrayList<UItem> items) {
        items.add(UItem.asHeader(getString(R.string.DropModGhostHeader)));
        items.add(UItem.asCheck(GHOST_ONLINE, getString(R.string.DropModGhostOnline)).setChecked(DropMod.ghostOnline));
        items.add(UItem.asCheck(GHOST_TYPING, getString(R.string.DropModGhostTyping)).setChecked(DropMod.ghostTyping));
        items.add(UItem.asCheck(GHOST_READ, getString(R.string.DropModGhostRead)).setChecked(DropMod.ghostRead));
        items.add(UItem.asCheck(GHOST_STORIES, getString(R.string.DropModGhostStories)).setChecked(DropMod.ghostStories));
        items.add(UItem.asCheck(GHOST_SCHEDULED, getString(R.string.DropModGhostScheduled)).setChecked(DropMod.ghostScheduledSend()));
        items.add(UItem.asShadow(getString(R.string.DropModGhostScheduledInfo)));
    }

    private void fillMessages(ArrayList<UItem> items) {
        items.add(UItem.asHeader(getString(R.string.DropModMessagesHeader)));
        items.add(UItem.asCheck(KEEP_DELETED, getString(R.string.DropModKeepDeleted)).setChecked(DropMod.keepDeleted));
        items.add(UItem.asCheck(KEEP_EDITS, getString(R.string.DropModKeepEdits)).setChecked(DropMod.keepEdits));
        items.add(UItem.asShadow(getString(R.string.DropModMessagesInfo)));
        items.add(UItem.asButton(CLEAR_STORE, R.drawable.msg_delete, getString(R.string.DropModClearStore)).red());
        items.add(UItem.asShadow(null));
    }

    private void fillThemes(ArrayList<UItem> items) {
        items.add(UItem.asHeader(getString(R.string.DropModThemesHeader)));
        for (int i = 0; i < THEMES.length; i++) {
            items.add(UItem.asButton(THEME_BASE + i, R.drawable.msg_theme, THEMES[i][1]));
        }
        items.add(UItem.asShadow(getString(R.string.DropModThemesInfo)));
    }

    private void fillBanner(ArrayList<UItem> items) {
        boolean has = DropModCloud.hasOwnBanner(currentAccount);
        items.add(UItem.asShadow(getString(R.string.DropModBannerInfo)));
        items.add(UItem.asButton(BANNER_PICK, R.drawable.msg_photos, getString(bannerUploading ? R.string.DropModBannerUploading : has ? R.string.DropModBannerChange : R.string.DropModBannerPick)).accent());
        if (has) {
            items.add(UItem.asButton(BANNER_DELETE, R.drawable.msg_delete, getString(R.string.DropModBannerDelete)).red());
        }
        items.add(UItem.asShadow(null));
    }

    private void fillCouple(ArrayList<UItem> items) {
        DropModCloud.Couple couple = DropModCloud.myCouple(currentAccount);
        if (couple != null) {
            items.add(UItem.asHeader(getString(R.string.DropModCoupleHeader)));
            items.add(UItem.asButton(COUPLE_PARTNER, "💞 " + LocaleController.formatString(R.string.DropModCoupleWith, userName(couple.partnerId)),
                DropModCloud.levelEmoji(couple.days()) + " " + LocaleController.formatPluralString("DropModTogetherDays", couple.days())));
            boolean blockedByPartner = couple.hidden && couple.hiddenBy != 0 && couple.hiddenBy != getUserConfig().getClientUserId();
            items.add(UItem.asCheck(COUPLE_VISIBLE, getString(R.string.DropModCoupleVisible)).setChecked(!couple.hidden).setEnabled(!blockedByPartner));
            items.add(UItem.asShadow(getString(blockedByPartner ? R.string.DropModCoupleHiddenByPartner : R.string.DropModCoupleVisibleInfo)));
            items.add(UItem.asButton(COUPLE_BREAK, R.drawable.msg_delete, getString(R.string.DropModCoupleBreak)).red());
            items.add(UItem.asShadow(null));
        } else {
            ArrayList<Long> invites = DropModCloud.invites(currentAccount);
            if (!invites.isEmpty()) {
                items.add(UItem.asHeader(getString(R.string.DropModCoupleInvitesHeader)));
                for (int i = 0; i < invites.size() && i < 50; i++) {
                    items.add(UItem.asButton(INVITE_BASE + i, "💌 " + userName(invites.get(i)), getString(R.string.DropModCoupleInviteShort)));
                }
            }
            items.add(UItem.asShadow(getString(R.string.DropModCoupleNone)));
        }
        ArrayList<Long> ignored = DropModCloud.ignored(currentAccount);
        if (!ignored.isEmpty()) {
            items.add(UItem.asHeader(getString(R.string.DropModCoupleIgnoredHeader)));
            for (int i = 0; i < ignored.size() && i < 50; i++) {
                items.add(UItem.asButton(IGNORED_BASE + i, userName(ignored.get(i))));
            }
            items.add(UItem.asShadow(getString(R.string.DropModCoupleIgnoredInfo)));
        }
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case OPEN_GLASS: presentFragment(new DropModSettingsActivity(PAGE_GLASS)); return;
            case OPEN_GHOST: presentFragment(new DropModSettingsActivity(PAGE_GHOST)); return;
            case OPEN_MESSAGES: presentFragment(new DropModSettingsActivity(PAGE_MESSAGES)); return;
            case OPEN_COUPLE: presentFragment(new DropModSettingsActivity(PAGE_COUPLE)); return;
            case OPEN_THEMES: presentFragment(new DropModSettingsActivity(PAGE_THEMES)); return;
            case OPEN_BANNER: presentFragment(new DropModSettingsActivity(PAGE_BANNER)); return;
            case OPEN_LOOK: presentFragment(new DropModSettingsActivity(PAGE_LOOK)); return;
            case OPEN_OTHER: presentFragment(new DropModSettingsActivity(PAGE_OTHER)); return;
            case OPEN_PLUGINS: presentFragment(new DropPluginsActivity()); return;
            case PLUGIN_INSTALL: pickImageOrFile(); return;
            case GLASS_ANIMATED:
                DropMod.prefs().edit().putBoolean("glass_animated", !DropMod.prefs().getBoolean("glass_animated", false)).apply();
                glassChanged(false);
                return;
            case LOOK_ICONS: presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC)); return;
            case LOOK_RESTART: restartApp(); return;
            case OTHER_KEEPALIVE: {
                boolean enabled = !keepAliveEnabled();
                org.telegram.messenger.MessagesController.getGlobalNotificationsSettings().edit().putBoolean("pushService", enabled).putBoolean("pushConnection", enabled).apply();
                for (int a = 0; a < org.telegram.messenger.UserConfig.MAX_ACCOUNT_COUNT; a++) {
                    if (org.telegram.messenger.UserConfig.getInstance(a).isClientActivated()) {
                        org.telegram.tgnet.ConnectionsManager.getInstance(a).setPushConnectionEnabled(enabled);
                    }
                }
                ApplicationLoader.startPushService();
                refresh();
                return;
            }
            case OTHER_CALLS: DropMod.prefs().edit().putBoolean("confirm_calls", !DropMod.prefs().getBoolean("confirm_calls", true)).apply(); refresh(); return;
            case OTHER_BADGES:
                DropMod.prefs().edit().putBoolean("show_badges", !DropMod.prefs().getBoolean("show_badges", true)).apply();
                getNotificationCenter().postNotificationName(org.telegram.messenger.NotificationCenter.updateInterfaces, org.telegram.messenger.MessagesController.UPDATE_MASK_NAME);
                refresh();
                return;
            case OTHER_EXPORT:
                try {
                    Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("application/json");
                    intent.putExtra(Intent.EXTRA_TITLE, "DropGram-backup.json");
                    startActivityForResult(intent, REQUEST_EXPORT);
                } catch (Exception e) {
                    FileLog.e(e);
                }
                return;
            case OTHER_IMPORT:
                try {
                    Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("*/*");
                    startActivityForResult(intent, REQUEST_IMPORT);
                } catch (Exception e) {
                    FileLog.e(e);
                }
                return;
            case CHECK_UPDATE: DropModUpdater.check(getParentActivity(), true); return;
            case GLASS_TOGGLE:
                DropMod.prefs().edit().putBoolean("app_bg_glass", !DropMod.glassEnabled()).apply();
                glassChanged(false);
                return;
            case GLASS_LIQUID:
                DropMod.prefs().edit().putBoolean("liquid_glass", !DropMod.liquidGlass()).apply();
                confirm(getString(R.string.DropModLiquidGlass), getString(R.string.DropModRestartApply), getString(R.string.DropModRestartButton), this::restartApp);
                refresh();
                return;
            case GLASS_PICK: pickImage(REQUEST_BACKGROUND); return;
            case GLASS_RESET:
                Utilities.globalQueue.postRunnable(() -> {
                    DropMod.resetBackground();
                    AndroidUtilities.runOnUIThread(() -> glassChanged(false));
                });
                return;
            case GHOST_ONLINE: toggle("ghost_online", !DropMod.ghostOnline); return;
            case GHOST_TYPING: toggle("ghost_typing", !DropMod.ghostTyping); return;
            case GHOST_READ: toggle("ghost_read", !DropMod.ghostRead); return;
            case GHOST_STORIES: toggle("ghost_stories", !DropMod.ghostStories); return;
            case GHOST_SCHEDULED: toggle("ghost_scheduled", !DropMod.ghostScheduledSend()); return;
            case KEEP_DELETED: toggle("keep_deleted", !DropMod.keepDeleted); return;
            case KEEP_EDITS: toggle("keep_edits", !DropMod.keepEdits); return;
            case CLEAR_STORE:
                confirm(getString(R.string.DropModClearStore), getString(R.string.DropModClearStoreConfirm), getString(R.string.Delete), () -> {
                    DropMod.clearStore();
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.done, getString(R.string.DropModCleared)).show();
                });
                return;
            case BANNER_PICK:
                if (!bannerUploading) {
                    pickImage(REQUEST_BANNER);
                }
                return;
            case BANNER_DELETE: DropModCloud.deleteBanner(currentAccount, this::refresh); return;
            case COUPLE_PARTNER: {
                DropModCloud.Couple c = DropModCloud.myCouple(currentAccount);
                if (c != null) {
                    Bundle args = new Bundle();
                    args.putLong("user_id", c.partnerId);
                    presentFragment(new ProfileActivity(args));
                }
                return;
            }
            case COUPLE_VISIBLE: {
                DropModCloud.Couple c = DropModCloud.myCouple(currentAccount);
                if (c == null) {
                    return;
                }
                if (!c.hidden) {
                    confirm(getString(R.string.DropModCoupleVisible), getString(R.string.DropModCoupleHideConfirm), getString(R.string.DropModCoupleHide),
                        () -> DropModCloud.setVisible(currentAccount, false, this::refreshCouple));
                } else {
                    DropModCloud.setVisible(currentAccount, true, this::refreshCouple);
                }
                return;
            }
            case COUPLE_BREAK:
                confirm(getString(R.string.DropModCoupleBreak), getString(R.string.DropModCoupleBreakConfirm), getString(R.string.DropModCoupleBreak),
                    () -> DropModCloud.breakUp(currentAccount, this::refreshCouple));
                return;
        }
        if (item.id >= FONT_BASE && item.id < FONT_BASE + DropMod.FONTS.length) {
            String name = DropMod.FONTS[item.id - FONT_BASE][0];
            if (!name.equals(DropMod.fontName())) {
                DropMod.prefs().edit().putString("font", name).apply();
                fontChanged = true;
                refresh();
            }
            return;
        }
        if (item.id >= INVITE_BASE && item.id < INVITE_BASE + 50) {
            ArrayList<Long> invites = DropModCloud.invites(currentAccount);
            int index = item.id - INVITE_BASE;
            if (index < invites.size()) {
                DropModCloud.showInvite(getParentActivity(), currentAccount, invites.get(index));
            }
        } else if (item.id >= IGNORED_BASE && item.id < IGNORED_BASE + 50) {
            ArrayList<Long> ignored = DropModCloud.ignored(currentAccount);
            int index = item.id - IGNORED_BASE;
            if (index < ignored.size()) {
                long id = ignored.get(index);
                confirm(userName(id), getString(R.string.DropModCoupleUnignoreConfirm), getString(R.string.DropModCoupleUnignore),
                    () -> DropModCloud.unignore(currentAccount, id, this::refreshCouple));
            }
        } else if (item.id >= THEME_BASE && item.id < THEME_BASE + THEMES.length) {
            applyTheme(THEMES[item.id - THEME_BASE]);
        }
    }

    private void confirm(CharSequence title, CharSequence text, CharSequence button, Runnable action) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(title);
        builder.setMessage(text);
        builder.setPositiveButton(button, (d, w) -> action.run());
        builder.setNegativeButton(getString(R.string.Cancel), null);
        showDialog(builder.create());
    }

    private void pickImageOrFile() {
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            startActivityForResult(intent, REQUEST_PLUGIN);
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    private void installPluginFromUri(Uri uri) {
        Utilities.globalQueue.postRunnable(() -> {
            String result = null;
            try {
                File dir = new File(ApplicationLoader.getFilesDirFixed(), "plugins");
                dir.mkdirs();
                String name = "plugin_" + System.currentTimeMillis() + ".plugin";
                try (InputStream in = ApplicationLoader.applicationContext.getContentResolver().openInputStream(uri)) {
                    java.io.ByteArrayOutputStream buf = new java.io.ByteArrayOutputStream();
                    byte[] chunk = new byte[16384];
                    int n;
                    while ((n = in.read(chunk)) > 0) buf.write(chunk, 0, n);
                    String head = new String(buf.toByteArray(), 0, Math.min(buf.size(), 4000), "UTF-8");
                    java.util.regex.Matcher m = java.util.regex.Pattern.compile("__id__\\s*=\\s*[\"']([A-Za-z0-9_]+)").matcher(head);
                    if (m.find()) name = m.group(1) + ".plugin";
                    File out = new File(dir, name);
                    try (java.io.FileOutputStream fo = new java.io.FileOutputStream(out)) {
                        fo.write(buf.toByteArray());
                    }
                    result = org.telegram.messenger.plugins.PluginHost.install(out.getAbsolutePath(), true);
                }
            } catch (Exception e) {
                FileLog.e(e);
                result = "error: " + e;
            }
            final boolean ok = result != null && !result.startsWith("error");
            AndroidUtilities.runOnUIThread(() -> {
                BulletinFactory.of(this).createSimpleBulletin(ok ? R.raw.done : R.raw.error,
                        getString(ok ? R.string.DropModPluginInstalled : R.string.DropModPluginInstallError)).show();
            });
        });
    }

    private void pickImage(int requestCode) {
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            startActivityForResult(intent, requestCode);
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        Uri uri = data.getData();
        if (requestCode == REQUEST_PLUGIN) {
            installPluginFromUri(uri);
            return;
        }
        if (requestCode == REQUEST_EXPORT || requestCode == REQUEST_IMPORT) {
            Utilities.globalQueue.postRunnable(() -> {
                boolean ok;
                try {
                    if (requestCode == REQUEST_EXPORT) {
                        try (java.io.OutputStream out = ApplicationLoader.applicationContext.getContentResolver().openOutputStream(uri)) {
                            out.write(DropMod.exportBackup().getBytes("UTF-8"));
                        }
                        ok = true;
                    } else {
                        java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
                        try (InputStream in = ApplicationLoader.applicationContext.getContentResolver().openInputStream(uri)) {
                            byte[] chunk = new byte[16384];
                            int n;
                            while ((n = in.read(chunk)) > 0) {
                                buffer.write(chunk, 0, n);
                            }
                        }
                        ok = DropMod.importBackup(buffer.toString("UTF-8"));
                    }
                } catch (Exception e) {
                    FileLog.e(e);
                    ok = false;
                }
                final boolean result = ok;
                AndroidUtilities.runOnUIThread(() -> {
                    BulletinFactory.of(this).createSimpleBulletin(result ? R.raw.done : R.raw.error, getString(result ? (requestCode == REQUEST_EXPORT ? R.string.DropModBackupSaved : R.string.DropModBackupRestored) : R.string.DropModBackupFailed)).show();
                    if (result && requestCode == REQUEST_IMPORT) {
                        glassChanged(false);
                    }
                });
            });
            return;
        }
        if (requestCode == REQUEST_BACKGROUND) {
            Utilities.globalQueue.postRunnable(() -> {
                boolean ok = DropMod.setBackground(uri);
                AndroidUtilities.runOnUIThread(() -> {
                    if (ok) {
                        glassChanged(false);
                    }
                });
            });
        } else if (requestCode == REQUEST_BANNER) {
            bannerUploading = true;
            refresh();
            DropModCloud.uploadBanner(currentAccount, uri, ok -> {
                bannerUploading = false;
                refresh();
                BulletinFactory.of(this).createSimpleBulletin(ok ? R.raw.done : R.raw.error, getString(ok ? R.string.DropModBannerDone : R.string.DropModUpdateError)).show();
            });
        }
    }

    // Slider changes: opacity applies instantly, blur and dim re-render the
    // background image; both wait for a short pause in the slider movement.
    private Runnable pendingGlass;

    private void setGlassInt(String key, int value, boolean rerender) {
        DropMod.prefs().edit().putInt(key, value).apply();
        if (pendingGlass != null) {
            AndroidUtilities.cancelRunOnUIThread(pendingGlass);
        }
        pendingGlass = () -> {
            pendingGlass = null;
            if (rerender) {
                Utilities.globalQueue.postRunnable(() -> {
                    DropMod.renderBackground();
                    AndroidUtilities.runOnUIThread(() -> glassChanged(true));
                });
            } else {
                glassChanged(true);
            }
        };
        AndroidUtilities.runOnUIThread(pendingGlass, 250);
    }

    // Recolors every open screen so the new glass settings show everywhere.
    private void glassChanged(boolean keepList) {
        DropMod.updateGlassState();
        Theme.reloadAllResources(getParentActivity());
        if (getParentActivity() != null) {
            getParentActivity().getWindow().getDecorView().invalidate();
        }
        if (parentLayout != null) {
            parentLayout.rebuildFragments(INavigationLayout.REBUILD_FLAG_REBUILD_LAST);
        }
        if (!keepList) {
            refresh();
        }
    }

    private void restartApp() {
        Activity activity = getParentActivity();
        if (activity == null) {
            return;
        }
        Intent intent = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);
        }
        android.os.Process.killProcess(android.os.Process.myPid());
    }

    private void toggle(String key, boolean value) {
        DropMod.set(key, value);
        refresh();
    }

    private void refresh() {
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }

    private void refreshCouple() {
        DropModCloud.checkMe(getParentActivity(), currentAccount, true);
        AndroidUtilities.runOnUIThread(this::refresh, 1500);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (page == PAGE_HUB || page == PAGE_COUPLE || page == PAGE_BANNER) {
            DropModCloud.checkMe(getParentActivity(), currentAccount, true);
            DropModCloud.coupleFor(currentAccount, getUserConfig().getClientUserId());
            AndroidUtilities.runOnUIThread(this::refresh, 1500);
        } else {
            refresh();
        }
    }

    private String userName(long id) {
        TLRPC.User user = getMessagesController().getUser(id);
        return user != null ? UserObject.getUserName(user) : String.valueOf(id);
    }

    private void applyTheme(String[] theme) {
        try {
            File file = new File(ApplicationLoader.applicationContext.getCacheDir(), theme[0]);
            try (InputStream in = ApplicationLoader.applicationContext.getAssets().open(theme[0]); FileOutputStream out = new FileOutputStream(file)) {
                byte[] buffer = new byte[8192];
                int n;
                while ((n = in.read(buffer)) > 0) {
                    out.write(buffer, 0, n);
                }
            }
            Theme.ThemeInfo info = Theme.applyThemeFile(file, theme[1], null, false);
            if (info != null && parentLayout != null) {
                AndroidUtilities.runOnUIThread(() -> parentLayout.rebuildAllFragmentViews(true, true), 50);
            }
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
