package com.example.rehash.Fragments.HistoryFragment.HistoryDialog;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDialogFragment;
import androidx.recyclerview.widget.GridLayoutManager;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;


import java.util.ArrayList;
import java.util.List;

import com.example.rehash.Methods.RehashInstanceObject;
import com.example.rehash.R;
import com.example.rehash.databinding.HistoryDialogBinding;

public class HistoryDialog extends AppCompatDialogFragment implements DialogInterface.OnCancelListener,HistoryDialogSelectListener {
    private HistoryDialogBinding binding;
    private ClipboardManager clipboard;
    private String FileName,RehashKey,CharCount,FileType;
    private Uri DisplayImg;
    private GridLayoutManager gridLayoutManager;
    private HistoryDialogRecyclerViewAdapter historyDialogRecyclerViewAdapter;
    private List<HistoryDialogInstanceObject> RehashChunks;
    private RehashInstanceObject rehashInstanceObject;

    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = HistoryDialogBinding.inflate(inflater, container, false);
        View view = binding.getRoot();
        return view;
    }
    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        rehashInstanceObject = HistoryDialogArgs.fromBundle(getArguments()).getRehashObjectValues();
        FileName = "Rehash/Output/"+rehashInstanceObject.getRehashName();
        FileType = rehashInstanceObject.getRehashType();
        DisplayImg = Uri.parse("content://media" + rehashInstanceObject.getOutputFile().toString());
        Log.d("DISPLAY", "initValues: "+rehashInstanceObject.getOutputFile());
        CharCount = String.valueOf(rehashInstanceObject.getCharCount());
        RehashKey = rehashInstanceObject.getRehashKey();
        RehashChunks = new ArrayList<>();
        for (String chunk:rehashInstanceObject.getRehashChunks()) {
            RehashChunks.add(new HistoryDialogInstanceObject(chunk));
        }
        clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
        initValues();
        initListeners();
    }

    @SuppressLint("SetTextI18n")
    private void initValues(){
        new Thread(()->{
            binding.historyDialogFileName.post(()->{binding.historyDialogFileName.setText(FileName);});
            if (FileType.equals("IMG")||FileType.equals("TXTIMG")){
                do {
                    try {
                        binding.historyDialogFileDisplay.post(()->{
                            binding.historyDialogFileDisplay.setScaleType(ImageView.ScaleType.FIT_CENTER);
                            binding.historyDialogFileDisplay.setImageURI(DisplayImg);
                            binding.historyDialogFileDisplay.setTag(DisplayImg);});
                        Log.d("DISPLAY", "initValues: "+DisplayImg);
                        Log.d("DISPLAY", "initValues: "+binding.historyDialogFileDisplay.getTag());
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }while (binding.historyDialogFileDisplay.getTag()!=DisplayImg);
            }else {
                binding.historyDialogFileDisplay.post(()->{
                    binding.historyDialogFileDisplay.setScaleType(ImageView.ScaleType.CENTER);
                    binding.historyDialogFileDisplay.setImageResource(R.drawable.document);
                });
            }
            Log.d("DISPLAY", "initValues: "+binding.historyDialogFileDisplay.getTag());
            binding.historyDialogRehashKey.post(()->{binding.historyDialogRehashKey.setText(RehashKey);});
            binding.HistoryDialogNumChar.post(()->{binding.HistoryDialogNumChar.setText(CharCount);});
            binding.HistoryDialogCharPerPar.post(()->{binding.HistoryDialogCharPerPar.setText(RehashChunks.size()+" : "+RehashChunks.get(0).getRehashChunks().length());});
            gridLayoutManager = new GridLayoutManager(getActivity(), 2,GridLayoutManager.HORIZONTAL,false);
            historyDialogRecyclerViewAdapter = new HistoryDialogRecyclerViewAdapter(getActivity(), this,RehashChunks);
            binding.historyDialogRehashRecyclerView.post(()->{
                binding.historyDialogRehashRecyclerView.setLayoutManager(gridLayoutManager);
                binding.historyDialogRehashRecyclerView.setAdapter(historyDialogRecyclerViewAdapter);
            });
        }).start();
    }
    private void initListeners(){
        binding.historyDialogExit.setOnClickListener(v->{
            dismiss();
        });
        binding.historyDialogRehashLayout.setOnClickListener(v->{
            ClipData clip = ClipData.newPlainText("RehashKey",binding.historyDialogRehashKey.getText());
            if (clipboard!=null){
                clipboard.setPrimaryClip(clip);
                Toast.makeText(getContext(), "Text copied to clipboard", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void InstanceClicked(String value, int position) {
        int label = position+1;
        ClipData clip = ClipData.newPlainText(String.valueOf(label),value);
        if (clipboard!=null){
            clipboard.setPrimaryClip(clip);
            Toast.makeText(getContext(), "Text copied to clipboard", Toast.LENGTH_SHORT).show();
        }
    }
}