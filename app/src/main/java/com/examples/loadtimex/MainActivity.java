package com.examples.loadtimex;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextFileSize, editTextSpeed;
    private AppCompatButton btnCalc, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textLoadTimeResult;
    private String resultText = "";

    DecimalFormat format = new DecimalFormat("#,##0.0");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextFileSize = findViewById(R.id.editTextFileSize);
        editTextSpeed = findViewById(R.id.editTextSpeed);
        btnCalc = findViewById(R.id.btnCalculateTime);
        btnCopy = findViewById(R.id.btnCopyLoadTime);
        btnShare = findViewById(R.id.btnShareLoadTime);
        btnReset = findViewById(R.id.btnResetLoadTime);
        resultCard = findViewById(R.id.resultCardLoadTime);
        textLoadTimeResult = findViewById(R.id.textLoadTimeResult);

        resultCard.setVisibility(View.VISIBLE);
        textLoadTimeResult.setText("Download time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateLoadTime();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void calculateLoadTime() {
        String fileSizeStr = editTextFileSize.getText().toString().trim();
        String speedStr = editTextSpeed.getText().toString().trim();

        if (fileSizeStr.isEmpty() || speedStr.isEmpty()) {
            Toast.makeText(this, "Enter both file size and speed.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            double fileSizeMB = Double.parseDouble(fileSizeStr);
            double speedMbps = Double.parseDouble(speedStr);

            if (fileSizeMB <= 0 || speedMbps <= 0) {
                Toast.makeText(this, "Values must be positive.", Toast.LENGTH_SHORT).show();
                return;
            }

            // 1 MB = 8 Megabits. Download Time = MB * 8 / speed (seconds)
            double timeSeconds = (fileSizeMB * 8) / speedMbps;

            String timeString;
            if (timeSeconds < 60) {
                timeString = format.format(timeSeconds) + " seconds";
            } else {
                double timeMinutes = timeSeconds / 60.0;
                if (timeMinutes < 60) {
                    timeString = format.format(timeMinutes) + " minutes";
                } else {
                    double timeHours = timeMinutes / 60.0;
                    timeString = format.format(timeHours) + " hours";
                }
            }

            resultText = "Estimated download time: " + timeString;
            textLoadTimeResult.setText(resultText);

            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("LoadTimeX Result", resultText);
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
        editTextFileSize.setText("");
        editTextSpeed.setText("");
        resultText = "";
        textLoadTimeResult.setText("Download time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}