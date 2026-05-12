package com.example.rehash.Fragments.ProcessesFragmentsNested.InitializerNested;

import static android.view.View.GONE;

import androidx.cardview.widget.CardView;
import androidx.lifecycle.ViewModelProvider;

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

import com.example.rehash.R;
import com.example.rehash.databinding.FragmentInitializerNestedBinding;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class InitializerNested extends Fragment {

    private FragmentInitializerNestedBinding binding;
    private InitializerNestedViewModel mViewModel;
    NavController navController;
    BottomNavigationView menu;

    public static InitializerNested newInstance() {
        return new InitializerNested();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentInitializerNestedBinding.inflate(inflater, container, false);
        View v = binding.getRoot();
        return v;
    }
    public void onViewCreated(@NonNull View view,@Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mViewModel = new ViewModelProvider(this).get(InitializerNestedViewModel.class);
        navController = Navigation.findNavController(view);

        binding.decodeInitButton.setOnClickListener(v -> setFragmentViewToFragment("decode_fragment"));
        binding.encodeTxtInitButton.setOnClickListener(v -> setFragmentViewToFragment("encode_txt_fragment"));
        binding.encodeImgInitButton.setOnClickListener(v -> setFragmentViewToFragment("encode_img_fragment"));
        menu = requireActivity().findViewById(R.id.Menu);
        menu.setVisibility(GONE);
    }
    public void setFragmentViewToFragment(String response){
        NavDirections action;
        switch (response){
            case "decode_fragment":
                action= com.example.rehash.Fragments.ProcessesFragmentsNested.InitializerNested.InitializerNestedDirections.actionInitializerNestedToDecodeNested();
                navController.navigate(action);
                menu.setVisibility(GONE);
                break;
            case "encode_txt_fragment":
                action = com.example.rehash.Fragments.ProcessesFragmentsNested.InitializerNested.InitializerNestedDirections.actionInitializerNestedToEncodeTxtNested();
                navController.navigate(action);
                menu.setVisibility(GONE);
                break;
            case "encode_img_fragment":
                action = com.example.rehash.Fragments.ProcessesFragmentsNested.InitializerNested.InitializerNestedDirections.actionInitializerNestedToEncodeImgNested();
                navController.navigate(action);
                menu.setVisibility(GONE);
                break;
            default:
                break;
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        menu.setVisibility(GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }

}