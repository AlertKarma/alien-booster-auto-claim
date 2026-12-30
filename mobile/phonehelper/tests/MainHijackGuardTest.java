/** Pure logic checks for main-display hijack attribution. */
public final class MainHijackGuardTest {
    public static void main(String[] args) {
        checkUserLaunch("com.miui.home", true);
        checkUserLaunch("com.hihonor.android.launcher", true);
        checkUserLaunch("com.android.systemui", true);
        checkUserLaunch("com.alienbooster.claimer", true);
        checkUserLaunch("com.etalien.booster", false);
        checkUserLaunch("com.miui.systemAdSolution", false);
        checkUserLaunch(null, false);

        String dump = "ACTIVITY MANAGER ACTIVITIES\r\n"
            + "Display #128 (activities from top to bottom):\r\n"
            + "  * Task{1 #1 type=standard A=1:com.etalien.booster U=0 visible=true}\r\n"
            + "    * Hist  #0: ActivityRecord{1 u0 com.etalien.booster/.ui.MainActivity t1}\r\n"
            + "      launchedFromUid=2000 launchedFromPackage=com.android.shell userId=0\r\n"
            + "Display #0 (activities from top to bottom):\r\n"
            + "  * Task{2 #2 type=standard A=2:com.baidu.netdisk U=0 visible=true}\r\n"
            + "    * Hist  #0: ActivityRecord{2 u0 com.baidu.netdisk/.ui.WapLauncherActivity t2}\r\n"
            + "      launchedFromUid=10123 launchedFromPackage=com.miui.systemAdSolution launchedFromFeature=null userId=0\r\n"
            + "    * Hist  #1: ActivityRecord{3 u0 com.baidu.netdisk/.ui.Navigate t2}\r\n"
            + "      launchedFromUid=10123 launchedFromPackage=com.baidu.netdisk launchedFromFeature=null userId=0\r\n"
            + "  * Task{3 #3 type=standard A=3:com.alienbooster.claimer U=0 visible=false}\r\n"
            + "    * Hist  #0: ActivityRecord{4 u0 com.alienbooster.claimer/.MainActivity t3}\r\n"
            + "      launchedFromUid=10140 launchedFromPackage=com.miui.home launchedFromFeature=null userId=0\r\n";
        String source = PhoneBatch.launchedFromPackage(dump);
        if (!"com.miui.systemAdSolution".equals(source)) {
            throw new AssertionError("top task source=" + source);
        }

        String userDump = "Display #0 (activities from top to bottom):\n"
            + "  * Task{1 #1 type=standard A=1:com.tencent.mm U=0 visible=true}\n"
            + "    * Hist  #0: ActivityRecord{1 u0 com.tencent.mm/.ui.LauncherUI t1}\n"
            + "      launchedFromUid=10150 launchedFromPackage=com.miui.home launchedFromFeature=null userId=0\n"
            + "  * Task{2 #2 type=standard A=2:com.baidu.netdisk U=0 visible=true}\n"
            + "    * Hist  #0: ActivityRecord{2 u0 com.baidu.netdisk/.ui.WapLauncherActivity t2}\n"
            + "      launchedFromUid=10123 launchedFromPackage=com.miui.systemAdSolution launchedFromFeature=null userId=0\n";
        if (!"com.miui.home".equals(PhoneBatch.launchedFromPackage(userDump))) {
            throw new AssertionError("user task source mismatch");
        }
        if (PhoneBatch.launchedFromPackage("Display #0 (empty)\n") != null
                || PhoneBatch.launchedFromPackage(null) != null) {
            throw new AssertionError("missing source should be unknown");
        }
        System.out.println("10 main hijack decisions passed");
    }

    private static void checkUserLaunch(String source, boolean expected) {
        if (PhoneBatch.isUserLaunch(source) != expected) {
            throw new AssertionError("source=" + source + " expected=" + expected);
        }
    }
}