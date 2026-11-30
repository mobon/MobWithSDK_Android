package com.enliple.mobmixersdk.ui;

import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;

import com.enliple.mobmixersdk.utils.UnitIdPicker;
import com.enliple.mobmixersdk.utils.Utils;
import com.mobwith.manager.LogPrint;
import com.mobwith.manager.nativeadview.NativeAdViewItemModel;
import com.mobwith.sdk.MobwithNativeAdView;
import com.mobwith.sdk.R;
import com.mobwith.sdk.callback.iBannerCallback;
import com.mobwith.sdk.databinding.ActivityNativeAdBinding;
import com.mobwith.sdk.models.MobwithAdCategoryModel;

public class NativeAdActivity extends BaseActivity<ActivityNativeAdBinding> {

    private MobwithNativeAdView nativeAdView;
    private UnitIdPicker unitIdPicker;

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_native_ad;
    }

    @Override
    protected void initData() {
        //        nativeAdView = new MobwithNativeAdView(this,
//                binding.etUnitId.getText().toString(),
//                binding.bannerContainer,
//                R.layout.example_native_ad_view,
//                R.id.mediaContainerView,
//                R.id.imageViewAD,
//                R.id.imageViewLogo,
//                R.id.textViewTitle,
//                R.id.textViewDesc,
//                R.id.buttonGo,
//                R.id.infoViewLayout,
//                R.id.imageViewInfo
//        );

        //서브 레이아웃 기능
        nativeAdView = new MobwithNativeAdView(this,
                resolveUnitId(TestFeature.KEY_NATIVE, ""),
                binding.bannerContainer,
                new NativeAdViewItemModel(
                        R.layout.custom_native_ad_view,
                        R.id.mediaContainerView,
                        R.id.imageViewAD,
                        R.id.imageViewLogo,
                        R.id.textViewTitle,
                        R.id.textViewDesc,
                        R.id.buttonGo,
                        R.id.infoViewLayout,
                        R.id.imageViewInfo
                ),
                new NativeAdViewItemModel(
                        R.layout.custom_native_ad_view_2,
                        R.id.mediaContainerView,
                        R.id.imageViewAD,
                        R.id.imageViewLogo,
                        R.id.textViewTitle,
                        R.id.textViewDesc,
                        R.id.buttonGo,
                        R.id.infoViewLayout,
                        R.id.imageViewInfo
                )

        );
//                .setUseHouseBanner(true);

    }

    @Override
    protected void initView() {
        unitIdPicker = setupUnitIdInput(binding.etUnitId, TestFeature.KEY_NATIVE, "");

        binding.toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getOnBackPressedDispatcher().onBackPressed();
            }
        });

        binding.btnAction.setEnabled(false);

        binding.btnLoad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Utils.hideKeyboard(NativeAdActivity.this, getCurrentFocus());
                loadAd();
            }
        });

        binding.btnAction.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                nativeAdView.performAdClicked();
            }
        });
    }

    private void loadAd() {
        binding.btnAction.setEnabled(false);

        if (nativeAdView != null){
            nativeAdView.destroy();
        }

        nativeAdView.setMobwithAdCategoryModel(new MobwithAdCategoryModel("", "", "", ""));
        nativeAdView.setAdListener(new iBannerCallback() {
            @Override
            public void onLoadedAdInfo(boolean result, String errorStr) {
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        if (result) {
                            binding.btnAction.setEnabled(true);
                            Toast.makeText(NativeAdActivity.this, "광고 로드 성공", Toast.LENGTH_SHORT).show();
//                            LogPrint.d("nativeAdView.getMediationAdapter(); : " + nativeAdView.getMediationAdapter());
                        } else {
                            Toast.makeText(NativeAdActivity.this, "광고 로드 실패 : " + errorStr, Toast.LENGTH_SHORT).show();
                        }
                    }
                });

            }

            @Override
            public void onAdClicked() {
                LogPrint.d("MobwithNativeAdView - Ad Clicked");
            }
        });

        nativeAdView.setUnitId(unitIdPicker.commit());
//        nativeAdView.setUseHouseBanner(true);
        nativeAdView.loadAd();
    }

}
