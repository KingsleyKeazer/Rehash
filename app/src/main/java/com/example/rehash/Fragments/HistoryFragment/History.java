package com.example.rehash.Fragments.HistoryFragment;

import static android.database.sqlite.SQLiteDatabase.openOrCreateDatabase;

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
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.rehash.Fragments.HistoryFragment.HistoryRecyclerView.HistoryObject;
import com.example.rehash.Fragments.HistoryFragment.HistoryRecyclerView.HistoryRecyclerViewAdapter;
import com.example.rehash.Fragments.HistoryFragment.HistoryRecyclerView.HistorySelectListener;
import com.example.rehash.Methods.RehashInstanceObject;
import com.example.rehash.Methods.RehashInstanceDatabase;
import com.example.rehash.R;
import com.example.rehash.databinding.FragmentHistoryBinding;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class History extends Fragment implements HistorySelectListener {

    private HistoryViewModel mViewModel;
    private FragmentHistoryBinding binding;
    private NavController mainNavController;
    private RehashInstanceDatabase database;
    private String rehashKey;
    private List<RehashInstanceObject> RehashInstances = new ArrayList<>();
    private List<HistoryObject> HistoryInstance = new ArrayList<>();
    private LinearLayoutManager linearLayoutManager;
    private GridLayoutManager gridLayoutManager;
    private HistoryRecyclerViewAdapter historyRecyclerViewAdapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHistoryBinding.inflate(inflater, container, false);
        View view = binding.getRoot();
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mViewModel = new ViewModelProvider(this).get(HistoryViewModel.class);
        mainNavController = Navigation.findNavController(getActivity(),R.id.nav_host_fragment);
        rehashKey = HistoryArgs.fromBundle(getArguments()).getRehashKey();
        database = new RehashInstanceDatabase(getContext());
        binding.processesMainBackButton.setOnClickListener(v -> {
            mainNavController.navigateUp();
        });
        binding.historySetLayoutButton.setOnClickListener(v->{
            if (mViewModel.isList){
                binding.historySetLayoutButton.setImageResource(R.drawable.list_svg);
            }else {
                binding.historySetLayoutButton.setImageResource(R.drawable.grid_svg);
            }
            mViewModel.setList((mViewModel.isList) ? false : true);
            initRecylerView(initHistoryObjects(RehashInstances),mViewModel.isList,false);
        });
        binding.historyLayoutDirection.setOnClickListener(v->{
            List<HistoryObject> List = initHistoryObjects(RehashInstances);
            Collections.reverse(List);
            if (mViewModel.isReversed){
                initRecylerView(List,mViewModel.isList,false);
                binding.historyLayoutDirection.setText("Latest");
            }else {
                initRecylerView(initHistoryObjects(RehashInstances),mViewModel.isList,false);
                binding.historyLayoutDirection.setText("Oldest");
            }
            mViewModel.setReversed((mViewModel.isReversed) ? false : true);
        });
        Log.d("KEY", "onViewCreated: "+rehashKey);
        displayValues();
        initRecylerView(initHistoryObjects(RehashInstances), mViewModel.isList,false);
        Log.d("HISTORYIST", "onViewCreated: "+initHistoryObjects(RehashInstances).size());
        Log.d("REHASHLIST", "onViewCreated: "+RehashInstances.size());
        for (RehashInstanceObject obj:RehashInstances) {
            Log.d("VAL", "onViewCreated: "+obj.toString());
        }
        RehashInstanceObject rehashInstanceObject = null;
        if(!Objects.equals(rehashKey, "None")){
            rehashInstanceObject = getInstance(rehashKey);
        }
        if (rehashInstanceObject!=null){
            NavDirections action = HistoryDirections.actionHistoryFragmentToHistoryDialog(rehashInstanceObject);
            mainNavController.navigate(action);
        }
        binding.historyLayoutDirection.performClick();
    }
    private void initRecylerView(List<HistoryObject> instances,boolean layout,boolean isReversed){
        if (layout){
            linearLayoutManager = new LinearLayoutManager(getContext(),LinearLayoutManager.VERTICAL,isReversed);
            historyRecyclerViewAdapter = new HistoryRecyclerViewAdapter(getContext(),instances,this,true);
            binding.historyRecyclerview.setLayoutManager(linearLayoutManager);

            binding.historyRecyclerview.setAdapter(historyRecyclerViewAdapter);
        }else {
            gridLayoutManager = new GridLayoutManager(getContext(),2,GridLayoutManager.VERTICAL,isReversed);
            historyRecyclerViewAdapter = new HistoryRecyclerViewAdapter(getContext(),instances,this,false);
            binding.historyRecyclerview.setLayoutManager(gridLayoutManager);
            binding.historyRecyclerview.setAdapter(historyRecyclerViewAdapter);
            binding.historyRecyclerview.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        }
    }
    private List<HistoryObject> initHistoryObjects(List<RehashInstanceObject> rehashInstances){
        List<HistoryObject> historyInstances = new ArrayList<>();
        for (RehashInstanceObject instance:rehashInstances) {
            historyInstances.add(new HistoryObject(instance.getOutputFile(),
                    instance.getRehashTimestamp(),
                    instance.getRehashName(),
                    instance.getRehashType(),
                    instance.getRehashChunks().size()+" : "+instance.getRehashChunks().get(0).length(),
                    instance.getRehashKey()
            ));
        }
        return historyInstances;
    }
    private RehashInstanceObject getInstance(String rehashKey){
        Log.d("KEY", "getInstance: "+rehashKey);
        RehashInstanceObject rehashInstanceObject;
        if (!Objects.equals(rehashKey, "None")){
            Cursor cursor = database.getRehashInstanceWhere("rehash_Key",rehashKey);
            Cursor cursorChunks = database.getAllRehashInstanceChunks(rehashKey);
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
            if(cursor.getCount() == 0){
                Toast.makeText(getActivity(), "well Shit", Toast.LENGTH_SHORT).show();
            }else {
                cursor.moveToNext();
                rehashInstanceObject = new RehashInstanceObject(
                        cursor.getString(1),
                        cursor.getString(2),
                        LocalDateTime.parse(cursor.getString(3)),
                        Uri.parse(cursor.getString(4)),
                        Uri.parse(cursor.getString(5)),
                        cursor.getString(6),
                        cursor.getInt(7),
                        chunks);
                return rehashInstanceObject;
            }
        }
        return null;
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
    public void InstanceCicked(String RehashKey) {
        NavDirections action = HistoryDirections.actionHistoryFragmentToHistoryDialog(getInstance(RehashKey));
        mainNavController.navigate(action);
    }
}