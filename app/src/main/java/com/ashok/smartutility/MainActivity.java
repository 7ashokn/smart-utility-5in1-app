package com.ashok.smartutility;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TextView tv = new TextView(this);
        tv.setText("Smart Utility 5-in-1 App Working!");
        tv.setTextSize(20);
        tv.setPadding(36, 36, 36, 36);
        setContentView(tv);
    }
}
