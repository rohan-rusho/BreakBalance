package com.eultrapro4s.breakbalance;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextBreakTime, editTextWorkTime;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textBalanceResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextBreakTime = findViewById(R.id.editTextBreakTime);
        editTextWorkTime = findViewById(R.id.editTextWorkTime);
        btnCalculate = findViewById(R.id.btnCalculateBalance);
        btnCopy = findViewById(R.id.btnCopyBalance);
        btnShare = findViewById(R.id.btnShareBalance);
        btnReset = findViewById(R.id.btnResetBalance);
        resultCard = findViewById(R.id.resultCardBreakBalance);
        textBalanceResult = findViewById(R.id.textBalanceResult);

        resultCard.setVisibility(View.VISIBLE);
        textBalanceResult.setText("Your balance % will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateBalance();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateBalance() {
        String breakStr = editTextBreakTime.getText().toString().trim();
        String workStr = editTextWorkTime.getText().toString().trim();

        if (breakStr.isEmpty() || workStr.isEmpty()) {
            Toast.makeText(this, "Enter both break time and work time.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int breakTime = Integer.parseInt(breakStr);
            int workTime = Integer.parseInt(workStr);

            if (breakTime < 0 || workTime < 0) {
                resultText = "Minutes must be non-negative.";
            } else if (breakTime == 0 && workTime == 0) {
                resultText = "Enter at least a minute of break or work!";
            } else {
                int total = breakTime + workTime;
                double percent = total == 0 ? 0 : ((double) breakTime / total) * 100;
                String level;
                if (percent >= 40) {
                    level = "HIGH BALANCE";
                } else if (percent >= 20) {
                    level = "MODERATE BALANCE";
                } else {
                    level = "LOW BALANCE";
                }
                resultText = "Balance: " + String.format("%.2f", percent) + " %\n" + level +
                        "\nBreak: " + breakTime + " min\nWork: " + workTime + " min";
            }
            textBalanceResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("BreakBalance Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextBreakTime.setText("");
        editTextWorkTime.setText("");
        resultText = "";
        textBalanceResult.setText("Your balance % will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}