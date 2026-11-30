package com.enliple.mobmixersdk.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;

import com.enliple.mobmixersdk.utils.ServerMode;
import com.enliple.mobmixersdk.utils.UnitIdHistory;
import com.enliple.mobmixersdk.utils.UnitIdPicker;
import com.enliple.mobmixersdk.utils.Utils;
import com.mobwith.MobwithSDK;
import com.mobwith.sdk.BuildConfig;
import com.mobwith.sdk.R;
import com.mobwith.sdk.databinding.ActivityMainBinding;

import java.util.ArrayList;
import java.util.List;

/**
 * MobwithSDK 의 모든 기능을 한 곳에서 띄워 볼 수 있는 테스트 허브 화면.
 *
 * <ul>
 *     <li>공통 Unit ID 입력 — 최근 5개 기록, 입력창을 누르면 목록에서 바로 선택</li>
 *     <li>SDK 전역 설정(로그/전체화면) 토글</li>
 *     <li>기능 검색 + 카테고리별 목록, 선택 시 공통 Unit ID 를 그대로 전달</li>
 *     <li>툴바 롱프레스로 개발(QA) ↔ 상용 서버 전환 (BaseActivity 공통 동작)</li>
 * </ul>
 */
public class MainActivity extends BaseActivity<ActivityMainBinding> {

    private final List<TestFeature.Section> sections = TestFeature.catalog();
    private final List<FeatureRow> featureRows = new ArrayList<>();

    private UnitIdPicker unitIdPicker;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_main;
    }

    @Override
    protected void initView() {
        setupUnitIdCard();
        setupSdkSwitches();
        setupSearch();
        buildFeatureList("");

        binding.tvSdkVersion.setText("MobWith SDK " + BuildConfig.MOBWITHSDK_VERSION);
        updateServerCard();
    }

    @Override
    protected void initData() {
        /**
         * TODO: SDK 로그 설정
         * 에러 발생 시 로그 추적을 위한 기능
         */
        MobwithSDK.getInstance().setLogPrint(true);
        /**
         * TODO: 서버 설정
         * 마지막으로 선택한 서버(개발/상용)를 그대로 사용한다. 툴바 롱프레스로 전환.
         */
        ServerMode.apply(this);
        /**
         * TODO: 레벨플레이 SDK 설정
         * 전달 받은 LevelPlay Appkey 설정
         */
        MobwithSDK.getInstance().setLevelPlayAppKey(this, "200aec285");
        /**
         * TODO: Unity SDK 설정
         * 전달 받은 UnityGameId 설정
         */
        MobwithSDK.getInstance().setUnityGameId(this, "5737823");
        /**
         * TODO: Pangle SDK 설정
         * 전달 받은 PangleAppKey 설정
         */
//        MobwithSDK.getInstance().setPangleAppKey();
        /**
         * TODO: DT Exchange SDK 설정
         * 전달 받은 DT Exchange AppKey 설정
         */
        MobwithSDK.getInstance().setDTExChangeAppKey("239807");
        /**
         * TODO: INMOBI SDK 설정
         * 전달 받은 DT Exchange AppKey 설정
         */
        MobwithSDK.getInstance().setInMobiAppKey("10000161626");
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 다른 화면에서 Unit ID 를 입력하고 돌아오면 목록에 바로 반영되도록 한다.
        if (unitIdPicker != null) {
            unitIdPicker.refresh();
        }
        updateServerCard();
        updateFeatureUnitIdLabels();
    }

    @Override
    protected void onServerModeChanged(boolean devServer) {
        updateServerCard();
    }

    // ────────────────────────────── 공통 Unit ID ──────────────────────────────

    private void setupUnitIdCard() {
        unitIdPicker = setupUnitIdInput(binding.etUnitId, TestFeature.KEY_COMMON, "");

        binding.etUnitId.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updateFeatureUnitIdLabels();
            }
        });

        binding.btnClearUnitId.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.etUnitId.setText("");
                binding.etUnitId.requestFocus();
            }
        });
    }

    /** 현재 공통 Unit ID (비어 있을 수 있음). */
    private String commonUnitId() {
        return unitIdPicker == null ? "" : unitIdPicker.getValue();
    }

    // ────────────────────────────── SDK 설정 ──────────────────────────────

    private void setupSdkSwitches() {
        SwitchCompat logSwitch = binding.switchLogPrint;
        logSwitch.setChecked(MobwithSDK.getInstance().isShowLog());
        logSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                MobwithSDK.getInstance().setLogPrint(isChecked);
            }
        });

        SwitchCompat fullScreenSwitch = binding.switchFullScreen;
        fullScreenSwitch.setChecked(MobwithSDK.isFullScreenMode);
        fullScreenSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                MobwithSDK.getInstance().setFullScreenMode(isChecked);
            }
        });
    }

    // ────────────────────────────── 서버 환경 카드 ──────────────────────────────

    private void updateServerCard() {
        boolean devServer = ServerMode.isDevServer(this);

        binding.tvServerName.setText(ServerMode.label(devServer));

        TextView chip = binding.tvServerChip;
        chip.setText(devServer ? "QA" : "LIVE");
        chip.setBackgroundResource(devServer ? R.drawable.bg_env_chip_qa : R.drawable.bg_env_chip_live);
        chip.setTextColor(ContextCompat.getColor(this, devServer ? R.color.mw_qa : R.color.mw_live));
    }

    // ────────────────────────────── 기능 목록 ──────────────────────────────

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                buildFeatureList(s == null ? "" : s.toString().trim());
            }
        });
    }

    private void buildFeatureList(String query) {
        LinearLayout container = binding.layoutFeatureContainer;
        container.removeAllViews();
        featureRows.clear();

        LayoutInflater inflater = LayoutInflater.from(this);
        int visibleCount = 0;

        for (TestFeature.Section section : sections) {
            List<TestFeature> features = section.filtered(query);
            if (features.isEmpty()) {
                continue;
            }

            TextView header = (TextView) inflater.inflate(R.layout.item_test_section, container, false);
            header.setText(section.title);
            container.addView(header);

            for (final TestFeature feature : features) {
                View row = inflater.inflate(R.layout.item_test_feature, container, false);
                bindFeatureRow(row, feature);
                container.addView(row);
                visibleCount++;
            }
        }

        binding.tvEmptyResult.setVisibility(visibleCount == 0 ? View.VISIBLE : View.GONE);
    }

    private void bindFeatureRow(View row, final TestFeature feature) {
        ((TextView) row.findViewById(R.id.tvFeatureTitle)).setText(feature.title);
        ((TextView) row.findViewById(R.id.tvFeatureApi)).setText(feature.apiName);
        ((TextView) row.findViewById(R.id.tvFeatureDesc)).setText(feature.description);

        FeatureRow holder = new FeatureRow(feature, (TextView) row.findViewById(R.id.tvFeatureUnitId));
        featureRows.add(holder);
        holder.updateLabel();

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openFeature(feature);
            }
        });

        row.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                return copyDefaultUnitIdToCommon(feature);
            }
        });
    }

    /** 기능 행을 길게 누르면 그 기능의 기본 Unit ID 를 공통 입력창으로 가져온다. */
    private boolean copyDefaultUnitIdToCommon(TestFeature feature) {
        String candidate = resolvedUnitIdFor(feature);
        if (TextUtils.isEmpty(candidate) || !feature.acceptsCommonUnitId) {
            return false;
        }
        binding.etUnitId.setText(candidate);
        Toast.makeText(this, "공통 Unit ID 에 " + candidate + " 을(를) 넣었습니다.", Toast.LENGTH_SHORT).show();
        return true;
    }

    private void openFeature(TestFeature feature) {
        Utils.hideKeyboard(this, getCurrentFocus());

        Intent intent = new Intent(this, feature.target);

        String unitId = commonUnitId();
        if (feature.acceptsCommonUnitId && !TextUtils.isEmpty(unitId)) {
            intent.putExtra(EXTRA_UNIT_ID, unitId);
            // 실제로 사용한 값만 공통 기록에 남긴다.
            UnitIdHistory.save(this, TestFeature.KEY_COMMON, unitId);
            if (unitIdPicker != null) {
                unitIdPicker.refresh();
            }
        }

        startActivity(intent);
    }

    private void updateFeatureUnitIdLabels() {
        for (FeatureRow row : featureRows) {
            row.updateLabel();
        }
    }

    /** 지금 이 기능을 열면 실제로 쓰일 Unit ID. */
    private String resolvedUnitIdFor(TestFeature feature) {
        if (feature.acceptsCommonUnitId) {
            String common = commonUnitId();
            if (!TextUtils.isEmpty(common)) {
                return common;
            }
        }
        return UnitIdHistory.latest(this, feature.key, feature.defaultUnitId);
    }

    private final class FeatureRow {

        private final TestFeature feature;
        private final TextView unitIdLabel;

        FeatureRow(TestFeature feature, TextView unitIdLabel) {
            this.feature = feature;
            this.unitIdLabel = unitIdLabel;
        }

        void updateLabel() {
            String unitId = resolvedUnitIdFor(feature);

            if (!feature.acceptsCommonUnitId) {
                unitIdLabel.setText(TextUtils.isEmpty(unitId)
                        ? "화면에서 Unit ID 직접 설정"
                        : "고정 Unit ID " + shorten(unitId));
                return;
            }

            if (TextUtils.isEmpty(unitId)) {
                unitIdLabel.setText("Unit ID 미지정 · 화면에서 입력");
            } else {
                unitIdLabel.setText("Unit ID " + unitId);
            }
        }

        private String shorten(String value) {
            String[] parts = value.split(",");
            return parts.length <= 1 ? value : parts[0] + " 외 " + (parts.length - 1) + "개";
        }
    }
}
