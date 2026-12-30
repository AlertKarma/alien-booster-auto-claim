/** Pure decision checks for HyperOS system windows seen on the owned virtual display. */
public final class XiaomiRecoveryTest {
    public static void main(String[] args) {
        check("com.miui.hybrid", ".VendorLauncherActivity$Launcher0", 0, true);
        check("com.miui.hybrid", "com.miui.hybrid.VendorLauncherActivity$Launcher1", 0, true);
        check("com.miui.hybrid", "com.miui.hybrid.VendorLauncherActivity$Launcher10", 0, false);
        check("com.miui.hybrid", "com.miui.hybrid.VendorDispatcherActivity", 0, false);
        check("com.miui.securitycenter", "com.miui.wakepath.ui.ConfirmStartActivity", 0, true);
        check("com.miui.securitycenter", "com.miui.appmanager.ApplicationsDetailsActivity", 0, false);
        check("com.miui.systemAdSolution", "com.miui.app.deeplink.DeepLinkActivity", 0, true);
        check("com.android.browser", "com.android.browser.MiBrowserDispatcherActivity", 0, true);
        check("com.android.browser", ".BrowserActivity", 0, true);
        check("com.android.browser", "com.android.browser.SettingsActivity", 0, false);
        check("com.xiaomi.market", "com.xiaomi.market.ui.detail.AppDetailMiniCardActivity", 0, true);
        check("com.xiaomi.market", ".ui.ThirdPartAppDetailActivity", 0, true);
        check("com.miui.hybrid", ".VendorLauncherActivity$Launcher0", 128, false);
        check("com.xiaomi.market", "com.xiaomi.market.ui.detail.AppDetailMiniCardActivity", 128, false);
        check("com.android.settings", "com.android.settings.Settings", 0, false);
        System.out.println("15 xiaomi window decisions passed");
    }

    private static void check(String pkg, String activity, int user, boolean expected) {
        boolean result = DualDaemon.isXiaomiSystemWindow(new PhoneBatch.Outside(pkg, activity, user));
        if (result != expected) throw new AssertionError(pkg + "/" + activity + " u" + user);
    }
}