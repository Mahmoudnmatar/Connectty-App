package com.example.connectly;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import com.google.firebase.storage.FirebaseStorage;
import java.util.*;

public class ProfileFragment extends Fragment {
    private ImageView photo;
    private EditText name, bio;
    private TextView email;
    private Uri selected;
    private ActivityResultLauncher<Intent> picker;

    @Override public void onCreate(@Nullable Bundle b) {
        super.onCreate(b);
        picker = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                selected = result.getData().getData();
                photo.setImageURI(selected);
                uploadPhoto();
            }
        });
    }
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle b) {
        LinearLayout root = new LinearLayout(requireContext()); root.setPadding(22,22,22,22); root.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(requireContext()); title.setText("My Profile"); title.setTextSize(24); title.setTypeface(null,1);
        photo = new ImageView(requireContext()); photo.setImageResource(android.R.drawable.sym_def_app_icon);
        LinearLayout.LayoutParams imageLp = new LinearLayout.LayoutParams(180,180); imageLp.gravity=Gravity.CENTER; imageLp.topMargin=18; imageLp.bottomMargin=10;
        photo.setScaleType(ImageView.ScaleType.CENTER_CROP); root.addView(title); root.addView(photo,imageLp);
        Button change = new Button(requireContext()); change.setText("Change profile photo"); root.addView(change);
        name = new EditText(requireContext()); name.setHint("Your name"); root.addView(name);
        email = new TextView(requireContext()); root.addView(email);
        bio = new EditText(requireContext()); bio.setHint("Short bio"); bio.setMinLines(2); root.addView(bio);
        Button save = new Button(requireContext()); save.setText("Save profile"); root.addView(save);
        Button logout = new Button(requireContext()); logout.setText("Logout"); root.addView(logout);
        change.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT); intent.setType("image/*"); intent.addCategory(Intent.CATEGORY_OPENABLE); picker.launch(intent);
        });
        save.setOnClickListener(v -> saveProfile());
        logout.setOnClickListener(v -> { FirebaseAuth.getInstance().signOut(); startActivity(new Intent(requireContext(),AuthActivity.class)); requireActivity().finish(); });
        loadProfile(); return root;
    }
    private String uid() { return FirebaseAuth.getInstance().getCurrentUser().getUid(); }
    private DocumentReference profileRef() { return FirebaseFirestore.getInstance().collection("users").document(uid()); }
    private void loadProfile() {
        email.setText(FirebaseAuth.getInstance().getCurrentUser().getEmail());
        profileRef().get().addOnSuccessListener(d -> {
            if (!isAdded()) return;
            name.setText(d.getString("name")); bio.setText(d.getString("bio"));
            String url = d.getString("photoUrl");
            if (url != null && !url.isEmpty()) Glide.with(this).load(url).circleCrop().into(photo);
        });
    }
    private void uploadPhoto() {
        if (selected == null) return;
        Toast.makeText(requireContext(),"Uploading photo...",Toast.LENGTH_SHORT).show();
        FirebaseStorage.getInstance().getReference("profile_photos/"+uid()+".jpg").putFile(selected)
            .continueWithTask(task -> {
                if (!task.isSuccessful()) throw task.getException();
                return FirebaseStorage.getInstance().getReference("profile_photos/"+uid()+".jpg").getDownloadUrl();
            }).addOnSuccessListener(uri -> profileRef().update("photoUrl",uri.toString())
                .addOnSuccessListener(v -> Toast.makeText(requireContext(),"Photo updated",Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(requireContext(),e.getMessage(),Toast.LENGTH_LONG).show()))
            .addOnFailureListener(e -> Toast.makeText(requireContext(),e.getMessage(),Toast.LENGTH_LONG).show());
    }
    private void saveProfile() {
        Map<String,Object> data = new HashMap<>(); data.put("name",name.getText().toString().trim()); data.put("bio",bio.getText().toString().trim());
        profileRef().set(data, SetOptions.merge()).addOnSuccessListener(v -> Toast.makeText(requireContext(),"Profile saved",Toast.LENGTH_SHORT).show())
            .addOnFailureListener(e -> Toast.makeText(requireContext(),e.getMessage(),Toast.LENGTH_LONG).show());
    }
}
