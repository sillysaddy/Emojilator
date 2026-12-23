package com.example.simplecalc;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class MainActivity extends Activity {

    private TextView display;
    private double firstNum = 0;
    private String operator = "";
    private boolean startNew = true;
    private final DecimalFormat df =
            new DecimalFormat("0.##########", new DecimalFormatSymbols(Locale.US));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#121212"));
        root.setPadding(24, 48, 24, 24);

        // Display
        display = new TextView(this);
        display.setText("0");
        display.setTextSize(48);
        display.setTextColor(Color.WHITE);
        display.setGravity(Gravity.END | Gravity.BOTTOM);
        display.setPadding(16, 16, 16, 32);
        display.setMaxLines(1);
        root.addView(display, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 2f));

        // Button rows
        String[][] rows = {
                {"C", "√", "%", "/"},
                {"7", "8", "9", "*"},
                {"4", "5", "6", "-"},
                {"1", "2", "3", "+"},
                {"0", ".", "="}
        };

        for (String[] row : rows) {
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);

            for (String label : row) {
                Button btn = new Button(this);
                btn.setText(label);
                btn.setTextSize(26);
                btn.setTextColor(Color.WHITE);
                btn.setAllCaps(false);

                if ("/*-+=".contains(label)) {
                    btn.setBackgroundColor(Color.parseColor("#FF9500"));
                } else if ("C√%".contains(label)) {
                    btn.setBackgroundColor(Color.parseColor("#505050"));
                } else {
                    btn.setBackgroundColor(Color.parseColor("#2A2A2A"));
                }

                btn.setOnClickListener(v -> onButtonPress(label));

                float weight = label.equals("0") ? 2f : 1f;
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.MATCH_PARENT, weight);
                params.setMargins(8, 8, 8, 8);
                rowLayout.addView(btn, params);
            }

            root.addView(rowLayout, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        }

        setContentView(root);
    }

    private void onButtonPress(String label) {
        String current = display.getText().toString();

        if (label.equals("C")) {
            display.setText("0");
            firstNum = 0;
            operator = "";
            startNew = true;
            return;
        }

        if (label.matches("[0-9]")) {
            if (startNew || current.equals("0") || current.equals("Error")) {
                display.setText(label);
                startNew = false;
            } else {
                display.setText(current + label);
            }
            return;
        }

        if (label.equals(".")) {
            if (startNew || current.equals("Error")) {
                display.setText("0.");
                startNew = false;
            } else if (!current.contains(".")) {
                display.setText(current + ".");
            }
            return;
        }

        if (current.equals("Error")) return;
        double value = Double.parseDouble(current);

        if (label.equals("√")) {
            if (value < 0) {
                showError();
            } else {
                display.setText(format(Math.sqrt(value)));
                startNew = true;
            }
            return;
        }

        if (label.equals("%")) {
            display.setText(format(value / 100.0));
            startNew = true;
            return;
        }

        if ("+-*/".contains(label)) {
            if (!operator.isEmpty() && !startNew) {
                Double result = calculate(firstNum, value, operator);
                if (result == null) {
                    showError();
                    return;
                }
                value = result;
                display.setText(format(value));
            }
            firstNum = value;
            operator = label;
            startNew = true;
            return;
        }

        if (label.equals("=")) {
            if (operator.isEmpty()) return;
            Double result = calculate(firstNum, value, operator);
            if (result == null) {
                showError();
                return;
            }
            display.setText(format(result));
            operator = "";
            startNew = true;
        }
    }

    private Double calculate(double a, double b, String op) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/": return b == 0 ? null : a / b;
            default: return b;
        }
    }

    private String format(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) return "Error";
        if (value == 0) return "0";
        return df.format(value);
    }

    private void showError() {
        display.setText("Error");
        operator = "";
        startNew = true;
    }
}
