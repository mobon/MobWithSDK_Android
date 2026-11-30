package com.enliple.mobmixersdk.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.mobwith.MobwithSDK;

/**
 * SDK 가 바라보는 서버(개발/상용) 설정을 기기에 저장하고 SDK 에 반영한다.
 *
 * <p>{@link MobwithSDK#setTestMode(boolean)} 는 프로세스가 살아 있는 동안만 유지되므로,
 * 앱을 다시 띄워도 QA 가 고른 환경이 그대로 남도록 SharedPreferences 에 함께 기록한다.
 */
public final class ServerMode {

    private static final String PREF_NAME = "mobwith_server_mode";
    private static final String KEY_TEST_MODE = "test_mode";
    private static final boolean DEFAULT_TEST_MODE = true;

    private ServerMode() {
    }

    /** 개발(QA) 서버를 바라보고 있는지 여부. */
    public static boolean isDevServer(Context context) {
        return preferences(context).getBoolean(KEY_TEST_MODE, DEFAULT_TEST_MODE);
    }

    /** 저장된 설정을 SDK 에 반영한다. 화면이 열릴 때마다 호출해도 안전하다. */
    public static void apply(Context context) {
        MobwithSDK.getInstance().setTestMode(isDevServer(context));
    }

    /**
     * 개발 서버 ↔ 상용 서버를 전환한다.
     *
     * @return 전환 후 개발(QA) 서버이면 true.
     */
    public static boolean toggle(Context context) {
        boolean next = !isDevServer(context);
        preferences(context).edit().putBoolean(KEY_TEST_MODE, next).apply();
        MobwithSDK.getInstance().setTestMode(next);
        return next;
    }

    /** 화면에 표시할 서버 이름. */
    public static String label(boolean devServer) {
        return devServer ? "개발 서버 (QA)" : "상용 서버 (LIVE)";
    }

    /** 서버 전환 후 보여 줄 안내 문구. */
    public static String toastMessage(boolean devServer) {
        return devServer ? "개발 서버(QA)로 전환되었습니다." : "상용 서버로 전환되었습니다.";
    }

    private static SharedPreferences preferences(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
}
