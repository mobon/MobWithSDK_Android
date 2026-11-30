package com.enliple.mobmixersdk.ui;

import android.text.TextUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * 메인 화면에 나열되는 "테스트 가능한 SDK 기능" 한 건.
 *
 * <p>Unit ID 기록 키({@link #key})는 각 테스트 화면에서도 그대로 사용하므로,
 * 메인에서 고른 값과 개별 화면의 최근 입력값이 같은 공간에 쌓인다.
 */
public final class TestFeature {

    public static final String KEY_COMMON = "common";
    public static final String KEY_BANNER = "banner";
    public static final String KEY_ARTICLE_BANNER = "article_banner";
    public static final String KEY_INTERSTITIAL = "interstitial";
    public static final String KEY_ENDING = "ending";
    public static final String KEY_ENDING_BANNER = "ending_banner";
    public static final String KEY_NATIVE = "native";
    public static final String KEY_NATIVE_LOADER = "native_loader";
    public static final String KEY_SMART_FRAME = "smart_frame";
    public static final String KEY_FREE_PASS = "free_pass";
    public static final String KEY_REWARD = "reward";
    public static final String KEY_POINT_BANNER = "point_banner";
    public static final String KEY_SPLASH = "splash";
    public static final String KEY_HYBRID = "hybrid";

    public final String key;
    public final String title;
    public final String apiName;
    public final String description;
    public final String defaultUnitId;
    public final Class<?> target;
    /** 메인 화면의 공통 Unit ID 를 그대로 넘겨도 되는 기능인지. */
    public final boolean acceptsCommonUnitId;

    private TestFeature(String key, String title, String apiName, String description,
                        String defaultUnitId, Class<?> target, boolean acceptsCommonUnitId) {
        this.key = key;
        this.title = title;
        this.apiName = apiName;
        this.description = description;
        this.defaultUnitId = defaultUnitId;
        this.target = target;
        this.acceptsCommonUnitId = acceptsCommonUnitId;
    }

    public boolean matches(String query) {
        if (TextUtils.isEmpty(query)) {
            return true;
        }
        String needle = query.toLowerCase(Locale.getDefault());
        return title.toLowerCase(Locale.getDefault()).contains(needle)
                || apiName.toLowerCase(Locale.getDefault()).contains(needle)
                || description.toLowerCase(Locale.getDefault()).contains(needle)
                || defaultUnitId.contains(needle);
    }

    /** 화면에 묶어서 보여 줄 기능 그룹. */
    public static final class Section {
        public final String title;
        public final List<TestFeature> features;

        Section(String title, TestFeature... features) {
            this.title = title;
            this.features = Arrays.asList(features);
        }

        /** 검색어에 걸리는 기능만 추린 목록. */
        public List<TestFeature> filtered(String query) {
            List<TestFeature> result = new ArrayList<>();
            for (TestFeature feature : features) {
                if (feature.matches(query)) {
                    result.add(feature);
                }
            }
            return result;
        }
    }

    public static List<Section> catalog() {
        List<Section> sections = new ArrayList<>();

        sections.add(new Section("배너",
                new TestFeature(KEY_BANNER, "배너 광고", "MobwithBannerView",
                        "320x50 · 320x100 · 300x250 / 하우스배너 · 전체화면 모드",
                        "10884457", BannerViewActivity.class, true),
                new TestFeature(KEY_ARTICLE_BANNER, "아티클 배너", "MobwithBannerWithArticleView",
                        "배너와 콘텐츠(아티클)를 함께 노출",
                        "", BannerArticleViewActivity.class, true),
                new TestFeature(KEY_SMART_FRAME, "스마트 프레임", "MobwithFrameBannerView",
                        "프레임 레이아웃에 맞춰 그려지는 네이티브형 배너",
                        "10892178", SmartFrameAdActivity.class, true)));

        sections.add(new Section("전면 / 엔딩",
                new TestFeature(KEY_INTERSTITIAL, "전면 광고", "InterstitialDialog",
                        "로드 후 show() 로 노출하는 전면 팝업",
                        "", InterstitialAdActivity.class, true),
                new TestFeature(KEY_ENDING, "엔딩 광고", "EndingDialog",
                        "앱 종료 시점에 띄우는 엔딩 팝업",
                        "", EndingAdActivity.class, true),
                new TestFeature(KEY_ENDING_BANNER, "엔딩 배너 뷰", "EndingBannerView",
                        "직접 만든 종료 다이얼로그 안에 배너만 끼워 넣는 형태",
                        "10891162", EndingBannerViewTestActivity.class, true),
                new TestFeature(KEY_SPLASH, "스플래시 광고", "MobwithSplashBannerView",
                        "앱 시작 화면 광고 / 전체화면 · 모달 선택",
                        "10891162", SplashAdTestActivity.class, true)));

        sections.add(new Section("네이티브",
                new TestFeature(KEY_NATIVE, "네이티브 광고", "MobwithNativeAdView",
                        "커스텀 레이아웃 2종(서브 레이아웃)으로 렌더링",
                        "", NativeAdActivity.class, true),
                new TestFeature(KEY_NATIVE_LOADER, "네이티브 로더", "MobwithNativeAdLoader",
                        "리스트(RecyclerView) 중간 삽입형 · 고정 Unit ID 4종 사용",
                        "", NativeAdLoaderActivity.class, false)));

        sections.add(new Section("리워드 / 포인트",
                new TestFeature(KEY_REWARD, "리워드 영상", "MobwithRewardVideoDialog",
                        "영상 시청 완료 시 리워드 콜백",
                        "", RewardAdActivity.class, true),
                new TestFeature(KEY_FREE_PASS, "프리패스 광고", "MobwithFreePassAdView",
                        "프레임 선택 · 재노출 간격(분) 테스트",
                        "", FreePassAdActivity.class, true),
                new TestFeature(KEY_POINT_BANNER, "포인트 배너", "MobwithMultiPointBannerView",
                        "여러 Unit ID 를 묶어 돌리는 멀티 포인트 배너",
                        "10887119,10887120,10887121,10887122,10887123",
                        PointBannerActivity.class, false)));

        sections.add(new Section("연동 / 기타",
                new TestFeature(KEY_HYBRID, "하이브리드 브릿지", "HybridBannerBridge",
                        "WebView 에 붙여 쓰는 하이브리드 배너 연동",
                        "", HybridBannerBridgeTestActivity.class, false)));

        return sections;
    }
}
