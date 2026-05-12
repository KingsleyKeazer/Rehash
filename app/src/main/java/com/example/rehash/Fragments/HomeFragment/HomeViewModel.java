package com.example.rehash.Fragments.HomeFragment;

import android.app.Application;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.ViewModel;
import androidx.navigation.NavController;
import androidx.navigation.NavDirections;

import com.example.rehash.R;


public class HomeViewModel extends ViewModel {

    int[] images = {R.drawable.preview1,R.drawable.carousel_images_frogking,R.drawable.carousel_images_frogking2};

    public void NavigateToFragment(NavController navController, String processes){
        NavDirections action = HomeDirections.actionHomeFragmentToProcessesFragment().setProcessesAction(processes);
        navController.navigate(action);
    }
}