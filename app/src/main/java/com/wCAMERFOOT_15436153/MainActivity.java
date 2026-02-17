package com.wCAMERFOOT_15436153;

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

public class MainActivity extends AppCompatActivity {

    private EditText editTextDataLeft, editTextMBPerHour;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textStreamingHoursLeftResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextDataLeft = findViewById(R.id.editTextDataLeft);
        editTextMBPerHour = findViewById(R.id.editTextMBPerHour);
        btnCalculate = findViewById(R.id.btnCalculateStreamingHoursLeft);
        btnCopy = findViewById(R.id.btnCopyStreamingHoursLeft);
        btnShare = findViewById(R.id.btnShareStreamingHoursLeft);
        btnReset = findViewById(R.id.btnResetStreamingHoursLeft);
        resultCard = findViewById(R.id.resultCardStreamingHoursLeft);
        textStreamingHoursLeftResult = findViewById(R.id.textStreamingHoursLeftResult);

        resultCard.setVisibility(View.VISIBLE);
        textStreamingHoursLeftResult.setText("Streaming hours will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateStreamingHoursLeft();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateStreamingHoursLeft() {
        String dataStr = editTextDataLeft.getText().toString().trim();
        String mbStr = editTextMBPerHour.getText().toString().trim();

        if (dataStr.isEmpty() || mbStr.isEmpty()) {
            Toast.makeText(this, "Enter data left and stream rate.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double dataGB = Double.parseDouble(dataStr);
            double mbPerHour = Double.parseDouble(mbStr);

            if (dataGB < 0 || mbPerHour <= 0) {
                resultText = "Data must be ≥ 0 and MB/hour > 0.";
                btnCopy.setVisibility(View.GONE);
                btnShare.setVisibility(View.GONE);
            } else {
                double totalMB = dataGB * 1024;
                double hours = totalMB / mbPerHour;
                resultText = "Streaming Hours Left: " + String.format("%.2f", hours);
                btnCopy.setVisibility(View.VISIBLE);
                btnShare.setVisibility(View.VISIBLE);
            }

            textStreamingHoursLeftResult.setText(resultText);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input! Use numbers only.", Toast.LENGTH_SHORT).show();
            textStreamingHoursLeftResult.setText("Streaming hours will appear here.");
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("StreamingHoursLeft Result", resultText);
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
        editTextDataLeft.setText("");
        editTextMBPerHour.setText("");
        resultText = "";
        textStreamingHoursLeftResult.setText("Streaming hours will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}