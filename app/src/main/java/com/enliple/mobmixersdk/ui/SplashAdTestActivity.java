package com.enliple.mobmixersdk.ui;

import android.content.Intent;
import android.widget.EditText;
import android.widget.RadioButton;

import com.enliple.mobmixersdk.utils.UnitIdPicker;
import com.enliple.mobmixersdk.utils.Utils;
import com.mobwith.sdk.R;

public class SplashAdTestActivity extends BaseActivity {

    private static final String DEFAULT_UNIT_ID = "10891162";   // 10887209, 10886135 10891160 10893004

    private RadioButton fullRadioBtn;
    private EditText editTextAdUnitID;
    private UnitIdPicker unitIdPicker;

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_splash_ad;
    }

    @Override
    protected void initView() {
        fullRadioBtn = findViewById(R.id.radioButtonFull);
        editTextAdUnitID = findViewById(R.id.editTextAdUnitID);

        unitIdPicker = setupUnitIdInput(editTextAdUnitID, TestFeature.KEY_SPLASH, DEFAULT_UNIT_ID);

        if (getToolbarView() != null) {
            getToolbarView().setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        }

        findViewById(R.id.buttonExit).setOnClickListener(v -> {
            finish();
        });

        findViewById(R.id.buttonLoadAD).setOnClickListener(v -> {
            loadAdWith();
        });
    }

    @Override
    protected void initData() {

    }

    private void loadAdWith() {
        Utils.hideKeyboard(this, getCurrentFocus());

        Intent intent = new Intent(this, SplashActivity.class);
        intent.putExtra(EXTRA_UNIT_ID, unitIdPicker.commit());
        intent.putExtra("isFullScreen", fullRadioBtn.isChecked());
        startActivity(intent);
    }
}
