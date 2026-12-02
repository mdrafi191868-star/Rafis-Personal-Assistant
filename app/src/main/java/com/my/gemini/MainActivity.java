package com.my.gemini;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    TextView chatDisplay;
    EditText inputBox;
    Button sendBtn, micBtn;
    DevicePolicyManager deviceManager;
    ComponentName compName;
    TextToSpeech tts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        chatDisplay = findViewById(R.id.chatDisplay);
        inputBox = findViewById(R.id.inputBox);
        sendBtn = findViewById(R.id.sendBtn);
        micBtn = findViewById(R.id.micBtn);

        deviceManager = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        compName = new ComponentName(this, MyAdmin.class);

        tts = new TextToSpeech(this, status -> {
            if (status != TextToSpeech.ERROR) {
                tts.setLanguage(Locale.US);
            }
        });

        sendBtn.setOnClickListener(v -> {
            String text = inputBox.getText().toString().trim();
            if (!text.isEmpty()) {
                processCommand(text);
                inputBox.setText("");
            }
        });

        micBtn.setOnClickListener(v -> startVoiceInput());
    }

    private void startVoiceInput() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true);
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "রাফিস পার্সোনাল অ্যাসিস্ট্যান্ট শুনছে...");
        startActivityForResult(intent, 100);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) {
                processCommand(results.get(0));
            }
        }
    }

    private void processCommand(String rawCommand) {
        chatDisplay.append("\n\nরাফি: " + rawCommand);
        String cmd = rawCommand.toLowerCase();
        String reply = "";

        if (cmd.contains("lock")) {
            if (deviceManager.isAdminActive(compName)) {
                reply = "Locking the phone...";
                respond(reply);
                deviceManager.lockNow();
                return;
            } else {
                Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
                intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, compName);
                intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "রাফিস পার্সোনাল অ্যাসিস্ট্যান্টকে ফোন লক করার পারমিশন দিন");
                startActivity(intent);
                reply = "Please enable Device Admin permission first.";
            }
        } else if (cmd.contains("time") || cmd.contains("সময়")) {
            String time = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
            reply = "The current time is " + time;
        } else if (cmd.contains("your name") || cmd.contains("তুমি কে")) {
            reply = "I am Rafis Personal Assistant, your offline assistant.";
        } else if (cmd.contains("hello") || cmd.contains("hi")) {
            reply = "Hello Rafi! How can I help you today?";
        } else {
            reply = "You said: " + rawCommand;
        }

        respond(reply);
    }

    private void respond(String text) {
        chatDisplay.append("\nরাফিস পার্সোনাল অ্যাসিস্ট্যান্ট: " + text);
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
    }
}
