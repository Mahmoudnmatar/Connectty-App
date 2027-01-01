package com.example.connectly;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import java.util.*;

public class ChatFragment extends Fragment {
    private EditText input;
    private DatabaseReference ref;
    private ValueEventListener listener;
    private ChatAdapter adapter;

    @Nullable @Override public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle b) {
        LinearLayout root = new LinearLayout(requireContext()); root.setPadding(14,14,14,14); root.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(requireContext()); title.setText("Community Chat"); title.setTextSize(22); title.setTypeface(null,1);
        RecyclerView messages = new RecyclerView(requireContext());
        messages.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ChatAdapter(FirebaseAuth.getInstance().getUid());
        messages.setAdapter(adapter);
        LinearLayout composer = new LinearLayout(requireContext());
        input = new EditText(requireContext()); input.setHint("Write a message");
        Button send = new Button(requireContext()); send.setText("Send");
        composer.addView(input,new LinearLayout.LayoutParams(0,-2,1)); composer.addView(send);
        root.addView(title); root.addView(messages,new LinearLayout.LayoutParams(-1,0,1)); root.addView(composer);
        ref = FirebaseDatabase.getInstance().getReference("messages");
        send.setOnClickListener(v -> sendMessage());
        listener = new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<ChatMessage> rows = new ArrayList<>();
                for (DataSnapshot item : snapshot.getChildren()) {
                    String sender = item.child("senderId").getValue(String.class);
                    String text = item.child("text").getValue(String.class);
                    Long timestamp = item.child("timestamp").getValue(Long.class);
                    rows.add(new ChatMessage(sender, text, timestamp == null ? 0L : timestamp));
                }
                adapter.setItems(rows);
                if (!rows.isEmpty()) messages.scrollToPosition(rows.size()-1);
            }
            @Override public void onCancelled(@NonNull DatabaseError error) {
                if (isAdded()) Toast.makeText(requireContext(),error.getMessage(),Toast.LENGTH_LONG).show();
            }
        };
        ref.orderByChild("timestamp").addValueEventListener(listener);
        return root;
    }

    private void sendMessage() {
        String text = input.getText().toString().trim(); if (text.isEmpty()) return;
        String uid = FirebaseAuth.getInstance().getUid();
        Map<String,Object> msg = new HashMap<>();
        msg.put("senderId",uid); msg.put("text",text); msg.put("timestamp",ServerValue.TIMESTAMP);
        ref.push().setValue(msg).addOnSuccessListener(v -> input.setText(""))
            .addOnFailureListener(e -> Toast.makeText(requireContext(),e.getMessage(),Toast.LENGTH_LONG).show());
    }

    @Override public void onDestroyView() {
        if (ref != null && listener != null) ref.orderByChild("timestamp").removeEventListener(listener);
        super.onDestroyView();
    }

    static class ChatMessage {
        String senderId, text; long timestamp;
        ChatMessage(String s, String t, long time) { senderId=s; text=t; timestamp=time; }
    }
    static class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.Holder> {
        List<ChatMessage> items = new ArrayList<>(); String currentUid;
        ChatAdapter(String uid) { currentUid=uid; }
        void setItems(List<ChatMessage> data) { items.clear(); items.addAll(data); notifyDataSetChanged(); }
        @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup p, int t) {
            TextView text = new TextView(p.getContext()); text.setTextSize(15); text.setPadding(16,12,16,12);
            return new Holder(text);
        }
        @Override public void onBindViewHolder(@NonNull Holder h, int position) {
            ChatMessage m=items.get(position); boolean mine=currentUid != null && currentUid.equals(m.senderId);
            h.text.setText((mine ? "You: " : "Other: ") + (m.text == null ? "" : m.text));
            h.text.setBackgroundColor(mine ? 0xFFE4EAFE : 0xFFF0F0F0);
        }
        @Override public int getItemCount() { return items.size(); }
        static class Holder extends RecyclerView.ViewHolder {
            TextView text; Holder(View v) { super(v); text=(TextView)v; }
        }
    }
}
