package com.enyu.autoledger;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class MainActivity extends Activity {
    private TextView statusView;
    private TextView summaryView;
    private TextView listView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DailyReportReceiver.createChannels(this);
        DailyReportScheduler.schedule(this);
        requestPostNotificationPermissionIfNeeded();
        buildUi();
        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(18));
        root.setBackgroundColor(0xFFF6F8F6);

        TextView title = new TextView(this);
        title.setText("自動記帳");
        title.setTextSize(28);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xFF1B5E20);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView hint = new TextView(this);
        hint.setText("開啟通知讀取後，LINE Pay / 銀行 / 付款通知出現時，會自動抓金額並記在手機本機。資料不會上傳。");
        hint.setTextSize(14);
        hint.setTextColor(0xFF455A64);
        hint.setPadding(0, dp(8), 0, dp(10));
        root.addView(hint);

        statusView = new TextView(this);
        statusView.setTextSize(15);
        statusView.setTypeface(Typeface.DEFAULT_BOLD);
        statusView.setPadding(0, 0, 0, dp(8));
        root.addView(statusView);

        Button permissionButton = makeButton("① 開啟通知讀取權限");
        permissionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
            }
        });
        root.addView(permissionButton);

        Button appNotificationButton = makeButton("② 開啟本 App 通知權限");
        appNotificationButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openAppNotificationSettings();
            }
        });
        root.addView(appNotificationButton);

        Button manualButton = makeButton("＋ 手動新增收入 / 支出");
        manualButton.setTextSize(18);
        manualButton.setTypeface(Typeface.DEFAULT_BOLD);
        manualButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showManualAddDialog();
            }
        });
        root.addView(manualButton);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        Button testButton = makeSmallButton("測試新增");
        testButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Transaction t = new Transaction(
                        System.currentTimeMillis(),
                        65,
                        "expense",
                        "測試通知",
                        "LINE Pay 全家",
                        "超商",
                        "測試：LINE Pay付款成功，於全家消費NT$65",
                        "test-" + System.currentTimeMillis()
                );
                TransactionStore.add(MainActivity.this, t);
                Toast.makeText(MainActivity.this, "已新增測試記帳", Toast.LENGTH_SHORT).show();
                refresh();
            }
        });
        row.addView(testButton, new LinearLayout.LayoutParams(0, -2, 1));

        Button refreshButton = makeSmallButton("重新整理");
        refreshButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                refresh();
            }
        });
        row.addView(refreshButton, new LinearLayout.LayoutParams(0, -2, 1));

        Button clearButton = makeSmallButton("清除紀錄");
        clearButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TransactionStore.clear(MainActivity.this);
                Toast.makeText(MainActivity.this, "已清除", Toast.LENGTH_SHORT).show();
                refresh();
            }
        });
        row.addView(clearButton, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(row);

        summaryView = new TextView(this);
        summaryView.setTextSize(17);
        summaryView.setTypeface(Typeface.DEFAULT_BOLD);
        summaryView.setTextColor(0xFF263238);
        summaryView.setPadding(0, dp(16), 0, dp(8));
        root.addView(summaryView);

        ScrollView scroll = new ScrollView(this);
        listView = new TextView(this);
        listView.setTextSize(15);
        listView.setTextColor(0xFF263238);
        listView.setPadding(dp(12), dp(12), dp(12), dp(12));
        listView.setBackgroundColor(0xFFFFFFFF);
        scroll.addView(listView);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(root);
    }

    private void showManualAddDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(8), dp(18), 0);

        TextView typeLabel = new TextView(this);
        typeLabel.setText("類型");
        typeLabel.setTextSize(14);
        typeLabel.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(typeLabel);

        final RadioGroup directionGroup = new RadioGroup(this);
        directionGroup.setOrientation(RadioGroup.HORIZONTAL);
        final RadioButton expenseButton = new RadioButton(this);
        expenseButton.setText("支出");
        expenseButton.setId(1001);
        final RadioButton incomeButton = new RadioButton(this);
        incomeButton.setText("收入");
        incomeButton.setId(1002);
        directionGroup.addView(expenseButton);
        directionGroup.addView(incomeButton);
        directionGroup.check(1001);
        box.addView(directionGroup);

        final EditText amountInput = new EditText(this);
        amountInput.setHint("金額，例如 120");
        amountInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        amountInput.setSingleLine(true);
        box.addView(amountInput, new LinearLayout.LayoutParams(-1, -2));

        final EditText merchantInput = new EditText(this);
        merchantInput.setHint("店家 / 來源，例如 全家、薪水、朋友還錢");
        merchantInput.setSingleLine(true);
        box.addView(merchantInput, new LinearLayout.LayoutParams(-1, -2));

        final EditText categoryInput = new EditText(this);
        categoryInput.setHint("分類，例如 飲食、交通、收入、購物");
        categoryInput.setSingleLine(true);
        box.addView(categoryInput, new LinearLayout.LayoutParams(-1, -2));

        final EditText noteInput = new EditText(this);
        noteInput.setHint("備註，可不填");
        noteInput.setMinLines(2);
        noteInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        box.addView(noteInput, new LinearLayout.LayoutParams(-1, -2));

        new AlertDialog.Builder(this)
                .setTitle("手動新增記帳")
                .setView(box)
                .setNegativeButton("取消", null)
                .setPositiveButton("新增", new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialog, int which) {
                        String amountText = amountInput.getText().toString().trim().replace(",", "");
                        int amount;
                        try {
                            amount = Integer.parseInt(amountText);
                        } catch (Exception e) {
                            Toast.makeText(MainActivity.this, "金額格式不正確", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (amount <= 0) {
                            Toast.makeText(MainActivity.this, "金額要大於 0", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        boolean isIncome = directionGroup.getCheckedRadioButtonId() == 1002;
                        String direction = isIncome ? "income" : "expense";
                        String merchant = merchantInput.getText().toString().trim();
                        String category = categoryInput.getText().toString().trim();
                        String note = noteInput.getText().toString().trim();
                        if (merchant.isEmpty()) merchant = isIncome ? "手動收入" : "手動支出";
                        if (category.isEmpty()) category = isIncome ? "收入" : "未分類";

                        Transaction t = new Transaction(
                                System.currentTimeMillis(),
                                amount,
                                direction,
                                "手動新增",
                                merchant,
                                category,
                                note,
                                "manual-" + System.currentTimeMillis()
                        );
                        TransactionStore.add(MainActivity.this, t);
                        Toast.makeText(MainActivity.this, "已新增" + (isIncome ? "收入" : "支出") + " $" + amount, Toast.LENGTH_SHORT).show();
                        refresh();
                    }
                })
                .show();
    }

    private Button makeButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(16);
        return b;
    }

    private Button makeSmallButton(String text) {
        Button b = makeButton(text);
        b.setTextSize(14);
        return b;
    }

    private void refresh() {
        boolean enabled = isNotificationListenerEnabled();
        statusView.setText(enabled ? "狀態：通知讀取已開啟，可以自動記帳" : "狀態：尚未開啟通知讀取，請先按 ① 開啟");
        statusView.setTextColor(enabled ? 0xFF2E7D32 : 0xFFC62828);

        long todayStart = TransactionStore.startOfDay(0);
        long tomorrowStart = TransactionStore.startOfDay(1);
        long yesterdayStart = TransactionStore.startOfDay(-1);
        int todayExpense = TransactionStore.expenseBetween(this, todayStart, tomorrowStart);
        int todayIncome = TransactionStore.incomeBetween(this, todayStart, tomorrowStart);
        int yesterdayExpense = TransactionStore.expenseBetween(this, yesterdayStart, todayStart);
        int yesterdayIncome = TransactionStore.incomeBetween(this, yesterdayStart, todayStart);
        List<Transaction> all = TransactionStore.getAll(this);

        summaryView.setText(
                "今日支出：$" + todayExpense + "　收入：$" + todayIncome + "\n" +
                        "昨日支出：$" + yesterdayExpense + "　收入：$" + yesterdayIncome + "\n" +
                        "目前共記錄：" + all.size() + " 筆"
        );

        if (all.isEmpty()) {
            listView.setText("還沒有紀錄。\n\n可以先按「測試新增」，或開啟通知讀取後去用 LINE Pay / 銀行付款測試。");
            return;
        }
        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (Transaction t : all) {
            if (count++ >= 80) break;
            String dir = "income".equals(t.direction) ? "收入" : "支出";
            sb.append(TransactionStore.formatTime(t.timeMillis))
                    .append("　")
                    .append(dir)
                    .append(" $")
                    .append(t.amount)
                    .append("\n")
                    .append(t.category)
                    .append("｜")
                    .append(t.merchant)
                    .append("\n來源：")
                    .append(t.source)
                    .append("\n\n");
        }
        listView.setText(sb.toString());
    }

    private boolean isNotificationListenerEnabled() {
        String enabledListeners = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        if (TextUtils.isEmpty(enabledListeners)) return false;
        ComponentName me = new ComponentName(this, FinanceNotificationListener.class);
        return enabledListeners.toLowerCase().contains(me.flattenToString().toLowerCase());
    }

    private void requestPostNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 2001);
        }
    }

    private void openAppNotificationSettings() {
        Intent intent = new Intent();
        if (Build.VERSION.SDK_INT >= 26) {
            intent.setAction(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
            intent.putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
        } else {
            intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.setData(Uri.parse("package:" + getPackageName()));
        }
        startActivity(intent);
    }

    private int dp(int v) {
        return Math.round(getResources().getDisplayMetrics().density * v);
    }
}
