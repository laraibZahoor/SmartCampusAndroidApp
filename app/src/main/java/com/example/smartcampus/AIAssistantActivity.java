package com.example.smartcampus;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class AIAssistantActivity extends AppCompatActivity {

    private EditText messageInput;
    private LinearLayout chatContainer;
    private ScrollView chatScroll;

    private final String welcomeMessage =
            "Hello! I am your SmartCampus AI Assistant. Ask me anything about Students, Attendance, Timetable, Assignments, Notes, Reminders, Subjects, Database or Examination.";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aiassistant);

        // Initialize trained ANN model
        SmartCampusAI.initialize(this);

        messageInput = findViewById(R.id.messageInput);
        chatContainer = findViewById(R.id.chatContainer);
        chatScroll = findViewById(R.id.chatScroll);

        Button sendButton = findViewById(R.id.sendButton);
        Button clearChatButton = findViewById(R.id.clearChatButton);

        sendButton.setOnClickListener(v -> sendMessage());

        clearChatButton.setOnClickListener(v -> showClearConfirmation());

        messageInput.setOnEditorActionListener((v, actionId, event) -> {
            sendMessage();
            return true;
        });
    }

    private void sendMessage() {

        String question = messageInput.getText().toString().trim();

        if (question.isEmpty()) {
            messageInput.setError("Please enter a question");
            return;
        }

        addMessage(question, true);

        String answer = SmartCampusAI.getResponse(question);

        messageInput.setText("");

        InputMethodManager keyboard =
                (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);

        if (keyboard != null) {
            keyboard.hideSoftInputFromWindow(
                    messageInput.getWindowToken(), 0);
        }

        addMessage(answer, false);

        chatScroll.post(() ->
                chatScroll.fullScroll(ScrollView.FOCUS_DOWN));
    }

    private void showClearConfirmation() {

        new AlertDialog.Builder(this)
                .setTitle("Clear Chat")
                .setMessage("Are you sure you want to delete all chat messages?")
                .setPositiveButton("Yes, Clear", (dialog, which) -> clearChat())
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .setCancelable(true)
                .show();
    }

    private void clearChat() {

        chatContainer.removeAllViews();

        addMessage(welcomeMessage, false);

        messageInput.setText("");

        Toast.makeText(
                this,
                "Chat cleared successfully",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void addMessage(String message, boolean isUser) {

        TextView textView = new TextView(this);

        textView.setText(message);
        textView.setTextSize(15);
        textView.setTextColor(Color.rgb(96, 66, 127));
        textView.setPadding(14, 12, 14, 12);

        textView.setMaxWidth(
                (int) (getResources().getDisplayMetrics().widthPixels * 0.78)
        );

        GradientDrawable background = new GradientDrawable();

        background.setCornerRadius(35);

        background.setColor(isUser
                ? Color.rgb(237, 229, 248)
                : Color.WHITE);

        background.setStroke(2, Color.rgb(201, 181, 232));

        textView.setBackground(background);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 8, 0, 8);

        params.gravity = isUser
                ? Gravity.END
                : Gravity.START;

        textView.setLayoutParams(params);

        chatContainer.addView(textView);

        chatScroll.post(() ->
                chatScroll.fullScroll(ScrollView.FOCUS_DOWN));
    }
}
