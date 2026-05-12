package com.example.rehash.Fragments.SplashFragment;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavDirections;
import androidx.navigation.Navigation;

import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;

import com.example.rehash.Fragments.HomeFragment.HomeDirections;
import com.example.rehash.R;
import com.example.rehash.databinding.FragmentSplashBinding;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class SplashFragment extends Fragment {
    private FragmentSplashBinding binding;
    private NavController navController;
    private BottomNavigationView menu;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
         binding = FragmentSplashBinding.inflate(inflater, container, false);
         View v = binding.getRoot();
         return v;
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        new Handler(Looper.getMainLooper()).postDelayed(()->{
            navController = Navigation.findNavController(view);
            NavDirections action = SplashFragmentDirections.actionSplashFragmentToHomeFragment();
            navController.navigate(action);
        },5000);
    }
}