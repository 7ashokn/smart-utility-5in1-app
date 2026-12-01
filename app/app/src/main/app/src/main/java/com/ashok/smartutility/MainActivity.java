package com.ashok.smartutility;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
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

        try {
            ScrollView scrollView = new ScrollView(this);
            scrollView.setBackgroundColor(Color.parseColor("#F4F6F9"));

            rootContainer = new LinearLayout(this);
            rootContainer.setOrientation(LinearLayout.VERTICAL);
            rootContainer.setPadding(36, 36, 36, 36);

            scrollView.addView(rootContainer);
            setContentView(scrollView);

            showHomeScreen();
        } catch (Exception e) {
            TextView errView = new TextView(this);
            errView.setText("Error: " + e.getMessage());
            errView.setPadding(32, 32, 32, 32);
            setContentView(errView);
        }
    }

    private void showHomeScreen() {
        rootContainer.removeAllViews();

        TextView header = createTitle("Smart Utility 5-in-1 App");
        header.setGravity(Gravity.CENTER);
        rootContainer.addView(header);

        TextView sub = new TextView(this);
        sub.setText("రోజువారీ అవసరాల కోసం ఆల్-ఇన్-వన్ టూల్స్");
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 0, 0, 32);
        rootContainer.addView(sub);

        rootContainer.addView(createMenuButton("1. వడ్డీ (Rupee Interest) & EMI కాలిక్యులేటర్", "#1E88E5", v -> showInterestCalculator()));
        rootContainer.addView(createMenuButton("2. డైలీ ఖర్చులు & కిరాణా లిస్ట్", "#43A047", v -> showExpenseTracker()));
        rootContainer.addView(createMenuButton("3. డైలీ వాటర్ ట్రాకర్ (Water Reminder)", "#00ACC1", v -> showWaterTracker()));
        rootContainer.addView(createMenuButton("4. ఫోటో నుండి PDF మేకర్ (Part 2 లో వస్తుంది)", "#757575", v ->
                Toast.makeText(this, "Part 2 లో PDF మేకర్ జత చేద్దాం!", Toast.LENGTH_SHORT).show()));
        rootContainer.addView(createMenuButton("5. డైలీ తెలుగు కోట్స్ మేకర్ (Part 2 లో వస్తుంది)", "#757575", v ->
                Toast.makeText(this, "Part 2 లో కోట్స్ మేకర్ జత చేద్దాం!", Toast.LENGTH_SHORT).show()));
    }

    private void showInterestCalculator() {
        rootContainer.removeAllViews();
        rootContainer.addView(createBackButton());
        rootContainer.addView(createTitle("వడ్డీ & EMI కాలిక్యులేటర్"));

        EditText etAmount = createNumberInput("అసలు మొత్తం (Principal ₹) ఉదా: 50000");
        EditText etRate = createNumberInput("నెలవారీ వడ్డీ రూపాయల్లో (ఉదా: 2 అంటే ₹2 వడ్డీ)");
        EditText etMonths = createNumberInput("నెలల సంఖ్య (Months) ఉదా: 12");

        TextView tvResult = new TextView(this);
        tvResult.setTextSize(17);
        tvResult.setTypeface(null, Typeface.BOLD);
        tvResult.setTextColor(Color.parseColor("#1B5E20"));
        tvResult.setPadding(0, 24, 0, 24);

        Button btnCalc = createMenuButton("లెక్కించండి (Calculate)", "#1E88E5", v -> {
            try {
                String sAmt = etAmount.getText().toString().trim();
                String sRate = etRate.getText().toString().trim();
                String sMon = etMonths.getText().toString().trim();

                if (sAmt.isEmpty() || sRate.isEmpty() || sMon.isEmpty()) {
                    Toast.makeText(this, "దయచేసి అన్ని వివరాలు నమోదు చేయండి", Toast.LENGTH_SHORT).show();
                    return;
                }

                double principal = Double.parseDouble(sAmt);
                double rupeeRate = Double.parseDouble(sRate);
                int months = Integer.parseInt(sMon);

                if (principal <= 0 || months <= 0) {
                    Toast.makeText(this, "అసలు మరియు నెలలు 0 కంటే ఎక్కువ ఉండాలి", Toast.LENGTH_SHORT).show();
                    return;
                }

                double monthlyInterest = (principal / 100.0) * rupeeRate;
                double totalInterest = monthlyInterest * months;
                double totalPayable = principal + totalInterest;

                double r = rupeeRate / 100.0;
                double emi;
                if (r == 0) {
                    emi = principal / months;
                } else {
                    double factor = Math.pow(1 + r, months);
                    emi = (principal * r * factor) / (factor - 1);
                }

                String res = String.format(Locale.getDefault(),
                        "--- గ్రామీణ వడ్డీ వివరాలు ---\n" +
                        "నెలవారీ వడ్డీ: ₹ %.2f\n" +
                        "మొత్తం వడ్డీ (%d నెలలకు): ₹ %.2f\n" +
                        "చెల్లించాల్సిన మొత్తం: ₹ %.2f\n\n" +
                        "--- సమాన నెలవారీ వాయిదా (EMI) ---\n" +
                        "నెలవారీ EMI: ₹ %.2f",
                        monthlyInterest, months, totalInterest, totalPayable, emi);

                tvResult.setText(res);
            } catch (Exception ex) {
                Toast.makeText(this, "సరైన సంఖ్యలు నమోదు చేయండి", Toast.LENGTH_SHORT).show();
            }
        });

        rootContainer.addView(etAmount);
        rootContainer.addView(etRate);
        rootContainer.addView(etMonths);
        rootContainer.addView(btnCalc);
        rootContainer.addView(tvResult);
    }

    private void showExpenseTracker() {
        rootContainer.removeAllViews();
        rootContainer.addView(createBackButton());
        rootContainer.addView(createTitle("డైలీ ఖర్చులు & కిరాణా లిస్ట్"));

        TextView tvTotal = new TextView(this);
        tvTotal.setText(String.format(Locale.getDefault(), "మొత్తం ఖర్చు: ₹ %.2f", totalExpense));
        tvTotal.setTextSize(20);
        tvTotal.setTypeface(null, Typeface.BOLD);
        tvTotal.setTextColor(Color.parseColor("#D32F2F"));
        tvTotal.setPadding(0, 12, 0, 20);

        EditText etItem = new EditText(this);
        etItem.setHint("వస్తువు పేరు (ఉదా: బియ్యం, పాలు)");
        etItem.setPadding(24, 24, 24, 24);
        etItem.setBackgroundColor(Color.WHITE);

        EditText etCost = createNumberInput("ధర (₹) ఉదా: 150");

        LinearLayout listContainer = new LinearLayout(this);
        listContainer.setOrientation(LinearLayout.VERTICAL);

        final Runnable[] refreshHolder = new Runnable[1];
        refreshHolder[0] = () -> {
            listContainer.removeAllViews();
            for (String entry : expenseItems) {
                TextView row = new TextView(this);
                row.setText("• " + entry);
                row.setTextSize(16);
                row.setPadding(16, 14, 16, 14);
                row.setBackgroundColor(Color.WHITE);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.setMargins(0, 8, 0, 0);
                row.setLayoutParams(lp);
                listContainer.addView(row);
            }
            tvTotal.setText(String.format(Locale.getDefault(), "మొత్తం ఖర్చు: ₹ %.2f", totalExpense));
        };

        Button btnAdd = createMenuButton("+ లిస్ట్‌కు జత చేయండి (Add)", "#43A047", v -> {
            try {
                String item = etItem.getText().toString().trim();
                String costStr = etCost.getText().toString().trim();
                if (item.isEmpty() || costStr.isEmpty()) {
                    Toast.makeText(this, "వస్తువు పేరు మరియు ధర రాయండి", Toast.LENGTH_SHORT).show();
                    return;
                }
                double cost = Double.parseDouble(costStr);
                totalExpense += cost;
                expenseItems.add(item + " — ₹" + String.format(Locale.getDefault(), "%.2f", cost));
                etItem.setText("");
                etCost.setText("");
                refreshHolder[0].run();
            } catch (Exception ex) {
                Toast.makeText(this, "సరైన ధర నమోదు చేయండి", Toast.LENGTH_SHORT).show();
            }
        });

        Button btnClear = createMenuButton("లిస్ట్ క్లియర్ చేయండి", "#E53935", v -> {
            expenseItems.clear();
            totalExpense = 0.0;
            refreshHolder[0].run();
        });

        rootContainer.addView(tvTotal);
        rootContainer.addView(etItem);
        rootContainer.addView(etCost);
        rootContainer.addView(btnAdd);
        rootContainer.addView(btnClear);
        rootContainer.addView(listContainer);
        refreshHolder[0].run();
    }

    private void showWaterTracker() {
        rootContainer.removeAllViews();
        rootContainer.addView(createBackButton());
        rootContainer.addView(createTitle("డైలీ వాటర్ ట్రాకర్"));

        TextView tvStatus = new TextView(this);
        tvStatus.setTextSize(22);
        tvStatus.setTypeface(null, Typeface.BOLD);
        tvStatus.setGravity(Gravity.CENTER);
        tvStatus.setPadding(0, 40, 0, 40);

        final Runnable[] updateWaterHolder = new Runnable[1];
        updateWaterHolder[0] = () -> {
            int ml = waterGlasses * 250;
            tvStatus.setText("ఈరోజు తాగిన నీళ్లు:\n" + waterGlasses + " గ్లాసులు (" + ml + " ml)\n\nరోజువారీ లక్ష్యం: 8 గ్లాసులు (2000 ml)");
        };
        updateWaterHolder[0].run();

        Button btnDrink = createMenuButton("+ 1 గ్లాసు నీళ్లు తాగాను (250 ml)", "#00ACC1", v -> {
            waterGlasses++;
            updateWaterHolder[0].run();
            if (waterGlasses == 8) {
                Toast.makeText(this, "అభినందనలు! ఈరోజు నీటి లక్ష్యం పూర్తయింది!", Toast.LENGTH_LONG).show();
            }
        });

        Button btnReset = createMenuButton("రీసెట్ చేయండి (Reset)", "#757575", v -> {
            waterGlasses = 0;
            updateWaterHolder[0].run();
        });

        rootContainer.addView(tvStatus);
        rootContainer.addView(btnDrink);
        rootContainer.addView(btnReset);
    }

    private TextView createTitle(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(22);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setTextColor(Color.parseColor("#212121"));
        tv.setPadding(0, 12, 0, 16);
        return tv;
    }

    private Button createMenuButton(String text, String hexColor, View.OnClickListener listener) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setBackgroundColor(Color.parseColor(hexColor));
        btn.setAllCaps(false);
        btn.setTextSize(16);
        btn.setPadding(24, 28, 24, 28);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 20);
        btn.setLayoutParams(params);
        btn.setOnClickListener(listener);
        return btn;
    }

    private Button createBackButton() {
        return createMenuButton("← వెనక్కి (Home Menu)", "#455A64", v -> showHomeScreen());
    }

    private EditText createNumberInput(String hint) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        et.setPadding(24, 24, 24, 24);
        et.setBackgroundColor(Color.WHITE);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 12, 0, 12);
        et.setLayoutParams(params);
        return et;
    }
}
