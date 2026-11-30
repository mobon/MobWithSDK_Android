package com.enliple.mobmixersdk.utils;

import android.content.Context;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.widget.ListPopupWindow;
import androidx.core.content.ContextCompat;

import com.mobwith.sdk.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Unit ID 입력창에 "최근 사용한 값" 목록을 붙여 주는 헬퍼.
 *
 * <p>입력창을 누르면 최근 값 목록(최대 {@link UnitIdHistory#MAX_SIZE} 개)이 열리고,
 * 항목을 누르면 그 값이 바로 입력창에 채워진다. 각 항목의 X 버튼으로 기록을 지울 수 있다.
 *
 * <pre>
 * UnitIdPicker picker = UnitIdPicker.attach(editText, "banner").prefill(lastUsed, DEFAULT_ID);
 * // 광고를 요청하는 시점에
 * String unitId = picker.commit();   // 값 확정 + 기록 저장
 * </pre>
 */
public final class UnitIdPicker {

    private final EditText editText;
    private final String historyKey;
    private final ListPopupWindow popupWindow;
    private final HistoryAdapter adapter;

    private String fallbackValue = "";
    private boolean suppressDismiss;

    public static UnitIdPicker attach(EditText editText, String historyKey) {
        return new UnitIdPicker(editText, historyKey);
    }

    private UnitIdPicker(EditText editText, String historyKey) {
        this.editText = editText;
        this.historyKey = historyKey;

        Context context = editText.getContext();
        adapter = new HistoryAdapter(context);

        popupWindow = new ListPopupWindow(context);
        popupWindow.setAnchorView(editText);
        // modal 로 두면 바깥을 눌렀을 때 터치가 소비되어 다시 입력창을 눌러야 하므로 non-modal 로 띄운다.
        popupWindow.setModal(false);
        popupWindow.setInputMethodMode(ListPopupWindow.INPUT_METHOD_NEEDED);
        popupWindow.setBackgroundDrawable(ContextCompat.getDrawable(context, R.drawable.bg_unit_id_popup));
        popupWindow.setAdapter(adapter);
        popupWindow.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                select(adapter.getItem(position));
            }
        });

        editText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                show();
            }
        });
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                // 직접 타이핑을 시작하면 목록이 가리지 않도록 닫는다.
                if (!suppressDismiss) {
                    dismiss();
                }
            }
        });

        refresh();
    }

    /**
     * 입력창 초기값을 채운다.
     *
     * @param preferred    우선 사용할 값(예: 메인 화면에서 넘겨받은 Unit ID). 비어 있으면 무시된다.
     * @param defaultValue 우선값도 기록도 없을 때 사용할 기본 Unit ID.
     */
    public UnitIdPicker prefill(String preferred, String defaultValue) {
        fallbackValue = defaultValue == null ? "" : defaultValue.trim();

        String value = TextUtils.isEmpty(preferred) ? fallbackValue : preferred.trim();
        if (!TextUtils.isEmpty(value)) {
            setTextQuietly(value);
        }
        refresh();
        return this;
    }

    /** 현재 입력창의 값(앞뒤 공백 제거). */
    public String getValue() {
        CharSequence text = editText.getText();
        return text == null ? "" : text.toString().trim();
    }

    /**
     * 현재 값을 확정하고 기록에 저장한다. 입력창이 비어 있으면 기본값으로 되돌린다.
     *
     * @return 실제로 사용할 Unit ID.
     */
    public String commit() {
        String value = getValue();
        if (TextUtils.isEmpty(value) && !TextUtils.isEmpty(fallbackValue)) {
            value = fallbackValue;
            setTextQuietly(value);
        }
        if (!TextUtils.isEmpty(value)) {
            UnitIdHistory.save(editText.getContext(), historyKey, value);
            refresh();
        }
        dismiss();
        return value;
    }

    /** 최근 사용 목록을 연다. 기록이 없으면 아무 일도 하지 않는다. */
    public void show() {
        if (adapter.isEmpty() || popupWindow.isShowing()) {
            return;
        }
        int width = editText.getWidth();
        if (width <= 0) {
            width = ListPopupWindow.WRAP_CONTENT;
        }
        popupWindow.setWidth(width);
        popupWindow.show();
    }

    public void dismiss() {
        if (popupWindow.isShowing()) {
            popupWindow.dismiss();
        }
    }

    /** 저장된 기록을 다시 읽어 목록과 드롭다운 아이콘 상태를 갱신한다. */
    public void refresh() {
        adapter.setItems(UnitIdHistory.get(editText.getContext(), historyKey));
        editText.setCompoundDrawablesRelativeWithIntrinsicBounds(
                0, 0, adapter.isEmpty() ? 0 : R.drawable.ic_arrow_drop_down, 0);
        if (adapter.isEmpty()) {
            dismiss();
        }
    }

    private void select(String value) {
        setTextQuietly(value);
        dismiss();
    }

    private void setTextQuietly(String value) {
        suppressDismiss = true;
        editText.setText(value);
        editText.setSelection(editText.getText() == null ? 0 : editText.getText().length());
        suppressDismiss = false;
    }

    private void removeFromHistory(String value) {
        UnitIdHistory.remove(editText.getContext(), historyKey, value);
        refresh();
        if (!adapter.isEmpty() && popupWindow.isShowing()) {
            popupWindow.show(); // 남은 항목 수에 맞게 높이를 다시 잡는다.
        }
    }

    private final class HistoryAdapter extends BaseAdapter {

        private final LayoutInflater inflater;
        private final List<String> items = new ArrayList<>();

        HistoryAdapter(Context context) {
            inflater = LayoutInflater.from(context);
        }

        void setItems(List<String> values) {
            items.clear();
            items.addAll(values);
            notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return items.size();
        }

        @Override
        public String getItem(int position) {
            return items.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = convertView;
            if (view == null) {
                view = inflater.inflate(R.layout.item_unit_id_history, parent, false);
            }

            final String value = getItem(position);
            ((TextView) view.findViewById(R.id.tvHistoryUnitId)).setText(value);
            ((TextView) view.findViewById(R.id.tvHistoryOrder)).setText(
                    position == 0 ? "최근" : String.valueOf(position + 1));

            ImageButton remove = view.findViewById(R.id.btnHistoryRemove);
            remove.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    removeFromHistory(value);
                }
            });
            return view;
        }
    }
}
