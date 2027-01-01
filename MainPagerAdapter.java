package com.example.connectly;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class MainPagerAdapter extends FragmentStateAdapter {
    public MainPagerAdapter(@NonNull FragmentActivity a) { super(a); }
    @NonNull @Override public Fragment createFragment(int p) {
        switch (p) {
            case 0: return new HomeFragment();
            case 1: return new AddPostFragment();
            case 2: return new ChatFragment();
            default: return new ProfileFragment();
        }
    }
    @Override public int getItemCount() { return 4; }
}
