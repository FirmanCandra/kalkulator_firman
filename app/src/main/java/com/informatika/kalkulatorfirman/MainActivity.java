package com.informatika.kalkulatorfirman;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private TextView tvExpr, tvResult;
    private String cur = "0";     // yang sedang diketik
    private Double stored = null; // angka sebelumnya
    private Character op = null;  // + - * /
    private boolean justEq = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvExpr = findViewById(R.id.tvExpr);
        tvResult = findViewById(R.id.tvResult);

        // Digit & titik
        int[] digits = {R.id.btn0,R.id.btn1,R.id.btn2,R.id.btn3,R.id.btn4,R.id.btn5,
                R.id.btn6,R.id.btn7,R.id.btn8,R.id.btn9,R.id.btnDot};
        for (int id : digits) findViewById(id).setOnClickListener(v ->
                input(((Button)v).getText().toString())
        );

        // Operator
        findViewById(R.id.btnPlus).setOnClickListener(v -> select('+'));
        findViewById(R.id.btnMinus).setOnClickListener(v -> select('-'));
        findViewById(R.id.btnMul).setOnClickListener(v -> select('*'));
        findViewById(R.id.btnDiv).setOnClickListener(v -> select('/'));

        // Fitur tambahan
        findViewById(R.id.btnEq).setOnClickListener(v -> evaluate());
        findViewById(R.id.btnAC).setOnClickListener(v -> clearAll());
        findViewById(R.id.btnPlusMinus).setOnClickListener(v -> toggleSign());
        findViewById(R.id.btnPercent).setOnClickListener(v -> toPercent());

        updateUI();
    }

    private void input(String t) {
        if (justEq) { cur = "0"; justEq = false; }
        if (t.equals(".")) {
            if (!cur.contains(".")) cur += ".";
        } else { // angka
            if (cur.equals("0")) cur = t; else cur += t;
        }
        updateUI();
    }

    private void select(char newOp) {
        double x = parse(cur);
        if (stored == null) stored = x;
        else if (op != null && !justEq) stored = compute(stored, x, op);
        op = newOp;
        cur = "0";
        justEq = false;
        updateUI();
    }

    private void evaluate() {
        if (op == null || stored == null) return;
        double x = parse(cur);
        if (op == '/' && x == 0) { Toast.makeText(this,"Tidak bisa dibagi 0",Toast.LENGTH_SHORT).show(); return; }
        double res = compute(stored, x, op);
        cur = trim(res);
        stored = null; op = null; justEq = true;
        updateUI();
    }

    private void clearAll() { cur = "0"; stored = null; op = null; justEq = false; updateUI(); }
    private void toggleSign() { if (!cur.equals("0")) cur = cur.startsWith("-") ? cur.substring(1) : "-" + cur; updateUI(); }
    private void toPercent() { double x = parse(cur); cur = trim(x / 100.0); updateUI(); }

    private void updateUI() {
        tvResult.setText(cur);
        if (stored != null && op != null) tvExpr.setText(trim(stored) + " " + symbol(op));
        else tvExpr.setText("");
    }

    private static double compute(double a, double b, char op) {
        switch (op) { case '+': return a+b; case '-': return a-b; case '*': return a*b; case '/': return a/b; }
        return b;
    }
    private static double parse(String s){ try { return Double.parseDouble(s); } catch(Exception e){ return 0; } }
    private static String trim(double d){ String s=String.valueOf(d); return s.endsWith(".0")?s.substring(0,s.length()-2):s; }
    private static String symbol(char c){ return c=='*'?"×": c=='/'?"÷": String.valueOf(c); }
}
