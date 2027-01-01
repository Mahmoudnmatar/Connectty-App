package com.example.connectly;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class AuthActivity extends AppCompatActivity {
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private EditText name, email, password;
    private boolean registering = false;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        if (auth.getCurrentUser() != null) { openMain(); return; }
        showForm();
    }

    private void showForm() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(32, 48, 32, 32);
        page.setGravity(Gravity.CENTER_VERTICAL);
        page.setBackgroundColor(0xFFF5F7FF);

        TextView brand = new TextView(this);
        brand.setText("Connectly");
        brand.setTextSize(32); brand.setTextColor(0xFF243FA8);
        brand.setGravity(Gravity.CENTER); brand.setTypeface(null, 1);
        page.addView(brand, matchWrap());

        TextView subtitle = new TextView(this);
        subtitle.setText("Connect with people. Share your moments.");
        subtitle.setTextSize(14); subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 8, 0, 28);
        page.addView(subtitle, matchWrap());

        name = field("Full name", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        email = field("Email address", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        password = field("Password (at least 6 characters)", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        page.addView(name); page.addView(email); page.addView(password);
        name.setVisibility(View.GONE);

        Button submit = new Button(this); submit.setText("Log in");
        page.addView(submit, matchWrap());
        Button switchMode = new Button(this); switchMode.setText("Create a new account");
        page.addView(switchMode, matchWrap());
        submit.setOnClickListener(v -> submit());
        switchMode.setOnClickListener(v -> {
            registering = !registering;
            name.setVisibility(registering ? View.VISIBLE : View.GONE);
            submit.setText(registering ? "Create account" : "Log in");
            switchMode.setText(registering ? "I already have an account" : "Create a new account");
        });
        setContentView(page);
    }

    private EditText field(String hint, int type) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setHint(hint);
        e.setInputType(type); e.setPadding(24, 18, 24, 18);
        LinearLayout.LayoutParams lp = matchWrap(); lp.bottomMargin = 14; e.setLayoutParams(lp);
        e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF3157D5));
        return e;
    }
    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(-1, -2);
    }

    private void submit() {
        String em = email.getText().toString().trim();
        String pw = password.getText().toString();
        if (em.isEmpty() || pw.length() < 6 || (registering && name.getText().toString().trim().isEmpty())) {
            Toast.makeText(this, "Enter valid details. Password must be 6+ characters.", Toast.LENGTH_LONG).show(); return;
        }
        if (registering) {
            String display = name.getText().toString().trim();
            auth.createUserWithEmailAndPassword(em, pw).addOnSuccessListener(r -> {
                String uid = auth.getCurrentUser().getUid();
                Map<String,Object> profile = new HashMap<>();
                profile.put("uid", uid); profile.put("name", display); profile.put("email", em);
                profile.put("bio", ""); profile.put("photoUrl", "");
                db.collection("users").document(uid).set(profile)
                    .addOnSuccessListener(x -> openMain())
                    .addOnFailureListener(e -> toast(e.getMessage()));
            }).addOnFailureListener(e -> toast(e.getMessage()));
        } else {
            auth.signInWithEmailAndPassword(em, pw)
                .addOnSuccessListener(r -> openMain())
                .addOnFailureListener(e -> toast(e.getMessage()));
        }
    }
    private void toast(String s) { Toast.makeText(this, s == null ? "Something went wrong" : s, Toast.LENGTH_LONG).show(); }
    private void openMain() { startActivity(new Intent(this, MainActivity.class)); finish(); }
}
