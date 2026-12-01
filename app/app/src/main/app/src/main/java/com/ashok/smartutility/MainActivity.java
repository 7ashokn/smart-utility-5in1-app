package com.ashok.smartutility;

import android.app.Activity;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {

    private LinearLayout rootContainer;
    private int waterGlasses = 0;
    private double totalExpense = 0.0;
    private final ArrayList<String> expenseItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);

        rootContainer = new LinearLayout(this);
        rootContainer.setOrientation(LinearLayout.VERTICAL);
        rootContainer.setPadding(32, 32, 32, 32);

        scrollView.addView(rootContainer);
        setContentView(scrollView);

        showHomeScreen();
    }

    private void showHomeScreen() {
        rootContainer.removeAllViews();

        TextView header = new TextView(this);
        header.setText("Smart Utility 5-in-1 App");
        header.setTextSize(22);
        header.setGravity(Gravity.CENTER);
        header.setPadding(0, 12, 0, 12);
        rootContainer.addView(header);

        TextView sub = new TextView(this);
        sub.setText("రోజువారీ అవసరాల కోసం ఆల్-ఇన్-వన్ టూల్స్");
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 0, 0, 24);
        rootContainer.addView(sub);

        addBtn("1. వడ్డీ & EMI కాలిక్యులేటర్", () -> showInterestCalculator());
        addBtn("2. డైలీ ఖర్చులు & కిరాణా లిస్ట్", () -> showExpenseTracker());
        addBtn("3. డైలీ వాటర్ ట్రాకర్", () -> showWaterTracker());
        addBtn("4. ఫోటో నుండి PDF మేకర్ (Part 2)", () ->
                Toast.makeText(this, "Part 2 లో వస్తుంది", Toast.LENGTH_SHORT).show());
        addBtn("5. డైలీ తెలుగు కోట్స్ మేకర్ (Part 2)", () ->
                Toast.makeText(this, "Part 2 లో వస్తుంది", Toast.LENGTH_SHORT).show());
    }

    private void showInterestCalculator() {
        rootContainer.removeAllViews();
        addBtn("← వెనక్కి (Home)", this::showHomeScreen);

        EditText etAmount = createNumInput("అసలు మొత్తం (₹) ఉదా: 50000");
        EditText etRate = createNumInput("నెలవారీ వడ్డీ రూపాయల్లో ఉదా: 2");
        EditText etMonths = createNumInput("నెలల సంఖ్య ఉదా: 12");

        TextView tvResult = new TextView(this);
        tvResult.setTextSize(16);
        tvResult.setPadding(0, 16, 0, 16);

        rootContainer.addView(etAmount);
        rootContainer.addView(etRate);
        rootContainer.addView(etMonths);

        addBtn("లెక్కించండి (Calculate)", () -> {
            String s1 = etAmount.getText().toString().trim();
            String s2 = etRate.getText().toString().trim();
            String s3 = etMonths.getText().toString().trim();
            if (s1.isEmpty() || s2.isEmpty() || s3.isEmpty()) {
                Toast.makeText(this, "అన్ని వివరాలు రాయండి", Toast.LENGTH_SHORT).show();
                return;
            }
            double p = Double.parseDouble(s1);
            double r = Double.parseDouble(s2);
            int m = Integer.parseInt(s3);
            if (p <= 0 || m <= 0) {
                Toast.makeText(this, "0 కంటే ఎక్కువ సంఖ్యలు రాయండి", Toast.LENGTH_SHORT).show();
                return;
            }
            double monthlyInt = (p / 100.0) * r;
            double totalInt = monthlyInt * m;
            double totalAmt = p + totalInt;
            double rateDec = r / 100.0;
            double emi = (rateDec == 0) ? (p / m) : (p * rateDec * Math.pow(1 + rateDec, m)) / (Math.pow(1 + rateDec, m) - 1);

            tvResult.setText(String.format(Locale.getDefault(),
                    "నెలవారీ వడ్డీ: ₹ %.2f\nమొత్తం వడ్డీ (%d నెలలకు): ₹ %.2f\nమొత్తం చెల్లించాల్సింది: ₹ %.2f\nనెలవారీ EMI: ₹ %.2f",
                    monthlyInt, m, totalInt, totalAmt, emi));
        });

        rootContainer.addView(tvResult);
    }

    private void showExpenseTracker() {
        rootContainer.removeAllViews();
        addBtn("← వెనక్కి (Home)", this::showHomeScreen);

        TextView tvTotal = new TextView(this);
        tvTotal.setTextSize(18);
        tvTotal.setPadding(0, 10, 0, 14);

        EditText etItem = new EditText(this);
        etItem.setHint("వస్తువు పేరు (ఉదా: పాలు)");

        EditText etCost = createNumInput("ధర (₹) ఉదా: 60");

        LinearLayout listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);

        final Runnable[] refresh = new Runnable[1];
        refresh[0] = () -> {
            listBox.removeAllViews();
            for (String item : expenseItems) {
                TextView row = new TextView(this);
                row.setText("• " + item);
                row.setTextSize(16);
                row.setPadding(0, 8, 0, 8);
                listBox.addView(row);
            }
            tvTotal.setText(String.format(Locale.getDefault(), "మొత్తం ఖర్చు: ₹ %.2f", totalExpense));
        };

        rootContainer.addView(tvTotal);
        rootContainer.addView(etItem);
        rootContainer.addView(etCost);

        addBtn("+ జత చేయండి (Add)", () -> {
            String name = etItem.getText().toString().trim();
            String priceStr = etCost.getText().toString().trim();
            if (name.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(this, "పేరు మరియు ధర రాయండి", Toast.LENGTH_SHORT).show();
                return;
            }
            double price = Double.parseDouble(priceStr);
            totalExpense += price;
            expenseItems.add(name + " — ₹" + String.format(Locale.getDefault(), "%.2f", price));
            etItem.setText("");
            etCost.setText("");
            refresh[0].run();
        });

        addBtn("లిస్ట్ క్లియర్ చేయండి", () -> {
            expenseItems.clear();
            totalExpense = 0.0;
            refresh[0].run();
        });

        rootContainer.addView(listBox);
        refresh[0].run();
    }

    private void showWaterTracker() {
        rootContainer.removeAllViews();
        addBtn("← వెనక్కి (Home)", this::showHomeScreen);

        TextView tvWater = new TextView(this);
        tvWater.setTextSize(20);
        tvWater.setGravity(Gravity.CENTER);
        tvWater.setPadding(0, 30, 0, 30);

        final Runnable[] updateWater = new Runnable[1];
        updateWater[0] = () -> tvWater.setText("ఈరోజు తాగిన నీళ్లు:\n" + waterGlasses + " గ్లాసులు (" + (waterGlasses * 250) + " ml)\nలక్ష్యం: 8 గ్లాసులు");

        rootContainer.addView(tvWater);

        addBtn("+ 1 గ్లాసు నీళ్లు (250 ml)", () -> {
            waterGlasses++;
            updateWater[0].run();
            if (waterGlasses == 8) {
                Toast.makeText(this, "నీటి లక్ష్యం పూర్తయింది!", Toast.LENGTH_LONG).show();
            }
        });

        addBtn("రీసెట్ చేయండి", () -> {
            waterGlasses = 0;
            updateWater[0].run();
        });
    }

    private void addBtn(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(15);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, 16);
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> action.run());
        rootContainer.addView(b);
    }

    private EditText createNumInput(String hint) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        return et;
    }
}
