package com.example.connectly;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (FirebaseAuth.getInstance().getCurrentUser() == null) { backToAuth(); return; }
        android.widget.LinearLayout root = new android.widget.LinearLayout(this);
        root.setOrientation(android.widget.LinearLayout.VERTICAL);
        TabLayout tabs = new TabLayout(this);
        ViewPager2 pager = new ViewPager2(this);
        root.addView(tabs, new android.widget.LinearLayout.LayoutParams(-1, -2));
        root.addView(pager, new android.widget.LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        pager.setAdapter(new MainPagerAdapter(this));
        new TabLayoutMediator(tabs, pager, (tab, pos) -> {
            String[] labels = {"Home", "Add Post", "Chat", "Profile"};
            tab.setText(labels[pos]);
        }).attach();
    }
    private void backToAuth() { startActivity(new Intent(this, AuthActivity.class)); finish(); }
}
