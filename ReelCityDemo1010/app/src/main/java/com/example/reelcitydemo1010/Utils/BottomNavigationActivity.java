package com.example.reelcitydemo1010.Utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import com.example.reelcitydemo1010.R;
import com.example.reelcitydemo1010.view.CityActivity;
import com.example.reelcitydemo1010.view.SceneActivity;
import com.example.reelcitydemo1010.view.MainActivity;
import com.example.reelcitydemo1010.view.MovieActivity;
import com.example.reelcitydemo1010.view.ProfileActivity;
import com.google.android.material.navigation.NavigationBarView;

public class BottomNavigationActivity extends AppCompatActivity {
    public void setupBottomNavigation(Context context, int selectedItemId) {
        NavigationBarView bottomNavigationView = findViewById(R.id.bottom_nav);
        bottomNavigationView.setSelectedItemId(selectedItemId); // ✅ 动态设置选中项

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            Intent intent;
            if (itemId == R.id.nav_home) {
                intent = new Intent(context, MainActivity.class);
            } else if (itemId == R.id.nav_movie) {
                intent = new Intent(context, MovieActivity.class);
            } else if (itemId == R.id.nav_city) {
                intent = CityActivity.createIntent(context);
            } else if (itemId == R.id.nav_scene) {
                intent = new Intent(context, SceneActivity.class);
            } else if (itemId == R.id.nav_profile) {
                intent = new Intent(context, ProfileActivity.class);
            } else {
                return false;
            }

            // 避免重复启动当前页面（可选优化）
            if (context instanceof Activity) {
                if (((Activity) context).getClass().getName().equals(intent.getComponent().getClassName())) {
                    return true; // 已是当前页，不跳转
                }
            }

            startActivity(intent);
            return true;
        });
    }
}
