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

    TextView resultTextView, editTextText;

    Button AnswerButton, button0, button1 ,button2 ,button3 ,button4 ,button5 ,button6, button7, button8, button9, buttonPlus, buttonMinus, clearbutton, buttonMulti, buttonDivin, BackSpace;

    boolean editTextTextState = true;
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
        button9 = findViewById(R.id.button4);
        buttonPlus = findViewById(R.id.buttonPlus);
        buttonMinus = findViewById(R.id.buttonMinus);
        buttonMulti = findViewById(R.id.buttonMulti);
        buttonDivin = findViewById(R.id.buttonDivin);
        clearbutton = findViewById(R.id.clearbutton);
        BackSpace = findViewById(R.id.BackSpace);

        View.OnClickListener appendListener = v -> {
            if(editTextTextState==true){
                editTextText.setText("");
                editTextTextState = false;
            }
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
                editTextText.setText("Считай, зайка~");
                editTextTextState = true;
            }
        });

        BackSpace.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (editTextTextState == false) {
                    editTextText.setText((editTextText.getText().toString()).substring(0, editTextText.getText().length() - 1));
                    if (editTextText.getText().length() == 0 && editTextTextState == false) {
                        editTextText.setText("Считай, зайка~");
                        editTextTextState = true;
                    }
                }
            }
        });


        AnswerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String task = editTextText.getText().toString();
                try {
                    String res = calculate(task);
                    resultTextView.setText("Итог: " + res);
                } catch (IllegalArgumentException e) {
                    resultTextView.setText("Ошибка: " + e.getMessage());
                }
            }
        });
    }
    public static String calculate(String str){
        BigInteger remainLen = new BigInteger("100000000");
        BigInteger minusOne = new BigInteger("-1");
        BigInteger remain = new BigInteger("0");
        BigInteger remainNext = new BigInteger("0");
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
            if (op1 == '/'){
                if(next == BigInteger.ZERO){
                    throw new IllegalArgumentException("На ноль делить нельзя, глупенький~");
                }
                next = next.multiply(remainLen).add(remainNext);
                BigInteger resultV = result;
                BigInteger remainV = remain;
                result = resultV.multiply(remainLen).add(remainV).divide(next);
                remain = resultV.multiply(remainLen).add(remainV).remainder(next).divide(next.divide(remainLen));
                remainNext = BigInteger.ZERO;
            }else{
                if(i<n){
                    char op2 = str.charAt(i);
                    while(op2=='*' && i < n){
                        i++;
                        BigInteger next2 = readNum(str, i);
                        i += digitalLen(str, i);
                        next = next.multiply(remainLen).add(remainNext).multiply(next2);
                        remainNext = next.remainder(remainLen);
                        next = next.divide(remainLen);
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
                        next = next.multiply(remainLen).add(remainNext).divide(next2);
                        remainNext = next.remainder(remainLen);
                        next = next.divide(remainLen);
                        if(i<n){
                            op2 = str.charAt(i);
                        }
                    }
                }
                if(op1 == '+'){
                    remain = remain.add(remainNext);
                    result = result.multiply(remainLen).add(remain);
                    remain = result.remainder(remainLen);
                    result = result.divide(remainLen).add(next);
                    remainNext = BigInteger.ZERO;
                }
                else if(op1 == '-'){
                    remain = remain.subtract(remainNext);
                    result = result.multiply(remainLen).add(remain);
                    remain = result.remainder(remainLen);
                    result = result.divide(remainLen).subtract(next);
                    remainNext = BigInteger.ZERO;
                }
                else if(op1 == '*'){
                    next = next.multiply(remainLen).add(remainNext);
                    result = result.multiply(remainLen).add(remain).multiply(next);
                    remain = result.divide(remainLen).remainder(remainLen);
                    result = result.divide(remainLen).divide(remainLen);
                    remainNext = BigInteger.ZERO;
                }else if(op1 == '/'){
                    if(next == BigInteger.ZERO){
                        throw new IllegalArgumentException("На ноль делить нельзя, глупенький~");
                    }
                    next = next.multiply(remainLen).add(remainNext);
                    BigInteger resultV = result;
                    BigInteger remainV = remain;
                    result = resultV.multiply(remainLen).add(remainV).divide(next);
                    remain = resultV.multiply(remainLen).add(remainV).remainder(next).divide(next.divide(remainLen));
                    remainNext = BigInteger.ZERO;
                }
            }
        }
        if (remain == BigInteger.ZERO) {
            return String.valueOf(result);
        }
        else{
            return String.valueOf(result + "," + remain);
        }
    }
    public static BigInteger readNum(String str, int start){
        BigInteger num = BigInteger.ZERO;
        BigInteger ten = new BigInteger("10");
        int i = start;
        while(i<str.length() && Character.isDigit(str.charAt(i))){
            num = (num.multiply(ten)).add(BigInteger.valueOf(str.charAt(i)-'0'));
            i++;
        }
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