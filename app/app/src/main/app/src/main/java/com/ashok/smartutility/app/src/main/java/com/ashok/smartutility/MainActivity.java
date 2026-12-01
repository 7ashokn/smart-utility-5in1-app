package com.ashok.smartutility;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {

    private LinearLayout root;
    private int glasses = 0;
    private double totalExp = 0.0;
    private final ArrayList<String> items = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            ScrollView sv = new ScrollView(this);
            sv.setFillViewport(true);

            root = new LinearLayout(this);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setPadding(32, 32, 32, 32);

            sv.addView(root);
            setContentView(sv);
            showHome();
        } catch (Throwable t) {
            TextView err = new TextView(this);
            err.setText("Error: " + t.getMessage());
            err.setPadding(32, 32, 32, 32);
            setContentView(err);
        }
    }

    private Bitmap createAppIconBitmap() {
        int size = 192;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);

        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setColor(Color.parseColor("#1565C0"));
        canvas.drawRoundRect(new RectF(8, 8, size - 8, size - 8), 36, 36, bgPaint);

        Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        ringPaint.setColor(Color.WHITE);
        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeWidth(8f);
        canvas.drawCircle(size / 2f, size / 2f - 10f, 44f, ringPaint);

        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(42f);
        textPaint.setFakeBoldText(true);
        textPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("5", size / 2f, size / 2f + 4f, textPaint);

        Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        subPaint.setColor(Color.parseColor("#BBDEFB"));
        subPaint.setTextSize(24f);
        subPaint.setFakeBoldText(true);
        subPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("UTIL", size / 2f, size - 24f, subPaint);

        return bmp;
    }

    private void showHome() {
        root.removeAllViews();

        ImageView iconView = new ImageView(this);
        iconView.setImageBitmap(createAppIconBitmap());
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(160, 160);
        iconLp.gravity = Gravity.CENTER_HORIZONTAL;
        iconLp.setMargins(0, 8, 0, 12);
        iconView.setLayoutParams(iconLp);
        root.addView(iconView);

        TextView title = new TextView(this);
        title.setText("Smart Utility 5-in-1 App");
        title.setTextSize(22);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 4, 0, 16);
        root.addView(title);

        addButton("1. వడ్డీ & EMI కాలిక్యులేటర్", this::showInterest);
        addButton("2. డైలీ ఖర్చులు & కిరాణా లిస్ట్", this::showExpenses);
        addButton("3. డైలీ వాటర్ ట్రాకర్", this::showWater);
        addButton("4. ఫోటో నుండి PDF మేకర్ (Part 2)", () ->
                Toast.makeText(this, "Part 2 లో వస్తుంది", Toast.LENGTH_SHORT).show());
        addButton("5. డైలీ తెలుగు కోట్స్ మేకర్ (Part 2)", () ->
                Toast.makeText(this, "Part 2 లో వస్తుంది", Toast.LENGTH_SHORT).show());
    }

    private void showInterest() {
        root.removeAllViews();
        addButton("← వెనక్కి", this::showHome);

        EditText etP = numBox("అసలు మొత్తం (₹) ఉదా: 50000");
        EditText etR = numBox("నెలవారీ వడ్డీ రూపాయల్లో ఉదా: 2");
        EditText etM = numBox("నెలల సంఖ్య ఉదా: 12");

        TextView tvOut = new TextView(this);
        tvOut.setTextSize(16);
        tvOut.setPadding(0, 16, 0, 16);

        root.addView(etP);
        root.addView(etR);
        root.addView(etM);

        addButton("లెక్కించండి", () -> {
            String sP = etP.getText().toString().trim();
            String sR = etR.getText().toString().trim();
            String sM = etM.getText().toString().trim();
            if (sP.isEmpty() || sR.isEmpty() || sM.isEmpty()) {
                Toast.makeText(this, "అన్ని వివరాలు రాయండి", Toast.LENGTH_SHORT).show();
                return;
            }
            double p = Double.parseDouble(sP);
            double r = Double.parseDouble(sR);
            int m = Integer.parseInt(sM);
            if (p <= 0 || m <= 0) {
                Toast.makeText(this, "0 కంటే ఎక్కువ సంఖ్యలు రాయండి", Toast.LENGTH_SHORT).show();
                return;
            }
            double mInt = (p / 100.0) * r;
            double tInt = mInt * m;
            double tPay = p + tInt;
            double rate = r / 100.0;
            double emi = (rate == 0) ? (p / m) : (p * rate * Math.pow(1 + rate, m)) / (Math.pow(1 + rate, m) - 1);

            tvOut.setText(String.format(Locale.getDefault(),
                    "నెలవారీ వడ్డీ: ₹ %.2f\nమొత్తం వడ్డీ (%d నెలలకు): ₹ %.2f\nమొత్తం చెల్లించాల్సింది: ₹ %.2f\nనెలవారీ EMI: ₹ %.2f",
                    mInt, m, tInt, tPay, emi));
        });

        root.addView(tvOut);
    }

    private void showExpenses() {
        root.removeAllViews();
        addButton("← వెనక్కి", this::showHome);

        TextView tvSum = new TextView(this);
        tvSum.setTextSize(18);
        tvSum.setPadding(0, 8, 0, 12);

        EditText etName = new EditText(this);
        etName.setHint("వస్తువు పేరు (ఉదా: పాలు)");

        EditText etPrice = numBox("ధర (₹) ఉదా: 60");

        LinearLayout listView = new LinearLayout(this);
        listView.setOrientation(LinearLayout.VERTICAL);

        final Runnable[] refreshFn = new Runnable[1];
        refreshFn[0] = () -> {
            listView.removeAllViews();
            for (String s : items) {
                TextView row = new TextView(this);
                row.setText("• " + s);
                row.setTextSize(16);
                row.setPadding(0, 6, 0, 6);
                listView.addView(row);
            }
            tvSum.setText(String.format(Locale.getDefault(), "మొత్తం ఖర్చు: ₹ %.2f", totalExp));
        };

        root.addView(tvSum);
        root.addView(etName);
        root.addView(etPrice);

        addButton("+ జత చేయండి", () -> {
            String n = etName.getText().toString().trim();
            String pr = etPrice.getText().toString().trim();
            if (n.isEmpty() || pr.isEmpty()) {
                Toast.makeText(this, "పేరు మరియు ధర రాయండి", Toast.LENGTH_SHORT).show();
                return;
            }
            double val = Double.parseDouble(pr);
            totalExp += val;
            items.add(n + " — ₹" + String.format(Locale.getDefault(), "%.2f", val));
            etName.setText("");
            etPrice.setText("");
            refreshFn[0].run();
        });

        addButton("లిస్ట్ క్లియర్ చేయండి", () -> {
            items.clear();
            totalExp = 0.0;
            refreshFn[0].run();
        });

        root.addView(listView);
        refreshFn[0].run();
    }

    private void showWater() {
        root.removeAllViews();
        addButton("← వెనక్కి", this::showHome);

        TextView tvW = new TextView(this);
        tvW.setTextSize(20);
        tvW.setGravity(Gravity.CENTER);
        tvW.setPadding(0, 24, 0, 24);

        final Runnable[] updateW = new Runnable[1];
        updateW[0] = () -> tvW.setText("ఈరోజు తాగిన నీళ్లు:\n" + glasses + " గ్లాసులు (" + (glasses * 250) + " ml)\nలక్ష్యం: 8 గ్లాసులు");

        root.addView(tvW);

        addButton("+ 1 గ్లాసు నీళ్లు (250 ml)", () -> {
            glasses++;
            updateW[0].run();
            if (glasses == 8) {
                Toast.makeText(this, "నీటి లక్ష్యం పూర్తయింది!", Toast.LENGTH_LONG).show();
            }
        });

        addButton("రీసెట్ చేయండి", () -> {
            glasses = 0;
            updateW[0].run();
        });
    }

    private void addButton(String text, Runnable action) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextSize(15);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, 14);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(v -> action.run());
        root.addView(btn);
    }

    private EditText numBox(String hint) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        return et;
    }
}
