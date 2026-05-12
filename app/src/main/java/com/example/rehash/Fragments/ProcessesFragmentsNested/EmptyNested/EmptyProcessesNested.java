package com.example.rehash.Fragments.ProcessesFragmentsNested.EmptyNested;

import static android.view.View.VISIBLE;

import androidx.lifecycle.ViewModelProvider;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavDirections;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import com.example.rehash.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class EmptyProcessesNested extends Fragment {

    Button initializerButton;
    NavController navController;
    private EmptyProcessesNestedViewModel mViewModel;
    private SharedPreferences preferences;

    public static EmptyProcessesNested newInstance() {
        return new EmptyProcessesNested();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_empty_processes_nested, container, false);
    }

    @Override
    public void onStop() {
        super.onStop();
        preferences.edit().putString("LastFragment","none").apply();
    }

    @Override
    public void onViewCreated(@NonNull View view,@Nullable Bundle savedInstanceState){
        super.onViewCreated(view,savedInstanceState);
        mViewModel = new ViewModelProvider(this).get(EmptyProcessesNestedViewModel.class);
        initializerButton = view.findViewById(R.id.empty_processes_initializer_button);
        navController = Navigation.findNavController(view);
        BottomNavigationView menu = requireActivity().findViewById(R.id.Menu);
        preferences = requireActivity().getSharedPreferences("ProcessesFrag", Context.MODE_PRIVATE);
        menu.setVisibility(VISIBLE);
        initializerButton.setOnClickListener(v -> {
            NavDirections action= com.example.rehash.Fragments.ProcessesFragmentsNested.EmptyNested.EmptyProcessesNestedDirections.actionEmptyProcessesNestedToInitializerNested();
            navController.navigate(action);
        });
    }


}