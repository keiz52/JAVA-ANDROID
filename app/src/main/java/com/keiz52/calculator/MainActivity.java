package com.keiz52.calculator;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.math.BigDecimal;
import java.math.MathContext;

public class MainActivity extends Activity {
    private TextView display;
    private TextView history;

    private String current = "0";
    private String operation = "";
    private BigDecimal firstNumber = BigDecimal.ZERO;
    private boolean newNumber = true;

    private final int background = Color.parseColor("#10111B");
    private final int buttonColor = Color.parseColor("#262839");
    private final int operatorColor = Color.parseColor("#39305F");
    private final int accent = Color.parseColor("#6552E8");

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(background);
        getWindow().setNavigationBarColor(background);

        createInterface();
    }

    // Создание интерфейса калькулятора
    private void createInterface() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(background);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));

        TextView title = new TextView(this);
        title.setText("Калькулятор");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        title.setTypeface(null, Typeface.BOLD);
        title.setPadding(dp(8), dp(8), dp(8), dp(16));
        root.addView(title);

        // Область отображения вычислений
        LinearLayout screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setGravity(Gravity.BOTTOM);
        screen.setPadding(dp(16), dp(12), dp(16), dp(20));
        screen.setBackground(rounded("#191B2A", 22));

        history = new TextView(this);
        history.setTextColor(Color.parseColor("#A9ADC3"));
        history.setTextSize(19);
        history.setGravity(Gravity.END);
        history.setMaxLines(1);
        screen.addView(history);

        display = new TextView(this);
        display.setText("0");
        display.setTextColor(Color.WHITE);
        display.setTextSize(44);
        display.setTypeface(null, Typeface.BOLD);
        display.setGravity(Gravity.END);
        display.setMaxLines(1);
        screen.addView(display);

        LinearLayout.LayoutParams screenParams =
                new LinearLayout.LayoutParams(-1, 0, 1.5f);
        screenParams.setMargins(0, 0, 0, dp(12));
        root.addView(screen, screenParams);

        // Расположение кнопок
        String[][] keys = {
                {"AC", "±", "%", "÷"},
                {"7", "8", "9", "×"},
                {"4", "5", "6", "−"},
                {"1", "2", "3", "+"},
                {"00", "0", ".", "="}
        };

        for (String[] rowKeys : keys) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);

            root.addView(row,
                    new LinearLayout.LayoutParams(-1, 0, 1));

            for (String key : rowKeys) {
                Button button = createButton(key);

                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(0, -1, 1);

                params.setMargins(dp(4), dp(4), dp(4), dp(4));
                row.addView(button, params);
            }
        }

        setContentView(root);
    }

    // Настройка внешнего вида кнопок
    private Button createButton(String key) {
        Button button = new Button(this);
        button.setText(key);
        button.setTextColor(Color.WHITE);
        button.setTextSize(24);
        button.setAllCaps(false);
        button.setPadding(0, 0, 0, 0);
        button.setMinWidth(0);
        button.setMinHeight(0);
        button.setMinimumWidth(0);
        button.setMinimumHeight(0);
        button.setBackgroundTintList(null);
        button.setStateListAnimator(null);

        int color = buttonColor;

        if (isOperator(key)) {
            color = operatorColor;
        } else if (key.equals("=")) {
            color = accent;
        } else if (key.equals("AC") ||
                   key.equals("±") ||
                   key.equals("%")) {
            color = Color.parseColor("#34384C");
        }

        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(18));
        button.setBackground(shape);

        button.setOnClickListener(v -> handleClick(key));

        return button;
    }

    // Обработка нажатий
    private void handleClick(String key) {
        try {
            if (key.equals("AC")) {
                clear();
            } else if (key.equals("±")) {
                changeSign();
            } else if (key.equals("%")) {
                percentage();
            } else if (key.equals("=")) {
                calculateResult();
            } else if (isOperator(key)) {
                selectOperation(key);
            } else if (key.equals(".")) {
                addDecimal();
            } else {
                addNumber(key);
            }

            updateDisplay();

        } catch (ArithmeticException e) {
            showError();
        } catch (NumberFormatException e) {
            showError();
        }
    }

    // Ввод цифр
    private void addNumber(String number) {
        if (newNumber || current.equals("Ошибка")) {
            if (operation.isEmpty()) history.setText("");
            current = "0";
            newNumber = false;
        }

        if (current.equals("0")) {
            current = number.equals("00") ? "0" : number;
        } else if (current.length() + number.length() <= 16) {
            current += number;
        }
    }

    // Ввод десятичной точки
    private void addDecimal() {
        if (newNumber || current.equals("Ошибка")) {
            if (operation.isEmpty()) history.setText("");
            current = "0";
            newNumber = false;
        }

        if (!current.contains(".")) {
            current += ".";
        }
    }

    // Проверка арифметической операции
    private boolean isOperator(String key) {
        return key.equals("+") ||
               key.equals("−") ||
               key.equals("×") ||
               key.equals("÷");
    }

    // Выбор арифметической операции
    private void selectOperation(String selected) {
        if (current.equals("Ошибка")) return;

        if (!operation.isEmpty() && !newNumber) {
            firstNumber = calculate(
                    firstNumber,
                    new BigDecimal(current),
                    operation
            );
            current = format(firstNumber);
        } else {
            firstNumber = new BigDecimal(current);
        }

        operation = selected;
        history.setText(current + " " + operation);
        newNumber = true;
    }

    // Получение результата
    private void calculateResult() {
        if (operation.isEmpty() || newNumber) return;

        BigDecimal secondNumber = new BigDecimal(current);

        history.setText(
                format(firstNumber) + " " +
                operation + " " + current + " ="
        );

        BigDecimal result = calculate(
                firstNumber, secondNumber, operation
        );

        current = format(result);
        operation = "";
        newNumber = true;
    }

    // Выполнение арифметических операций
    private BigDecimal calculate(BigDecimal a,
                                 BigDecimal b,
                                 String op) {
        switch (op) {
            case "+":
                return a.add(b, MathContext.DECIMAL64);
            case "−":
                return a.subtract(b, MathContext.DECIMAL64);
            case "×":
                return a.multiply(b, MathContext.DECIMAL64);
            case "÷":
                if (b.compareTo(BigDecimal.ZERO) == 0) {
                    throw new ArithmeticException();
                }
                return a.divide(b, MathContext.DECIMAL64);
            default:
                return b;
        }
    }

    // Изменение знака числа
    private void changeSign() {
        if (current.equals("Ошибка")) return;

        current = format(new BigDecimal(current).negate());
        newNumber = false;
    }

    // Вычисление процентов
    private void percentage() {
        if (current.equals("Ошибка")) return;

        current = format(
                new BigDecimal(current)
                        .divide(new BigDecimal("100"))
        );

        newNumber = false;
    }

    // Очистка калькулятора
    private void clear() {
        current = "0";
        operation = "";
        firstNumber = BigDecimal.ZERO;
        newNumber = true;
        history.setText("");
    }

    // Обработка ошибок вычисления
    private void showError() {
        current = "Ошибка";
        operation = "";
        firstNumber = BigDecimal.ZERO;
        newNumber = true;
        history.setText("Недопустимая операция");
        updateDisplay();
    }

    // Форматирование результата
    private String format(BigDecimal value) {
        BigDecimal number = value.stripTrailingZeros();

        if (number.scale() < -16 || number.scale() > 20) {
            return number.toEngineeringString();
        }

        String result = number.toPlainString();

        return result.length() > 20
                ? number.toEngineeringString()
                : result;
    }

    // Обновление экрана
    private void updateDisplay() {
        display.setText(current);

        if (current.length() > 12) {
            display.setTextSize(26);
        } else if (current.length() > 9) {
            display.setTextSize(34);
        } else {
            display.setTextSize(44);
        }
    }

    // Закругление элементов интерфейса
    private GradientDrawable rounded(String color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.parseColor(color));
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    // Перевод размеров в dp
    private int dp(int value) {
        return Math.round(value *
                getResources().getDisplayMetrics().density);
    }
}
