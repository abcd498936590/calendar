# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# AGP 9 默认启用 R8 strict full mode（android.r8.strictFullModeForKeepRules=true），
# 下列第三方库自带的 consumer proguard 规则未显式包含 `<init>`，会被 R8 误删构造函数并引发级联裁剪：

# 1. Room 2.6.x（被 WorkManager 传递引入）仅写了 `-keep class * extends androidx.room.RoomDatabase`，
# 缺少 `<init>()` 会导致 WorkDatabase_Impl 无法实例化，R8 进而误删整个 WorkManager 与 Glance 渲染链路。
-keep class * extends androidx.room.RoomDatabase {
    public <init>();
}

# 2. WorkManager 通过反射实例化 ListenableWorker / CoroutineWorker（含 Glance 的 SessionWorker）。
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# 3. Glance ActionCallback（反射调用无参构造）。
-keep public class * extends androidx.glance.appwidget.action.ActionCallback {
    public <init>();
}
