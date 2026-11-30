package com.enliple.mobmixersdk.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;

import com.enliple.mobmixersdk.utils.ServerMode;
import com.enliple.mobmixersdk.utils.UnitIdHistory;
import com.enliple.mobmixersdk.utils.UnitIdPicker;
import com.mobwith.sdk.R;


/**
 * BaseActivity with DataBinding support.
 *
 * <p>모든 테스트 화면이 공통으로 갖는 동작을 여기서 처리한다.
 * <ul>
 *     <li>상단 툴바 롱프레스 → 개발(QA) ↔ 상용 서버 전환</li>
 *     <li>개발 서버를 보고 있을 때 툴바에 QA 배지 표시</li>
 *     <li>메인 화면에서 넘겨받은 Unit ID 와 기능별 최근 입력값 연결</li>
 * </ul>
 *
 * @param <T> your specific generated binding class, e.g., ActivityMainBinding
 */
public abstract class BaseActivity<T extends ViewDataBinding> extends AppCompatActivity {

    /** 메인 화면에서 넘겨주는 Unit ID 인텐트 키. */
    public static final String EXTRA_UNIT_ID = "unitId";

    protected T binding;

    private TextView qaBadgeView;

    @LayoutRes
    protected abstract int getLayoutResId(); // layout 리소스 ID 제공

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, getLayoutResId());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), new OnApplyWindowInsetsListener() {
            @Override
            public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
                Insets systemInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(
                        systemInsets.left,
                        systemInsets.top,
                        systemInsets.right,
                        systemInsets.bottom
                );
                return insets;
            }
        });
        binding.setLifecycleOwner(this); // LiveData 자동 반응을 위한 설정

        // 저장된 서버 설정을 SDK 에 먼저 반영한 뒤 화면을 구성한다.
        ServerMode.apply(this);

        initData();
        initView();

        setupServerModeToggle();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 다른 화면에서 서버를 바꾸고 돌아왔을 수 있으므로 배지를 다시 맞춘다.
        updateQaBadge();
    }

    protected abstract void initView();

    protected abstract void initData();

    /**
     * 서버 환경이 바뀌었을 때 호출된다. 화면에 환경 표시가 있다면 여기서 갱신한다.
     *
     * @param devServer 전환 후 개발(QA) 서버이면 true.
     */
    protected void onServerModeChanged(boolean devServer) {
        // 기본 동작 없음
    }

    /** 레이아웃에 툴바가 있으면 돌려준다. (스플래시처럼 툴바가 없는 화면은 null) */
    @Nullable
    protected Toolbar getToolbarView() {
        View view = findViewById(R.id.toolbar);
        return (view instanceof Toolbar) ? (Toolbar) view : null;
    }

    /**
     * 이 화면에서 사용할 Unit ID 를 고른다.
     * 메인에서 넘겨준 값 → 이 기능의 최근 입력값 → 기본값 순으로 우선한다.
     */
    protected String resolveUnitId(String historyKey, String defaultValue) {
        String fromIntent = getIntent() == null ? null : getIntent().getStringExtra(EXTRA_UNIT_ID);
        if (!TextUtils.isEmpty(fromIntent)) {
            return fromIntent.trim();
        }
        return UnitIdHistory.latest(this, historyKey, defaultValue);
    }

    /**
     * Unit ID 입력창에 최근 사용 목록(최대 5개)을 붙이고 초기값을 채운다.
     *
     * @return 광고 요청 시점에 {@link UnitIdPicker#commit()} 으로 값을 확정할 picker.
     */
    protected UnitIdPicker setupUnitIdInput(EditText editText, String historyKey, String defaultValue) {
        return UnitIdPicker.attach(editText, historyKey)
                .prefill(resolveUnitId(historyKey, defaultValue), defaultValue);
    }

    private void setupServerModeToggle() {
        Toolbar toolbar = getToolbarView();
        if (toolbar == null) {
            return;
        }

        toolbar.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                boolean devServer = ServerMode.toggle(BaseActivity.this);
                updateQaBadge();
                onServerModeChanged(devServer);
                Toast.makeText(BaseActivity.this, ServerMode.toastMessage(devServer), Toast.LENGTH_SHORT).show();
                return true;
            }
        });

        updateQaBadge();
    }

    /** 개발 서버일 때만 툴바 오른쪽에 QA 배지를 보여 준다. */
    private void updateQaBadge() {
        Toolbar toolbar = getToolbarView();
        if (toolbar == null) {
            return;
        }

        if (qaBadgeView == null) {
            qaBadgeView = (TextView) LayoutInflater.from(this)
                    .inflate(R.layout.view_qa_badge, toolbar, false);
            toolbar.addView(qaBadgeView);
        }
        qaBadgeView.setVisibility(ServerMode.isDevServer(this) ? View.VISIBLE : View.GONE);
    }
}
