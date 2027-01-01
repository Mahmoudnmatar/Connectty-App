package com.example.connectly;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.util.*;

public class AddPostFragment extends Fragment {
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle b) {
        LinearLayout root = new LinearLayout(requireContext()); root.setPadding(22,22,22,22); root.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(requireContext()); title.setText("Create a post"); title.setTextSize(24); title.setTypeface(null,1);
        EditText input = new EditText(requireContext()); input.setHint("What's on your mind?"); input.setMinLines(5); input.setGravity(Gravity.TOP);
        Button publish = new Button(requireContext()); publish.setText("Publish post");
        root.addView(title); root.addView(input, new LinearLayout.LayoutParams(-1,0,1)); root.addView(publish);
        publish.setOnClickListener(v -> {
            String text = input.getText().toString().trim();
            if (text.isEmpty()) { input.setError("Write something first"); return; }
            String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
            FirebaseFirestore.getInstance().collection("users").document(uid).get().addOnSuccessListener(user -> {
                Map<String,Object> post = new HashMap<>();
                post.put("text", text); post.put("authorId", uid);
                post.put("authorName", user.getString("name") == null ? "User" : user.getString("name"));
                post.put("createdAt", FieldValue.serverTimestamp());
                FirebaseFirestore.getInstance().collection("posts").add(post)
                    .addOnSuccessListener(r -> { input.setText(""); Toast.makeText(requireContext(),"Post published",Toast.LENGTH_SHORT).show(); })
                    .addOnFailureListener(e -> Toast.makeText(requireContext(),e.getMessage(),Toast.LENGTH_LONG).show());
            });
        });
        return root;
    }
}
