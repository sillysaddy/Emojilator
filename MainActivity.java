package com.example.simplecalc;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends Activity {

    private static final int COLOR_BG = Color.BLACK;
    private static final int COLOR_NUM = Color.parseColor("#333333");
    private static final int COLOR_NUM_RIPPLE = Color.parseColor("#737373");
    private static final int COLOR_UTIL = Color.parseColor("#A5A5A5");
    private static final int COLOR_UTIL_RIPPLE = Color.parseColor("#D9D9D9");
    private static final int COLOR_OP = Color.parseColor("#FF9F0A");
    private static final int COLOR_OP_RIPPLE = Color.parseColor("#FBC78D");
    private static final int COLOR_OP_ACTIVE = Color.WHITE;
    private static final int COLOR_OP_ACTIVE_RIPPLE = Color.parseColor("#D9D9D9");
    private static final int COLOR_HISTORY = Color.parseColor("#8E8E93");

    private static final String EMOJI_PLUS = "\uD83C\uDDF5\uD83C\uDDF8"; // 🇵🇸
    private static final String EMOJI_MINUS = "\uD83C\uDF49";             // 🍉
    private static final String EMOJI_MUL = "\uD83E\uDD6D";               // 🥭
    private static final String EMOJI_DIV = "\uD83C\uDDE7\uD83C\uDDE9";   // 🇧🇩

    private TextView historyView;
    private TextView display;
    private final Map<String, Button> operatorButtons = new HashMap<>();

    private String firstStr = "";
    private String operator = "";
    private String currentInput = "0";
    private boolean hasSecond = false;
    private boolean justCalculated = false;

    private final DecimalFormat df =
            new DecimalFormat("0.##########", new DecimalFormatSymbols(Locale.US));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(COLOR_BG);
        getWindow().setNavigationBarColor(COLOR_BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(COLOR_BG);
        int sidePad = dp(12);
        root.setPadding(sidePad, dp(16), sidePad, dp(18));

        // Display area (history line + main expression/result line)
        LinearLayout displayContainer = new LinearLayout(this);
        displayContainer.setOrientation(LinearLayout.VERTICAL);
        displayContainer.setGravity(Gravity.BOTTOM | Gravity.END);
        displayContainer.setPadding(dp(12), dp(8), dp(12), dp(16));

        historyView = new TextView(this);
        historyView.setText("");
        historyView.setTextSize(26);
        historyView.setTextColor(COLOR_HISTORY);
        historyView.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        historyView.setGravity(Gravity.END);
        historyView.setMaxLines(1);
        displayContainer.addView(historyView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        display = new TextView(this);
        display.setText("0");
        display.setTextSize(68);
        display.setTextColor(Color.WHITE);
        display.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        display.setGravity(Gravity.END | Gravity.BOTTOM);
        display.setMaxLines(1);
        displayContainer.addView(display, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        root.addView(displayContainer, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        // Keypad container
        LinearLayout keypad = new LinearLayout(this);
        keypad.setOrientation(LinearLayout.VERTICAL);

        String[][] rows = {
                {"C", "√", "%", "/"},
                {"7", "8", "9", "*"},
                {"4", "5", "6", "-"},
                {"1", "2", "3", "+"},
                {"0", ".", "="}
        };

        int gap = dp(6);
        for (String[] row : rows) {
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);

            for (String key : row) {
                Button btn = new Button(this);
                btn.setText(displayLabel(key));
                btn.setAllCaps(false);
                btn.setIncludeFontPadding(false);
                btn.setPadding(0, 0, 0, 0);
                btn.setGravity(Gravity.CENTER);
                btn.setStateListAnimator(null);

                if ("+-*/".contains(key)) {
                    btn.setTextSize(30);
                    btn.setTextColor(Color.WHITE);
                    btn.setBackground(makeCircleButton(COLOR_OP, COLOR_OP_RIPPLE));
                    operatorButtons.put(key, btn);
                } else if (key.equals("=")) {
                    btn.setTextSize(36);
                    btn.setTextColor(Color.WHITE);
                    btn.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
                    btn.setBackground(makeCircleButton(COLOR_OP, COLOR_OP_RIPPLE));
                } else if ("C√%".contains(key)) {
                    btn.setTextSize(26);
                    btn.setTextColor(Color.BLACK);
                    btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                    btn.setBackground(makeCircleButton(COLOR_UTIL, COLOR_UTIL_RIPPLE));
                } else {
                    btn.setTextSize(32);
                    btn.setTextColor(Color.WHITE);
                    btn.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
                    btn.setBackground(makeCircleButton(COLOR_NUM, COLOR_NUM_RIPPLE));
                }

                btn.setOnClickListener(v -> onButtonPress(key));

                float weight = key.equals("0") ? 2f : 1f;
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.MATCH_PARENT, weight);
                params.setMargins(gap, gap, gap, gap);
                rowLayout.addView(btn, params);
            }

            keypad.addView(rowLayout, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        }

        root.addView(keypad, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(420)));

        setContentView(root);

        root.post(() -> {
            int availW = root.getWidth() - root.getPaddingLeft() - root.getPaddingRight();
            int availH = root.getHeight() - root.getPaddingTop() - root.getPaddingBottom();
            int targetH = Math.min((int) (availW * 5f / 4f), (int) (availH * 0.72f));
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) keypad.getLayoutParams();
            lp.height = targetH;
            keypad.setLayoutParams(lp);
        });
    }

    private String displayLabel(String key) {
        switch (key) {
            case "+": return EMOJI_PLUS;
            case "-": return EMOJI_MINUS;
            case "*": return EMOJI_MUL;
            case "/": return EMOJI_DIV;
            default:  return key;
        }
    }

    private RippleDrawable makeCircleButton(int bgColor, int rippleColor) {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setCornerRadius(dp(999));
        shape.setColor(bgColor);

        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.RECTANGLE);
        mask.setCornerRadius(dp(999));
        mask.setColor(Color.WHITE);

        return new RippleDrawable(ColorStateList.valueOf(rippleColor), shape, mask);
    }

    private void highlightOperator(String activeOp) {
        for (Map.Entry<String, Button> entry : operatorButtons.entrySet()) {
            boolean isActive = entry.getKey().equals(activeOp);
            entry.getValue().setBackground(makeCircleButton(
                    isActive ? COLOR_OP_ACTIVE : COLOR_OP,
                    isActive ? COLOR_OP_ACTIVE_RIPPLE : COLOR_OP_RIPPLE));
        }
    }

    private void refreshDisplay() {
        String text;
        if (operator.isEmpty()) {
            text = currentInput;
        } else if (!hasSecond) {
            text = firstStr + " " + displayLabel(operator);
        } else {
            text = firstStr + " " + displayLabel(operator) + " " + currentInput;
        }

        int vlen = text.replace(EMOJI_PLUS, "XX")
                       .replace(EMOJI_MINUS, "XX")
                       .replace(EMOJI_MUL, "XX")
                       .replace(EMOJI_DIV, "XX")
                       .length();

        if (vlen <= 6) {
            display.setTextSize(68);
        } else if (vlen <= 9) {
            display.setTextSize(54);
        } else if (vlen <= 12) {
            display.setTextSize(42);
        } else if (vlen <= 16) {
            display.setTextSize(34);
        } else if (vlen <= 20) {
            display.setTextSize(28);
        } else {
            display.setTextSize(22);
        }

        display.setText(text);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void onButtonPress(String key) {
        if (key.equals("C")) {
            firstStr = "";
            operator = "";
            currentInput = "0";
            hasSecond = false;
            justCalculated = false;
            historyView.setText("");
            highlightOperator("");
            refreshDisplay();
            return;
        }

        if (key.matches("[0-9]")) {
            if (operator.isEmpty()) {
                if (justCalculated || currentInput.equals("0") || currentInput.equals("Error")) {
                    currentInput = key;
                    justCalculated = false;
                    historyView.setText("");
                } else if (currentInput.length() < 12) {
                    currentInput += key;
                }
            } else {
                if (!hasSecond) {
                    currentInput = key;
                    hasSecond = true;
                } else if (currentInput.equals("0")) {
                    currentInput = key;
                } else if (currentInput.length() < 12) {
                    currentInput += key;
                }
                highlightOperator("");
            }
            refreshDisplay();
            return;
        }

        if (key.equals(".")) {
            if (operator.isEmpty()) {
                if (justCalculated || currentInput.equals("Error")) {
                    currentInput = "0.";
                    justCalculated = false;
                    historyView.setText("");
                } else if (!currentInput.contains(".")) {
                    currentInput += ".";
                }
            } else {
                if (!hasSecond) {
                    currentInput = "0.";
                    hasSecond = true;
                } else if (!currentInput.contains(".")) {
                    currentInput += ".";
                }
                highlightOperator("");
            }
            refreshDisplay();
            return;
        }

        if (currentInput.equals("Error")) return;

        if ("+-*/".contains(key)) {
            if (operator.isEmpty()) {
                firstStr = stripTrailingDot(currentInput);
                operator = key;
                hasSecond = false;
                justCalculated = false;
                historyView.setText("");
            } else if (!hasSecond) {
                // Swap operator before typing the second number
                operator = key;
            } else {
                // Chain calculation: e.g. 5 + 3 * -> 8 *
                double a = Double.parseDouble(firstStr);
                double b = Double.parseDouble(currentInput);
                Double result = calculate(a, b, operator);
                if (result == null) {
                    showError();
                    return;
                }
                firstStr = format(result);
                currentInput = firstStr;
                operator = key;
                hasSecond = false;
            }
            highlightOperator(key);
            refreshDisplay();
            return;
        }

        if (key.equals("√")) {
            if (operator.isEmpty()) {
                double val = Double.parseDouble(currentInput);
                if (val < 0) {
                    showError();
                    return;
                }
                historyView.setText("√" + stripTrailingDot(currentInput) + " =");
                currentInput = format(Math.sqrt(val));
                justCalculated = true;
            } else if (!hasSecond) {
                double fVal = Double.parseDouble(firstStr);
                if (fVal < 0) {
                    showError();
                    return;
                }
                historyView.setText("√" + firstStr + " =");
                currentInput = format(Math.sqrt(fVal));
                firstStr = "";
                operator = "";
                hasSecond = false;
                justCalculated = true;
                highlightOperator("");
            } else {
                double val = Double.parseDouble(currentInput);
                if (val < 0) {
                    showError();
                    return;
                }
                currentInput = format(Math.sqrt(val));
            }
            refreshDisplay();
            return;
        }

        if (key.equals("%")) {
            if (operator.isEmpty()) {
                double val = Double.parseDouble(currentInput);
                historyView.setText(stripTrailingDot(currentInput) + "% =");
                currentInput = format(val / 100.0);
                justCalculated = true;
            } else if (!hasSecond) {
                double fVal = Double.parseDouble(firstStr);
                historyView.setText(firstStr + "% =");
                currentInput = format(fVal / 100.0);
                firstStr = "";
                operator = "";
                hasSecond = false;
                justCalculated = true;
                highlightOperator("");
            } else {
                double val = Double.parseDouble(currentInput);
                currentInput = format(val / 100.0);
            }
            refreshDisplay();
            return;
        }

        if (key.equals("=")) {
            if (operator.isEmpty() || !hasSecond) return;
            double a = Double.parseDouble(firstStr);
            double b = Double.parseDouble(currentInput);
            String cleanB = stripTrailingDot(currentInput);
            historyView.setText(firstStr + " " + displayLabel(operator) + " " + cleanB + " =");

            Double result = calculate(a, b, operator);
            if (result == null) {
                showError();
                return;
            }
            currentInput = format(result);
            firstStr = "";
            operator = "";
            hasSecond = false;
            justCalculated = true;
            highlightOperator("");
            refreshDisplay();
        }
    }

    private String stripTrailingDot(String s) {
        return s.endsWith(".") ? s.substring(0, s.length() - 1) : s;
    }

    private Double calculate(double a, double b, String op) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/": return b == 0 ? null : a / b;
            default:  return b;
        }
    }

    private String format(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) return "Error";
        if (value == 0) return "0";
        return df.format(value);
    }

    private void showError() {
        currentInput = "Error";
        firstStr = "";
        operator = "";
        hasSecond = false;
        justCalculated = true;
        highlightOperator("");
        refreshDisplay();
    }
}
