package com.example.rehash.Fragments.ProcessesFragmentsNested.DecodeNested;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavDirections;
import androidx.navigation.fragment.NavHostFragment;

import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.transition.TransitionManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.rehash.Fragments.ProcessesFragment.ProcessesDirections;
import com.example.rehash.Methods.RehashInstanceDatabase;
import com.example.rehash.Methods.RehashInstanceObject;
import com.example.rehash.R;
import com.example.rehash.databinding.FragmentDecodeNestedBinding;
import com.jama.carouselview.CarouselView;
import com.jama.carouselview.enums.OffsetType;
import com.tapadoo.alerter.Alerter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class DecodeNested extends Fragment{
    private FragmentDecodeNestedBinding binding;
    private DecodeNestedViewModel mViewModel;
    private ConcurrentHashMap<Character,Integer> staticDecodingScheme;
    private ConcurrentHashMap<Character,Integer> shiftedDecodingScheme;
    private RehashInstanceDatabase rehashInstanceDatabase;
    private String RehashKey;
    private String RehashFileName;
    private String RehashFileRandomizer;
    private String RehashFileType;
    private int RehashCharNum;
    private int RehashNumPar;
    private int RehashNumPerPar;
    private int RehashShift;
    private String[] TextContent;
    private boolean clickedOnce = false;
    private boolean isDropdownVisible;
    private SharedPreferences preferences, fragPreferences;
    private final static String TAG = "DecodeNested";
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDecodeNestedBinding.inflate(inflater, container, false);
        View v = binding.getRoot();
        return v;
    }

    @Override
    public void onStop() {
        super.onStop();
        fragPreferences.edit().putString("LastFragment","decode").apply();
        preferences.edit().putString("rehash_key",RehashKey).apply();
        preferences.edit().putString("rehash_file_name", RehashFileName).apply();
        preferences.edit().putString("rehash_file_randomizer", RehashFileRandomizer).apply();
        preferences.edit().putString("rehash_file_type",RehashFileType).apply();
        preferences.edit().putInt("rehash_char_num",RehashCharNum).apply();
        preferences.edit().putInt("rehash_num_par",RehashNumPar).apply();
        preferences.edit().putInt("rehash_num_per_par",RehashNumPerPar).apply();
        preferences.edit().putInt("rehash_shift",RehashShift).apply();
        preferences.edit().putString("text_content", Arrays.toString(TextContent)).apply();
        preferences.edit().putBoolean("clicked_once",clickedOnce).apply();
        preferences.edit().putBoolean("is_dropdown",isDropdownVisible).apply();
    }

    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mViewModel = new ViewModelProvider(this).get(DecodeNestedViewModel.class);
        preferences = requireActivity().getSharedPreferences("decodeVars", Context.MODE_PRIVATE);
        fragPreferences = requireActivity().getSharedPreferences("ProcessesFrag", Context.MODE_PRIVATE);
        rehashInstanceDatabase = new RehashInstanceDatabase(getContext());
        isDropdownVisible = false;
        binding.decodeNestedGenFIleButton.setClickable(false);
        binding.decodeNestedGenFIleButton.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(getContext(),R.color.darkGray)));
        initAnimVals();
        if (preferences.getString("rehash_key",null)!=null){
            clickedOnce = preferences.getBoolean("clicked_once",false);
            RehashKey = preferences.getString("rehash_key","none");
            String TempRehashKey = RehashKey.replaceAll("\\s", "");
            TempRehashKey = new String(Base64.getDecoder().decode(TempRehashKey));
            binding.decodeNestedRehashKeyTV.setText(RehashKey);
            isDropdownVisible = preferences.getBoolean("is_dropdown",false);
            if (!isDropdownVisible){
                binding.decodeNestedDropdown.performClick();
            }
            if (!initRehashChunks(TempRehashKey)){
                Log.d("text", "initListeners: "+ Objects.requireNonNull(binding.decodeNestedRehashKeyTV.getText()));
                binding.decodeNestedRehashTVLayout.setError("Rehash Syntax Error");
            }
            if (clickedOnce){binding.decodeNestedRehashKeyButton.setImageResource(R.drawable.trash_svg);}
            if (binding.decodeInstanceListView.getChildCount()<=0){
                return;
            }
            int count = 0;
            String tempString = preferences.getString("text_content",null);
            tempString = Objects.requireNonNull(tempString).substring(1, tempString.length() - 1);
            TextContent = tempString.split(",");
            for (String chunkText:TextContent) {
                Log.d("texted", "onViewCreated: "+chunkText);
                chunkText = chunkText.replaceAll("\\s", "");
                Log.d("texted", "onViewCreated: "+chunkText);
                Log.d("texted", "onViewCreated: "+TextContent.length);
                TextView TB = binding.decodeInstanceListView.getChildAt(count).findViewById(R.id.decodeNestedInstanceTextBox);
                TB.setText(chunkText);
                count++;
            }
        }
        initListeners();
        initCardView(binding.decodeNestedCarouselView);
    }
    private void initAnimVals(){
        binding.decodeNestedDetailsLayout.setVisibility(GONE);
        binding.decodeNestedDetailsLayout.setScaleY(0F);
        binding.decodeNestedDetailsLayout.setPivotY(0);
    }
    private void initListeners(){
        binding.decodeNestedDropdown.setOnClickListener(v->{
            isDropdownVisible = !isDropdownVisible;
            Log.d("visible", "initListeners: "+isDropdownVisible);
            if (!isDropdownVisible){
                binding.decodeNestedDropdown.setImageResource(R.drawable.arrow_down_svg);
                binding.decodeNestedDetailsLayout.animate().scaleY(0F).setDuration(100).start();
                binding.decodeNestedDetailsLayout.setVisibility(GONE);
            }else {
                binding.decodeNestedDropdown.setImageResource(R.drawable.arrow_up_svg);
                binding.decodeNestedDetailsLayout.animate().scaleY(1F).setDuration(100).start();
                binding.decodeNestedDetailsLayout.setVisibility(VISIBLE);
            }
        });
        binding.decodeNestedRehashKeyTV.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                binding.decodeNestedRehashTVLayout.setError(null);
            }
        });
        binding.decodeNestedGenFIleButton.setOnClickListener(v->{
            try {
                GenerateFile(TextContent);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        binding.decodeNestedRehashKeyButton.setOnClickListener(v->{
            if (!clickedOnce){
                try {
                    RehashKey = Objects.requireNonNull(binding.decodeNestedRehashKeyTV.getText()).toString();
                    String TempRehashKey = RehashKey.replaceAll("\\s", "");
                    TempRehashKey = new String(Base64.getDecoder().decode(TempRehashKey));
                    Log.d(TAG, "initListeners: "+TempRehashKey);
                    if (!initRehashChunks(TempRehashKey)){
                        Log.d("text", "initListeners: "+binding.decodeNestedRehashKeyTV.getText().toString());
                        binding.decodeNestedRehashTVLayout.setError("Rehash Syntax Error");
                        RehashKey = null;
                        return;
                    }else {
                        clickedOnce = true;
                        binding.decodeNestedDropdown.performClick();
                        binding.decodeNestedRehashKeyButton.setImageResource(R.drawable.trash_svg);
                    }
                }catch (Exception e){
                    Alerter.create(getActivity())
                            .setTitle("Unparsable Rehash Key")
                            .setText("Input Proper Rehash Key")
                            .setDuration(2000)
                            .setBackgroundColorInt(Color.parseColor("#9d210e"))
                            .show();
                    binding.decodeNestedRehashTVLayout.setError("Unparsable Rehash Key");
                    RehashKey=null;
                    return;
                }
            }else {
                binding.decodeNestedRehashKeyTV.setText("");
                binding.decodeNestedRehashFileType.setText("File Type:");
                binding.decodeNestedRehashFileName.setText("File Name");
                binding.decodeNestedRehashCharNum.setText("Num of Chars");
                binding.decodeNestedRehashNumPerPar.setText("Char-per-Par");
                binding.decodeNestedRehashNumPar.setText("Num of Pars");
                binding.decodeInstanceListView.removeAllViews();
                binding.decodeNestedRehashKeyButton.setImageResource(R.drawable.baseline_check_24);
                binding.decodeNestedGenFIleButton.setClickable(false);
                binding.decodeNestedGenFIleButton.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(getContext(),R.color.darkGray)));
                RehashKey = null;
                RehashFileName = null;
                RehashFileType = null;
                RehashCharNum = 0;
                RehashNumPar = 0;
                RehashNumPerPar = 0;
                RehashShift = 0;
                TextContent = null;
                preferences.edit().clear().apply();
                clickedOnce=false;
            }
        });
    }
    @SuppressLint("DefaultLocale")
    private boolean initRehashChunks(String rehashKey){
        try {
            String[] rehashKeyContent = rehashKey.split("\\$");
            Log.d("Content", "initRehashChunks: "+Arrays.toString(rehashKeyContent));

            staticDecodingScheme = GenerateDecodingHashMap();
            RehashShift = Integer.parseInt(rehashKeyContent[4]);
            Log.d("Content", "initRehashChunks: "+rehashKeyContent[4]+" "+RehashShift);
            shiftedDecodingScheme = GenerateDecodingRehashHashMap(RehashShift);

            RehashFileName = rehashKeyContent[0];
            RehashFileRandomizer = rehashKeyContent[1];
            RehashFileType = rehashKeyContent[2];
            RehashCharNum = Integer.parseInt(rehashKeyContent[3]);
            RehashNumPar = shiftedDecodingScheme.get(rehashKeyContent[5].charAt(0));
            RehashNumPerPar = Math.divideExact(Integer.decode(rehashKeyContent[3]),shiftedDecodingScheme.get(rehashKeyContent[5].charAt(0)));
            binding.decodeNestedRehashFileName.setText(String.format("File Name: %s", RehashFileName));
            binding.decodeNestedRehashFileType.setText(String.format("File Type: %s",RehashFileType));
            binding.decodeNestedRehashCharNum.setText(String.format("Num of Chars: %s",RehashCharNum));
            binding.decodeNestedRehashNumPar.setText(String.format("Num of Pars: %d",RehashNumPar));
            binding.decodeNestedRehashNumPerPar.setText(String.format("Chars-per-Pars: %d",RehashNumPerPar));
            GenerateInstances(RehashNumPar,binding.decodeInstanceListView);
        }catch (Exception e){
            Log.d("Error", "initRehashChunks: "+e);
            return false;
        }
        return true;
    }
    private ConcurrentHashMap<Character, Integer> GenerateDecodingHashMap() {
        String decodingCharMap = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyzÀÁÂÃÄÅÆÇÈÉÊËÌÍÎÏÐÑÒÓÔÕÖØÙÚÛÜÝÞßàáâãäåæçèéêëìíîïðñòóôõöøùúûüýþÿĀāĂăĄąĆćĈĉĊċČčĎďĐđĒēĔĕĖėĘęĚěĜĝĞğĠġĢģĤĥĦħĨĩĪīĬĭĮįİıĲĳĴĵĶķĸĹĺĻļĽľĿŀŁłŃńŅņŇňŉŊŋŌōŎŏŐőŒœŔŕŖŗŘřŚśŜŝŞşŠšŢţŤťŦŧŨũŪūŬŭŮůŰűŲųŴŵŶŷŸŹźŻżŽžſƀƁƂƃƄƆƇƈƉƊƋƌƍƎ";
        ConcurrentHashMap<Character, Integer> HashMap = new ConcurrentHashMap<>();
        int byteDesignationInt = -128;
        for (int i = 0; i < decodingCharMap.length(); i++) {
            char curChar = decodingCharMap.charAt(i);
            HashMap.put(curChar, byteDesignationInt);
            byteDesignationInt++;
        }
        return HashMap;
    }
    public ConcurrentHashMap<Integer, Character> GenerateEncodingRehashHashMap(int shift) {
        String EncodingCharMap = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyzÀÁÂÃÄÅÆÇÈÉÊËÌÍÎÏÐÑÒÓÔÕÖØÙÚÛÜÝÞßàáâãäåæçèéêëìíîïðñòóôõöøùúûüýþÿĀāĂăĄąĆćĈĉĊċČčĎďĐđĒēĔĕĖėĘęĚěĜĝĞğĠġĢģĤĥĦħĨĩĪīĬĭĮįİıĲĳĴĵĶķĸĹĺĻļĽľĿŀŁłŃńŅņŇňŉŊŋŌōŎŏŐőŒœŔŕŖŗŘřŚśŜŝŞşŠšŢţŤťŦŧŨũŪūŬŭŮůŰűŲųŴŵŶŷŸŹźŻżŽžſƀƁƂƃƄƆƇƈƉƊƋƌƍƎ";
        for (int i = 0; i <= shift; i++) {
            List<Character> chars = EncodingCharMap.chars().mapToObj(c->(char) c).collect(Collectors.toList());
            StringBuilder builder = new StringBuilder();
            for (Character c:chars) {
                builder.append(c);
            }
            char lastChar = builder.charAt(builder.length()-1);
            builder.deleteCharAt(builder.length()-1);
            builder.insert(0,lastChar);
            EncodingCharMap = builder.toString();
        }
        Log.d("Chars", "GenerateRehashHashMap: "+EncodingCharMap.length());
        ConcurrentHashMap<Integer, Character> HashMap = new ConcurrentHashMap<>();
        int byteDesignationInt = -128;
        for (int i = 0; i < EncodingCharMap.length(); i++) {
            char curChar = EncodingCharMap.charAt(i);
            HashMap.put(byteDesignationInt, curChar);
            byteDesignationInt++;
        }
        return HashMap;
    }
    public ConcurrentHashMap<Character, Integer> GenerateDecodingRehashHashMap(int shift) {
        String decodingCharMap = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyzÀÁÂÃÄÅÆÇÈÉÊËÌÍÎÏÐÑÒÓÔÕÖØÙÚÛÜÝÞßàáâãäåæçèéêëìíîïðñòóôõöøùúûüýþÿĀāĂăĄąĆćĈĉĊċČčĎďĐđĒēĔĕĖėĘęĚěĜĝĞğĠġĢģĤĥĦħĨĩĪīĬĭĮįİıĲĳĴĵĶķĸĹĺĻļĽľĿŀŁłŃńŅņŇňŉŊŋŌōŎŏŐőŒœŔŕŖŗŘřŚśŜŝŞşŠšŢţŤťŦŧŨũŪūŬŭŮůŰűŲųŴŵŶŷŸŹźŻżŽžſƀƁƂƃƄƆƇƈƉƊƋƌƍƎ";
        for (int i = 0; i <= shift; i++) {
            List<Character> chars = decodingCharMap.chars().mapToObj(c->(char) c).collect(Collectors.toList());
            StringBuilder builder = new StringBuilder();
            for (Character c:chars) {
                builder.append(c);
            }
            char lastChar = builder.charAt(builder.length()-1);
            builder.deleteCharAt(builder.length()-1);
            builder.insert(0,lastChar);
            decodingCharMap = builder.toString();
        }
        Log.d("Chars", "GenerateRehashHashMap: "+decodingCharMap.length());
        ConcurrentHashMap<Character, Integer> HashMap = new ConcurrentHashMap<>();
        int byteDesignationInt = -128;
        for (int i = 0; i < decodingCharMap.length(); i++) {
            char curChar = decodingCharMap.charAt(i);
            HashMap.put(curChar, byteDesignationInt);
            byteDesignationInt++;
        }
        return HashMap;
    }
    private void GenerateFile(String[] textContent) throws IOException {
        if (textContent==null){
            Alerter.create(getActivity())
                    .setTitle("No Rehash Key")
                    .setText("Input Rehash Key in the Following Textbox")
                    .setDuration(2000)
                    .setBackgroundColorInt(Color.parseColor("#9d210e"))
                    .show();
            return;
        }
        String[] organizedChunks = new String[textContent.length];

        for (int i = 0; i < textContent.length; i++) {
            try {
                String text = textContent[i];
                text = text.replaceAll("\\s", "");
                StringBuilder builder = new StringBuilder(text);
                Log.d("text", "GenerateFile: "+text);
                char firstChar = builder.charAt(0);
                char lastChar = builder.charAt(builder.length()-1);
                builder.deleteCharAt(builder.length()-1);
                builder.deleteCharAt(0);
                text = builder.toString();
                Log.d("First and last", "GenerateFile: "+firstChar+" "+lastChar);
                if (shiftedDecodingScheme.get(firstChar)==0){
                    organizedChunks[0] = text;
                }else {
                    organizedChunks[shiftedDecodingScheme.get(firstChar)/2] = text;
                }
                Log.d("Array", "GenerateFile: "+shiftedDecodingScheme.get(firstChar)/2+" "+text);
            }catch (Exception e){
                Alerter.create(getActivity())
                        .setTitle("Rehash Chunk Input Error")
                        .setText(String.format("Check Rehash Chunk Number %d For Error",i+1))
                        .setDuration(2000)
                        .setBackgroundColorInt(Color.parseColor("#9d210e"))
                        .show();
                return;
            }
        }
        StringBuilder builder = new StringBuilder();
        for (String chunk:organizedChunks) {
            builder.append(chunk);
        }
        ArrayList<String> RehashChunks = returnRehashChunkOrder(organizedChunks,RehashShift);
        byte[] Bytes = DecodeCompression(builder.toString());
        Uri DisplayUri = generateUri(Bytes);
        String TempRehashKey = RehashKey.replaceAll("\\s", "");
        TempRehashKey = new String(Base64.getDecoder().decode(TempRehashKey));
        TempRehashKey = reParseRehashKey(TempRehashKey,RehashShift);
        RehashInstanceObject RehashPackage = new RehashInstanceObject(RehashFileName,RehashFileType, LocalDateTime.now(),null,DisplayUri,TempRehashKey,RehashCharNum,RehashChunks);
        rehashInstanceDatabase.addNewRehashInstance(RehashPackage);
        NavHostFragment navHostFragment = (NavHostFragment) requireActivity().getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        NavController navControllerMain = Objects.requireNonNull(navHostFragment).getNavController();
        NavDirections action = ProcessesDirections.actionProcessesFragmentToHistoryFragment().setRehashKey(TempRehashKey);
        navControllerMain.navigate(action);
    }
    private String reParseRehashKey(String rehashKey, int shift){
        Log.d(TAG, "reParseRehashKey: "+rehashKey);
        ConcurrentHashMap<Integer,Character> Hashmap = GenerateEncodingRehashHashMap(shift);
        String[] rehashKeyContent = rehashKey.split("\\$");
        for (String content:rehashKeyContent) {
            content.replaceAll("\\s", "");
        }
        rehashKeyContent[1] = String.valueOf(Hashmap.get(genRandomizer()));
        StringBuilder builder = new StringBuilder();
        int count = 0;
        for (String content:rehashKeyContent){
            builder.append(content);
            if (count==rehashKeyContent.length){
                break;
            }else {
                builder.append("$");
            }
            count++;
        }

        String TempRehashKey = builder.toString().replaceAll("\\s", "");
        String EncodedRehashKey = android.util.Base64.encodeToString(TempRehashKey.getBytes(), android.util.Base64.DEFAULT);
        return EncodedRehashKey;
    }
    private int genRandomizer(){
        Random random = new Random();
        int min = -128;
        int max = 127;
        return random.nextInt(max - min + 1) + min;
    }
    private ArrayList<String> returnRehashChunkOrder(String[] chunks, int shift) {
        ConcurrentHashMap<Integer,Character> Hashmap = GenerateEncodingRehashHashMap(shift);
        ArrayList<String> finalChunks = new ArrayList<>();
        int count = 1;
        for (String chunk:chunks) {
            chunk = Hashmap.get(count++)+chunk;
            chunk = chunk+Hashmap.get(count++);
            finalChunks.add(chunk);
        }
        return finalChunks;
    }
    public Uri generateUri(byte[] bytes) throws IOException {
        ContentValues cv = new ContentValues();
        cv.put(MediaStore.Images.Media.DISPLAY_NAME,"file");
        cv.put(MediaStore.Images.Media.MIME_TYPE,"image/jpeg");
        cv.put(MediaStore.Images.Media.RELATIVE_PATH,"Pictures/Rehash/Output");
        Uri OutputUri = requireContext().getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,cv);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        Log.d("GENFILE", "generateFile: URI NOT NULL, CONTINUE");
        try (OutputStream output = getContext().getContentResolver().openOutputStream(Objects.requireNonNull(OutputUri))){
            if (output!=null){
                output.write(bytes);
                output.flush();
                return OutputUri;
            }
        }
        Log.d("GENFILE", "generateFile: NULL ERROR");
        return null;
    }
    private byte[] DecodeCompression(String string) {
        ConcurrentHashMap<Character, Integer> DecodingCharMap = GenerateDecodingHashMap();
        ByteArrayOutputStream byteOutStream = new ByteArrayOutputStream();
        for (int i = 0; i < string.length(); i++) {
            byteOutStream.write(DecodingCharMap.get(string.charAt(i)));
        }
        byte[] DecodedByteArray = byteOutStream.toByteArray();
        System.out.println(Arrays.toString(DecodedByteArray));
        System.out.println(DecodedByteArray.length);
        return DecodedByteArray;
    }
    private void initCardView(CarouselView carouselView){
        carouselView.setSize(mViewModel.images.length);
        carouselView.hideIndicator(false);
        carouselView.setResource(R.layout.decode_nested_carousel_view);
        carouselView.setAutoPlay(true);
        carouselView.setAutoPlayDelay(10000);
        carouselView.setCarouselOffset(OffsetType.CENTER);
        carouselView.setCarouselViewListener((view1, position) -> {
            ImageView CarouselIV = view1.findViewById(R.id.decodeNestedCarouselIV);
            CarouselIV.setImageResource(mViewModel.images[position]);
        });
        carouselView.show();
    }
    public void GenerateInstances(int count, LinearLayout linearLayout){
        StringBuilder join = new StringBuilder();
        TextContent = new String[count];
        for (int i = 0; i < count; i++) {
            TextContent[i] = " ";
        }
        for (int i = 1; i <= count; i++) {
            int pos = i-1;
            View v = LayoutInflater.from(getActivity()).inflate(R.layout.decode_nested_recyclerview_instance,linearLayout,false);
            TextView decodeLVCount = v.findViewById(R.id.decodeNestedInstanceCount);
            TextView decodeLVStatus = v.findViewById(R.id.decodeNestedInstanceStatus);
            TextView decodeLVCounter = v.findViewById(R.id.decodeNestedInstanceCounter);
            EditText decodeLVTextBox = v.findViewById(R.id.decodeNestedInstanceTextBox);
            ConstraintLayout decodeLVDetails = v.findViewById(R.id.decodeNestedInstanceDetails);
            ConstraintLayout decodeLVLayout = v.findViewById(R.id.decodeNestedInstanceContainer);
            ImageButton decodeLVClear = v.findViewById(R.id.decodeNestedInstanceClearText);

            decodeLVCount.setText(i+"");
            decodeLVLayout.setOnClickListener(view->{
                if(decodeLVDetails.getVisibility()==View.GONE){
                    decodeLVDetails.setVisibility(VISIBLE);
                }else{
                    decodeLVDetails.setVisibility(View.GONE);
                }
            });
            decodeLVClear.setOnClickListener(view->{
                TextContent[pos] = "";
                decodeLVTextBox.setText("");
            });
            decodeLVTextBox.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                }
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    Log.d("POS", "onTextChanged: "+pos);
                    if (!decodeLVTextBox.getText().toString().isBlank()){
                        TextContent[pos] = decodeLVTextBox.getText().toString();
                        decodeLVCounter.setText(String.valueOf(decodeLVTextBox.getText().toString().length()));
                    }else {
                        TextContent[pos] = "";
                        decodeLVCounter.setText("0");
                    }
                    Log.d("conteny", "onTextChanged: "+TextContent[pos]);
                    String instanceContent = TextContent[pos];
                    for (String item:TextContent) {
                        join.append(item).append(",");
                    }
                    SetStatus(CheckDuplicates());
                    Log.d("array", join.toString());
                    Log.d("array", TextContent[pos]);
                    join.setLength(0);
                    if (CheckDuplicates().isEmpty()){
                        Log.d("DUplicates", "onTextChanged: "+ Arrays.toString(CheckDuplicates().toArray()));
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {
                }
            });
            linearLayout.addView(v);
        }
    }
    public void SetStatus(Set<Integer> duplicates){
        int num=0;
        int indexer = 0;
        for (String item:TextContent) {
            TextView status = binding.decodeInstanceListView.getChildAt(num).findViewById(R.id.decodeNestedInstanceStatus);
            ConstraintLayout layout = binding.decodeInstanceListView.getChildAt(num).findViewById(R.id.decodeNestedInstanceLayout);
            if (duplicates.contains(num)){
                status.setText("Duplicates");
                layout.setBackgroundResource(R.drawable.outline_drawable_4);
            }else if(item.equals(" ") || item.isBlank()){
                status.setText("Input Rehash Chunk");
                layout.setBackgroundResource(R.drawable.outline_drawable_7);
            }else {
                status.setText("Done");
                layout.setBackgroundResource(R.drawable.outline_drawable_5);
                indexer++;
            }
            num++;
        }
        if (indexer==num){
            binding.decodeNestedGenFIleButton.setClickable(true);
            binding.decodeNestedGenFIleButton.setBackgroundTintList(null);
        }
    }
    public Set<Integer> CheckDuplicates(){
        HashMap<String,Integer> filter = new HashMap<>();
        Set<Integer> duplicates = new HashSet<>();
        int num = 0;
        for (String text:TextContent) {
            if (!text.equals(" ")){
                Log.d("NUM", "CheckDuplicates: "+num);
                if (text.isBlank()){
                    break;
                }
                if (filter.containsKey(text)){

                    duplicates.add(num);
                    duplicates.add(Integer.valueOf(Objects.requireNonNull(filter.get(text)).toString()));
                    Log.d("Content", duplicates +" ; duplicates of -"+text);
                }
                filter.put(text,num);
            }
            num++;
        }
        return duplicates;
    }
}