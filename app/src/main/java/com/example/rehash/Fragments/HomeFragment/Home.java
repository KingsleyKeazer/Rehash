package com.example.rehash.Fragments.HomeFragment;

import static android.view.View.VISIBLE;

import androidx.cardview.widget.CardView;
import androidx.lifecycle.ViewModelProvider;

import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavDirections;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.rehash.Fragments.HomeFragment.HomeRecyclerView.HomeHistoryObject;
import com.example.rehash.Fragments.HomeFragment.HomeRecyclerView.HomeHistoryRecyclerViewAdapter;
import com.example.rehash.Fragments.HomeFragment.HomeRecyclerView.HomeHistorySelectListener;
import com.example.rehash.Methods.RehashInstanceDatabase;
import com.example.rehash.Methods.RehashInstanceObject;
import com.example.rehash.R;
import com.example.rehash.databinding.FragmentHomeBinding;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.jama.carouselview.enums.OffsetType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Home extends Fragment implements HomeHistorySelectListener {

    private HomeViewModel mViewModel;
    public static Home newInstance() {
        return new Home();
    }
    private FragmentHomeBinding binding;
    LinearLayoutManager linearLayoutManager;
    HomeHistoryRecyclerViewAdapter homeHistoryRecyclerViewAdapter;
    NavController navController;

    private RehashInstanceDatabase database;
    private BottomNavigationView menu;
    private List<RehashInstanceObject> RehashInstances = new ArrayList<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding =FragmentHomeBinding.inflate(inflater, container, false);
        View v = binding.getRoot();
        return v;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }

    @Override
    public void onViewCreated(@NonNull View view,@Nullable Bundle savedInstanceState){
        super.onViewCreated(view,savedInstanceState);

        mViewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        navController = Navigation.findNavController(view);
        database = new RehashInstanceDatabase(getContext());
        menu = requireActivity().findViewById(R.id.Menu);
        menu.setVisibility(VISIBLE);
        binding.homeFragmentDecodeButton.setOnClickListener(v -> {
            mViewModel.NavigateToFragment(navController,"decode_fragment");
        });
        binding.homeFragmentEncodeTxtButton.setOnClickListener(v -> {
            mViewModel.NavigateToFragment(navController,"encode_txt_fragment");
        });
        binding.homeFragmentEncodeImgButton.setOnClickListener(v -> {
            mViewModel.NavigateToFragment(navController,"encode_img_fragment");
        });
        displayValues();
        initRecyclerView(init());
        binding.FlashcardsCarouselView.setSize(mViewModel.images.length);
        binding.FlashcardsCarouselView.hideIndicator(false);
        binding.FlashcardsCarouselView.setResource(R.layout.home_carousel_view);
        binding.FlashcardsCarouselView.setAutoPlay(true);
        binding.FlashcardsCarouselView.setAutoPlayDelay(10000);
        binding.FlashcardsCarouselView.setCarouselOffset(OffsetType.CENTER);
        binding.FlashcardsCarouselView.setCarouselViewListener((view1, position) -> {
            ImageView CarouselIV = view1.findViewById(R.id.CarouselIV);
            CarouselIV.setImageResource(mViewModel.images[position]);
        });
        binding.FlashcardsCarouselView.show();
    }
    private void initRecyclerView(List<HomeHistoryObject> objs){
        linearLayoutManager = new LinearLayoutManager(getActivity(),LinearLayoutManager.HORIZONTAL,false);
        homeHistoryRecyclerViewAdapter = new HomeHistoryRecyclerViewAdapter(getActivity(),objs,this);
        binding.homeHistoryRecyclerView.setAdapter(homeHistoryRecyclerViewAdapter);
        binding.homeHistoryRecyclerView.setLayoutManager(linearLayoutManager);
    }
    public List<HomeHistoryObject> init(){
        List<HomeHistoryObject> list = new ArrayList<>();
        for (RehashInstanceObject Obj:RehashInstances) {
            int charPerPar = Math.divideExact(Obj.getCharCount(),Obj.getRehashChunks().size());
            list.add(new HomeHistoryObject(Obj.getOutputFile(),Obj.getRehashName(),Obj.getRehashType(),Obj.getRehashKey(),charPerPar,Obj.getRehashChunks().size()));
        }
        return list;
    }
    private void displayValues(){
        RehashInstances.clear();
        Cursor cursor = database.getAllRehashInstanceContent();
        if(cursor.getCount() == 0){
        }else {
            while (cursor.moveToNext()){
                Cursor cursorChunks = database.getAllRehashInstanceChunks(cursor.getString(6));
                List<String> chunks = new ArrayList<>();
                try {
                    if (cursorChunks.moveToNext()){
                        do {
                            chunks.add(cursorChunks.getString(0));
                        }while (cursorChunks.moveToNext());
                    }
                }finally {
                    if (cursorChunks!=null){
                        cursorChunks.close();
                    }
                }
                RehashInstances.add(new RehashInstanceObject(
                        cursor.getString(1),
                        cursor.getString(2),
                        LocalDateTime.parse(cursor.getString(3)),
                        Uri.parse(cursor.getString(4)),
                        Uri.parse(cursor.getString(5)),
                        cursor.getString(6),
                        cursor.getInt(7),
                        chunks
                ));
            }
        }
    }

    @Override
    public void InstanceClicked(String Rehashkey, int pos) {
        NavDirections action = HomeDirections.actionHomeFragmentToHistoryFragment().setRehashKey(Rehashkey);
        navController.navigate(action);
    }
}