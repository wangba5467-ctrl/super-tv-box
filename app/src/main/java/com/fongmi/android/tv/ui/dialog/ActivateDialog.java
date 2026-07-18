package com.fongmi.android.tv.ui.dialog;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.fongmi.android.tv.App;
import com.fongmi.android.tv.api.TvBoxAuth;

public class ActivateDialog {
    public interface Callback { void onActivated(); }

    public static void show(Context context, Callback callback) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 32, 48, 32);
        TextView info = new TextView(context);
        String p = TvBoxAuth.get().getProvince(), i = TvBoxAuth.get().getISP();
        info.setText((p+i).trim().isEmpty() ? "请输入兑换码" : p + " " + i);
        info.setTextSize(16); info.setTextColor(0xFFCCCCCC);
        layout.addView(info);
        final EditText input = new EditText(context);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        input.setHint("8位兑换码"); input.setTextColor(0xFFFFFFFF);
        input.setHintTextColor(0xFF666666); input.setSingleLine(true);
        input.setLetterSpacing(0.3f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 20, 0, 10); input.setLayoutParams(lp);
        layout.addView(input);
        new AlertDialog.Builder(context).setTitle("\ud83d\udce6 兑换码激活").setView(layout)
            .setPositiveButton("激活", (d, w) -> {
                String code = input.getText().toString().trim().toUpperCase();
                if (code.length() != 8) { Toast.makeText(context, "请输入8位兑换码", Toast.LENGTH_SHORT).show(); return; }
                new Thread(() -> { String msg = TvBoxAuth.get().activate(code);
                    App.post(() -> { Toast.makeText(context, msg, Toast.LENGTH_LONG).show();
                        if (TvBoxAuth.get().hasAccess() && callback != null) callback.onActivated(); });
                }).start();
            }).setNegativeButton("取消", null).show();
        input.requestFocus();
    }
}
