package com.example.connectly;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.*;
import com.google.firebase.firestore.*;
import java.util.*;

public class HomeFragment extends Fragment {
    private PostAdapter adapter;
    private ListenerRegistration registration;

    @Nullable @Override public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle b) {
        RecyclerView recycler = new RecyclerView(requireContext());
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setPadding(16,16,16,16);
        adapter = new PostAdapter();
        recycler.setAdapter(adapter);
        registration = FirebaseFirestore.getInstance().collection("posts")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener((snap, err) -> {
                if (!isAdded()) return;
                if (err != null) {
                    Toast.makeText(requireContext(), "Could not load posts: " + err.getMessage(), Toast.LENGTH_LONG).show();
                    return;
                }
                List<DocumentSnapshot> rows = new ArrayList<>();
                if (snap != null) rows.addAll(snap.getDocuments());
                adapter.setItems(rows);
            });
        return recycler;
    }

    @Override public void onDestroyView() {
        if (registration != null) registration.remove();
        super.onDestroyView();
    }

    static class PostAdapter extends RecyclerView.Adapter<PostAdapter.Holder> {
        private final List<DocumentSnapshot> items = new ArrayList<>();
        void setItems(List<DocumentSnapshot> data) {
            items.clear(); items.addAll(data); notifyDataSetChanged();
        }
        @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
            LinearLayout card = new LinearLayout(parent.getContext());
            card.setOrientation(LinearLayout.VERTICAL); card.setPadding(22,18,22,18);
            card.setBackgroundColor(0xFFF1F4FF);
            RecyclerView.LayoutParams lp = new RecyclerView.LayoutParams(-1,-2); lp.bottomMargin=16; card.setLayoutParams(lp);
            TextView author = new TextView(parent.getContext()); author.setTextColor(0xFF243FA8); author.setTextSize(16); author.setTypeface(null,1);
            TextView body = new TextView(parent.getContext()); body.setTextSize(15); body.setPadding(0,10,0,0);
            card.addView(author); card.addView(body);
            return new Holder(card, author, body);
        }
        @Override public void onBindViewHolder(@NonNull Holder h, int position) {
            DocumentSnapshot d = items.get(position);
            h.author.setText(d.getString("authorName") == null ? "User" : d.getString("authorName"));
            h.body.setText(d.getString("text") == null ? "" : d.getString("text"));
        }
        @Override public int getItemCount() { return items.size(); }
        static class Holder extends RecyclerView.ViewHolder {
            TextView author, body;
            Holder(View v, TextView a, TextView b) { super(v); author=a; body=b; }
        }
    }
}
