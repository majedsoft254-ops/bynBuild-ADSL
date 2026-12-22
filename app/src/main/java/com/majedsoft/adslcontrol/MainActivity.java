package com.majedsoft.adslcontrol;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.text.InputType;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

public class MainActivity extends Activity {
    int bg = Color.rgb(7,17,31), panel = Color.rgb(13,27,45);
    int cyan = Color.rgb(32,216,245), blue = Color.rgb(40,123,255);
    int white = Color.rgb(234,246,255), muted = Color.rgb(145,169,191);
    boolean arabic = true;
    EditText routerInput;
    Spinner brandSpinner;
    TextView status, title, subtitle, languageButton;
    LinearLayout root, content;
    String[] brands = {"TP-Link","ZTE","Huawei","D-Link","Tenda","Netgear","ASUS","MikroTik","Other"};

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        build();
    }

    GradientDrawable shape(int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius);
        if (stroke != 0) d.setStroke(2, stroke);
        return d;
    }

    TextView text(String value, int size, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(value); v.setTextSize(size); v.setTextColor(color);
        v.setGravity(Gravity.CENTER_VERTICAL);
        if (bold) v.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return v;
    }

    Button button(String label, int color, Runnable action) {
        Button b = new Button(this);
        b.setText(label); b.setTextColor(Color.WHITE);
        b.setAllCaps(false); b.setTextSize(14);
        b.setBackground(shape(color, 24, 0));
        b.setOnClickListener(v -> action.run());
        return b;
    }

    LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    void build() {
        root = vertical(); root.setBackgroundColor(bg);
        setContentView(root);

        LinearLayout top = horizontal();
        top.setPadding(18, 12, 18, 12);
        top.setBackgroundColor(Color.rgb(10,26,44));
        TextView brand = text("◈  MAJED ADSL CONTROL", 18, cyan, true);
        top.addView(brand, new LinearLayout.LayoutParams(0, 54, 1));
        languageButton = text("English", 14, white, true);
        languageButton.setPadding(12, 8, 12, 8);
        languageButton.setBackground(shape(panel, 20, cyan));
        languageButton.setOnClickListener(v -> { arabic = !arabic; build(); });
        top.addView(languageButton);
        root.addView(top);

        ScrollView scroll = new ScrollView(this);
        content = vertical();
        content.setPadding(18, 16, 18, 20);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        title = text(arabic ? "لوحة التحكم الرئيسية" : "NETWORK CONTROL DASHBOARD", 22, white, true);
        title.setGravity(Gravity.CENTER);
        content.addView(title);
        subtitle = text(arabic ? "إدارة اتصالك وإعدادات المودم من مكان واحد" :
                "Manage your router settings from one place", 13, muted, false);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.setMargins(0, 6, 0, 18); content.addView(subtitle, sp);

        LinearLayout connection = vertical();
        connection.setPadding(14, 14, 14, 14);
        connection.setBackground(shape(panel, 20, Color.rgb(28,70,99)));
        content.addView(connection);
        connection.addView(text(arabic ? "اتصال المودم" : "ROUTER CONNECTION", 16, cyan, true));
        connection.addView(text(arabic ? "عنوان لوحة المودم (IP)" : "Router admin address (IP)", 12, muted, false));
        routerInput = new EditText(this);
        routerInput.setSingleLine(true);
        routerInput.setTextColor(white); routerInput.setHintTextColor(muted);
        routerInput.setHint("192.168.1.1");
        routerInput.setText(getGateway());
        routerInput.setInputType(InputType.TYPE_CLASS_TEXT);
        routerInput.setPadding(12, 8, 12, 8);
        routerInput.setBackground(shape(Color.rgb(6,16,29), 12, cyan));
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(-1, 52);
        ip.setMargins(0, 8, 0, 10); connection.addView(routerInput, ip);

        brandSpinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, brands);
        brandSpinner.setAdapter(adapter);
        connection.addView(brandSpinner, new LinearLayout.LayoutParams(-1, 48));

        LinearLayout actions = horizontal();
        Button open = button(arabic ? "فتح لوحة المودم ↗" : "OPEN ROUTER PANEL ↗", blue, this::openRouter);
        Button test = button(arabic ? "اختبار الاتصال" : "TEST", Color.rgb(35,130,100), this::testRouter);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, 50, 1);
        bp.setMargins(0, 10, 5, 0); actions.addView(open, bp);
        LinearLayout.LayoutParams bp2 = new LinearLayout.LayoutParams(0, 50, 1);
        bp2.setMargins(5, 10, 0, 0); actions.addView(test, bp2);
        connection.addView(actions);
        status = text(arabic ? "جاهز — اتصل بشبكة المودم أولاً" : "Ready — connect to your router Wi-Fi first", 12, muted, false);
        status.setPadding(2, 10, 2, 0); connection.addView(status);

        String[][] items = arabic ? new String[][] {
            {"إعدادات Wi-Fi","اسم الشبكة وكلمة المرور والقناة"},
            {"حالة ADSL / DSL","حالة الخط ومعلومات المزامنة"},
            {"الأجهزة المتصلة","عرض الأجهزة من لوحة المودم"},
            {"الأمان والحظر","إعدادات الحماية والتحكم بالوصول"},
            {"إعدادات الشبكة","DHCP وDNS وIP وLAN"},
            {"إعادة تشغيل المودم","إعادة التشغيل من لوحة المودم"}
        } : new String[][] {
            {"Wi-Fi SETTINGS","Network name, password and channel"},
            {"ADSL / DSL STATUS","Line status and synchronization"},
            {"CONNECTED DEVICES","View devices in router admin"},
            {"SECURITY & BLOCKING","Security and access control"},
            {"NETWORK SETTINGS","DHCP, DNS, IP and LAN"},
            {"ROUTER REBOOT","Reboot from router admin panel"}
        };
        int[] accents = {blue, Color.rgb(8,127,154), Color.rgb(91,98,214),
                Color.rgb(154,89,214), Color.rgb(193,123,53), Color.rgb(38,125,98)};
        for (int i=0; i<items.length; i++) {
            final int index = i;
            LinearLayout card = vertical();
            card.setPadding(16, 12, 16, 12);
            card.setBackground(shape(panel, 18, Color.rgb(28,52,78)));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
            cp.setMargins(0, 12, 0, 0); content.addView(card, cp);
            card.addView(text(items[i][0], 16, white, true));
            TextView desc = text(items[i][1], 12, muted, false);
            card.addView(desc);
            Button go = button(arabic ? "فتح القسم" : "OPEN SECTION", accents[i], this::openRouter);
            LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(-1, 46);
            gp.setMargins(0, 8, 0, 0); card.addView(go, gp);
        }

        LinearLayout support = horizontal();
        support.setPadding(12, 8, 12, 8);
        support.setBackgroundColor(Color.rgb(10,26,44));
        TextView supportTitle = text(arabic ? "الدعم الفني | المطور: ماجد برهوت" :
                "SUPPORT | Developer: Majed Barhout", 11, white, true);
        support.addView(supportTitle, new LinearLayout.LayoutParams(0, 48, 1));
        Button wa = button("WhatsApp", Color.rgb(22,139,97), () ->
                launch("https://wa.me/967783857897"));
        support.addView(wa);
        root.addView(support);
        TextView footer = text("© MAJED SOFT  •  MAJED BARHOUT", 10, muted, false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, 8, 0, 8);
        root.addView(footer);
    }

    String getGateway() {
        try {
            WifiManager wm = (WifiManager)getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            int ip = wm.getDhcpInfo().gateway;
            return String.format(java.util.Locale.US, "%d.%d.%d.%d",
                    ip & 255, (ip >> 8) & 255, (ip >> 16) & 255, (ip >> 24) & 255);
        } catch(Exception e) { return "192.168.1.1"; }
    }

    String getUrl() {
        String s = routerInput.getText().toString().trim();
        if (s.isEmpty()) s = "192.168.1.1";
        if (!s.startsWith("http://") && !s.startsWith("https://")) s = "http://" + s;
        return s;
    }

    void openRouter() {
        try { launch(getUrl()); status.setText(arabic ? "تم فتح لوحة المودم في المتصفح" : "Router admin page opened"); }
        catch(Exception e) { status.setText(arabic ? "تعذر فتح الصفحة — تحقق من العنوان" : "Could not open router page"); }
    }

    void testRouter() {
        status.setText(arabic ? "افتح صفحة المودم للتحقق من الاتصال وتسجيل الدخول" :
                "Open the router page to verify connection and sign in");
        openRouter();
    }

    void launch(String url) {
        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startActivity(i);
    }
}
