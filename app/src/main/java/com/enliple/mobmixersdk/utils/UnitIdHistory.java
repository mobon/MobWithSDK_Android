package com.enliple.mobmixersdk.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 테스트 화면에서 입력한 Unit ID 를 기능별로 최대 {@link #MAX_SIZE} 개까지 기억해 두는 저장소.
 *
 * <p>가장 최근에 사용한 값이 항상 목록의 첫 번째가 되고, 같은 값을 다시 입력하면
 * 중복으로 쌓이지 않고 맨 앞으로 끌어올려진다.
 */
public final class UnitIdHistory {

    /** 기능 하나당 보관하는 최대 개수. */
    public static final int MAX_SIZE = 5;

    private static final String PREF_NAME = "mobwith_unit_id_history";
    private static final String DELIMITER = "\u001F";

    private UnitIdHistory() {
    }

    /** 최근 사용 순으로 정렬된 Unit ID 목록. */
    public static List<String> get(Context context, String key) {
        List<String> result = new ArrayList<>();
        String raw = preferences(context).getString(key, "");
        if (TextUtils.isEmpty(raw)) {
            return result;
        }

        for (String item : raw.split(DELIMITER)) {
            String value = item.trim();
            if (TextUtils.isEmpty(value) || result.contains(value)) {
                continue;
            }
            result.add(value);
            if (result.size() >= MAX_SIZE) {
                break;
            }
        }
        return result;
    }

    /** 가장 최근에 사용한 값. 기록이 없으면 {@code defaultValue}. */
    public static String latest(Context context, String key, String defaultValue) {
        List<String> history = get(context, key);
        return history.isEmpty() ? defaultValue : history.get(0);
    }

    /** 값을 목록 맨 앞에 저장한다. 빈 값은 무시하고, {@link #MAX_SIZE} 를 넘으면 오래된 값부터 버린다. */
    public static void save(Context context, String key, String value) {
        if (value == null) {
            return;
        }
        String trimmed = value.trim();
        if (TextUtils.isEmpty(trimmed)) {
            return;
        }

        List<String> history = get(context, key);
        history.remove(trimmed);
        history.add(0, trimmed);
        while (history.size() > MAX_SIZE) {
            history.remove(history.size() - 1);
        }
        write(context, key, history);
    }

    /** 목록에서 특정 값을 지운다. */
    public static void remove(Context context, String key, String value) {
        if (TextUtils.isEmpty(value)) {
            return;
        }
        List<String> history = get(context, key);
        if (history.remove(value.trim())) {
            write(context, key, history);
        }
    }

    /** 해당 기능의 기록을 모두 지운다. */
    public static void clear(Context context, String key) {
        preferences(context).edit().remove(key).apply();
    }

    private static void write(Context context, String key, List<String> history) {
        preferences(context).edit()
                .putString(key, TextUtils.join(DELIMITER, history))
                .apply();
    }

    private static SharedPreferences preferences(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
}
