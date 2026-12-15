package com.sie.simplecalc;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.math.BigInteger;

public class MainActivity extends AppCompatActivity {

    TextView resultTextView;
    EditText editTextText;
    Button AnswerButton, button0, button1 ,button2 ,button3 ,button4 ,button5 ,button6, button7, button8, button9, buttonPlus, buttonMinus, clearbutton, buttonMulti, buttonDivin;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        resultTextView = findViewById(R.id.resultTextView);
        editTextText = findViewById(R.id.editTextText);
        AnswerButton = findViewById(R.id.AnswerButton);
        button0 = findViewById(R.id.button0);
        button1 = findViewById(R.id.button1);
        button2 = findViewById(R.id.button2);
        button3 = findViewById(R.id.button3);
        button4 = findViewById(R.id.button4);
        button5 = findViewById(R.id.button5);
        button6 = findViewById(R.id.button6);
        button7 = findViewById(R.id.button7);
        button8 = findViewById(R.id.button8);
        button9 = findViewById(R.id.button9);
        buttonPlus = findViewById(R.id.buttonPlus);
        buttonMinus = findViewById(R.id.buttonMinus);
        buttonMulti = findViewById(R.id.buttonMulti);
        buttonDivin = findViewById(R.id.buttonDivin);
        clearbutton = findViewById(R.id.clearbutton);

        View.OnClickListener appendListener = v -> {
            Button b = (Button) v;
            editTextText.append(b.getText().toString());
        };

        button0.setOnClickListener(appendListener);
        button1.setOnClickListener(appendListener);
        button2.setOnClickListener(appendListener);
        button3.setOnClickListener(appendListener);
        button4.setOnClickListener(appendListener);
        button5.setOnClickListener(appendListener);
        button6.setOnClickListener(appendListener);
        button7.setOnClickListener(appendListener);
        button8.setOnClickListener(appendListener);
        button9.setOnClickListener(appendListener);
        buttonPlus.setOnClickListener(appendListener);
        buttonMinus.setOnClickListener(appendListener);
        buttonMulti.setOnClickListener(appendListener);
        buttonDivin.setOnClickListener(appendListener);

        clearbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resultTextView.setText("Итог: ");
                editTextText.setText("");
            }
        });

        AnswerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String task = editTextText.getText().toString();
                try {
                    BigInteger res = calculate(task);
                    resultTextView.setText("Итог: " + String.valueOf(res));
                } catch (IllegalArgumentException e) {
                    resultTextView.setText("Ошибка: " + e.getMessage());
                }
            }
        });
    }
    public static BigInteger calculate(String str){
        BigInteger minusOne = new BigInteger("-1");
        int i = 0;
        int n = str.length();
        boolean negative = false;
        if(str.charAt(i) == '-'){
            negative = true;
            i++;
        }
        BigInteger num;
        BigInteger next;

        num = readNum(str, i);
        i += digitalLen(str, i);

        BigInteger result = negative? num.multiply(minusOne) : num;
        while(i < n){
            char op1 = str.charAt(i);
            i++;
            next = readNum(str, i);
            i += digitalLen(str, i);
            if(i<n){
                char op2 = str.charAt(i);
                while(op2=='*' && i < n){
                    i++;
                    BigInteger next2 = readNum(str, i);
                    i += digitalLen(str, i);
                    next = next.multiply(next2);
                    if(i<n){
                        op2 = str.charAt(i);
                    }
                }
                while(op2=='/' && i < n){
                    i++;
                    BigInteger next2 = readNum(str, i);
                    if(next2 == BigInteger.ZERO){
                        throw new IllegalArgumentException("На ноль делить нельзя, глупенький~");
                    }
                    i += digitalLen(str, i);
                    next = next.divide(next2);
                    if(i<n){
                        op2 = str.charAt(i);
                    }
                }
            }
            if(op1 == '+'){
                result = result.add(next);
            }
            else if(op1 == '-'){
                result = result.subtract(next);
            }
            else if(op1 == '*'){
                result = result.multiply(next);
            }else if(op1 == '/'){
                if(next == BigInteger.ZERO){
                    throw new IllegalArgumentException("На ноль делить нельзя, глупенький~");
                }
                result = result.divide(next);
            }
        }

        return result;
    }
    public static BigInteger readNum(String str, int start){
        BigInteger num = BigInteger.ZERO;
        BigInteger ten = new BigInteger("10");
        int i = start;
        while(i<str.length() && Character.isDigit(str.charAt(i))){
            num = (num.multiply(ten)).add(BigInteger.valueOf(str.charAt(i)-'0'));
            i++;
        }
        System.out.println(num);
        return num;
    }
    public static int digitalLen(String str, int start){
        int i = start;
        while(i<(str.length()) && Character.isDigit(str.charAt(i))){
            i++;
        }
        return i-start;
    }
}