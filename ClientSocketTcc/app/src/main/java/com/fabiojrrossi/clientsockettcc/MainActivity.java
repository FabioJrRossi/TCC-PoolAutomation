package com.fabiojrrossi.clientsockettcc;

import android.os.Bundle;

import com.fabiojrrossi.clientsockettcc.data.remote.WebSocketClient;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.viewpager.widget.ViewPager;
import androidx.appcompat.app.AppCompatActivity;

import android.util.Log;
import android.view.View;

import com.fabiojrrossi.clientsockettcc.ui.main.SectionsPagerAdapter;
import com.fabiojrrossi.clientsockettcc.databinding.ActivityMainBinding;


public class MainActivity extends AppCompatActivity implements ViewPager.OnPageChangeListener {

    private ActivityMainBinding binding;
    SectionsPagerAdapter mAdapterViewPager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SectionsPagerAdapter sectionsPagerAdapter = new SectionsPagerAdapter(this, getSupportFragmentManager());
        ViewPager viewPager = binding.viewPager;
        viewPager.setAdapter(sectionsPagerAdapter);
        TabLayout tabs = binding.tabs;
        tabs.setupWithViewPager(viewPager);
        viewPager.setCurrentItem(3);
    }

    @Override
    public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

    }

    @Override
    public void onPageSelected(int position) {
        Fragment fragment = mAdapterViewPager.getItem(position);;
        if (fragment != null) {
            fragment.onResume();
        }

    }

    @Override
    public void onPageScrollStateChanged(int state) {

    }

}