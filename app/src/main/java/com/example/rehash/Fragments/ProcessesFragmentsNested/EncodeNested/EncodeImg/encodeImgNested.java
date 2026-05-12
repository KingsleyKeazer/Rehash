package com.example.rehash.Fragments.ProcessesFragmentsNested.EncodeNested.EncodeImg;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavDirections;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;

import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.Toast;

import com.example.rehash.Fragments.ProcessesFragment.ProcessesDirections;
import com.example.rehash.Methods.RehashInstanceObject;
import com.example.rehash.Methods.RehashInstanceDatabase;
import com.example.rehash.R;
import com.example.rehash.databinding.FragmentEncodeImgNestedBinding;
import com.tapadoo.alerter.Alerter;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class encodeImgNested extends Fragment {
    private static final String TAG = "encodeImg";
    private FragmentEncodeImgNestedBinding binding;
    private EncodeImgNestedViewModel mViewModel;
    String ImgName;
    long ImgSize;
    int ImgWidth,ImgHeight,RotationNum,CharCount,ChunkSize,Shift,ChunkSplitSize;
    ActivityResultLauncher<Intent> resultLauncher;
    Uri displayUri,staticReferenceUri,previousStaticReferenceUri;
    boolean isClicked,isUpdatedOnce,isHorizontalFlip,isVerticalFlip,isDisplaySwap;
    NavController navController;
    List<String> finalRehashChunks = null;
    RehashInstanceDatabase rehashInstanceDatabase;
    private SharedPreferences preferences;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEncodeImgNestedBinding.inflate(inflater, container, false);
        View v = binding.getRoot();
        return v;
    }
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mViewModel = new ViewModelProvider(this).get(EncodeImgNestedViewModel.class);
        navController = Navigation.findNavController(view);
        preferences = requireActivity().getSharedPreferences("ProcessesFrag", Context.MODE_PRIVATE);
        rehashInstanceDatabase = new RehashInstanceDatabase(getContext());
        isUpdatedOnce = false;
        isClicked = false;
        isDisplaySwap = false;
        Shift = 0;
        RotationNum = 0;

        inputButtonState(false,true,true);
        initResultLauncher();
        initSliderOnChangeListeners();
        initOnClickListeners(view);
        binding.encodeImg5kChunks.setChecked(true);
    }
    private void initSliderOnChangeListeners(){
        binding.encodeCompressionSlider.addOnChangeListener((slider, value, fromUser) -> {
            if (isClicked){
                binding.encodeImgDisplayStatus.setVisibility(VISIBLE);
                binding.encodeUpdateDisplayButton.setVisibility(VISIBLE);
            }
        });
        binding.encodeCompressionSlider.setValues(4F);
    }

    @Override
    public void onStop() {
        super.onStop();
        preferences.edit().putString("LastFragment","encodeImg").apply();
    }

    public void inputButtonState(boolean status, boolean display, boolean editLayout){
        binding.encodeImgFinishCrop.post(()->{binding.encodeImgFinishCrop.setClickable(display);});
        binding.encodeImgDisplay.post(()->{
            if(!display){
                binding.encodeImgDisplay.setForeground(new ColorDrawable(ContextCompat.getColor(getContext(),R.color.disabled)));
                binding.encodeImgCropView.setForeground(new ColorDrawable(ContextCompat.getColor(getContext(),R.color.disabled)));
            }else {
                binding.encodeImgDisplay.setForeground(new ColorDrawable(ContextCompat.getColor(getContext(),R.color.invis)));
                binding.encodeImgCropView.setForeground(new ColorDrawable(ContextCompat.getColor(getContext(),R.color.invis)));
            }
        });
        binding.encodeImgLoadingLayout.post(()->{
            if(!display){
                binding.encodeImgLoadingLayout.setVisibility(VISIBLE);
            }else {
                binding.encodeImgLoadingLayout.setVisibility(GONE);
            }
        });
        binding.encodeImgInputLayout.post(()->{
            if(!editLayout){
                binding.encodeImgInputLayout.setForeground(new ColorDrawable(ContextCompat.getColor(getContext(),R.color.disabled)));
            }else {
                binding.encodeImgInputLayout.setForeground(new ColorDrawable(ContextCompat.getColor(getContext(),R.color.invis)));
            }
        });
        binding.encodeImgName.post(()->{
           binding.encodeImgName.setEnabled(status);
        });
        binding.encodeUploadImgButton.post(()->{binding.encodeUploadImgButton.setClickable(editLayout);});
        binding.encodeImgCropButton.post(()->{binding.encodeImgCropButton.setClickable(status);});
        binding.encodeImgRotateButton.post(()->{binding.encodeImgRotateButton.setClickable(status);});
        binding.encodeImgFlipVer.post(()->{binding.encodeImgFlipVer.setClickable(status);});
        binding.encodeImgFlipHor.post(()->{binding.encodeImgFlipHor.setClickable(status);});
        binding.encodeImgCropButton.post(()->{binding.encodeImgCropButton.setClickable(status);});
        binding.encodeCompressionSlider.post(()->{binding.encodeCompressionSlider.setClickable(status);});
        binding.encodeImgEditLayout.post(()->{
            if(editLayout&&!status){
                binding.encodeImgEditLayout.setForeground(new ColorDrawable(ContextCompat.getColor(getContext(),R.color.disabled)));
                binding.encodeImgGenerateLayout.setForeground(new ColorDrawable(ContextCompat.getColor(getContext(),R.color.disabled)));
            }else {
                binding.encodeImgEditLayout.setForeground(new ColorDrawable(ContextCompat.getColor(getContext(),R.color.invis)));
                binding.encodeImgGenerateLayout.setForeground(new ColorDrawable(ContextCompat.getColor(getContext(),R.color.invis)));
            }
        });
    }
    private void initOnClickListeners(View view){
        binding.encodeImgChunkSize.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId != -1) {
                RadioButton radioButton = view.findViewById(checkedId);
                if (checkedId==R.id.encodeImg5kChunks){
                    ChunkSplitSize=5000;
                    Log.d(TAG, "initOnClickListeners: 5k");
                    if (staticReferenceUri!=null){
                        binding.encodeUpdateDisplayButton.performClick();
                    }
                }else {
                    ChunkSplitSize=10000;
                    Log.d(TAG, "initOnClickListeners: 10k");
                    if (staticReferenceUri!=null){
                        binding.encodeUpdateDisplayButton.performClick();
                    }
                }
            }
        });
        binding.encodeImgName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                ImgName = binding.encodeImgName.getText().toString();
            }
        });
        binding.encodeImgGenChunksButton.setOnClickListener(v->{
            if (staticReferenceUri==null){
                Alerter.create(getActivity())
                        .setTitle("No Inputs")
                        .setText("Set Converstion Matrix")
                        .setDuration(2000)
                        .setBackgroundColorInt(Color.parseColor("#9d210e"))
                        .show();
                return;
            }
            binding.encodeImgLoadingLayout.setVisibility(VISIBLE);
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try {
                    if (ChunkSize > 128) {
                        Toast.makeText(getContext(), "File Too Large and IMPRACTICAL to send", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    displayUri = generateFile(displayUri);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                RehashInstanceObject rehashInstance = new RehashInstanceObject(ImgName,"IMG",LocalDateTime.now(),staticReferenceUri,displayUri,generateRehashKey(ImgName,"IMG",ImgSize,ChunkSize,Shift),CharCount,finalRehashChunks);
                Log.d("REHASH INSTANCE",String.valueOf(rehashInstance.getRehashName()));
                Log.d("REHASH INSTANCE",String.valueOf(rehashInstance.getRehashType()));
                Log.d("REHASH INSTANCE",String.valueOf(rehashInstance.getRehashTimestamp()));
                Log.d("REHASH INSTANCE",String.valueOf(rehashInstance.getOriginalFile()));
                Log.d("REHASH INSTANCE",String.valueOf(rehashInstance.getOutputFile()));
                Log.d("REHASH INSTANCE",String.valueOf(rehashInstance.getRehashKey()));
                Log.d("REHASH INSTANCE",String.valueOf(rehashInstance.getCharCount()));
                for (String chunk:rehashInstance.getRehashChunks()) {
                    Log.d("REHASH INSTANCE", chunk.substring(0, Math.min(chunk.length(), 10)));
                }
                rehashInstanceDatabase.addNewRehashInstance(rehashInstance);
                NavHostFragment navHostFragment = (NavHostFragment) getActivity().getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
                NavController navControllerMain = navHostFragment.getNavController();
                NavDirections action = ProcessesDirections.actionProcessesFragmentToHistoryFragment().setRehashKey(rehashInstance.getRehashKey());
                navControllerMain.navigate(action);
                binding.encodeImgLoadingLayout.setVisibility(GONE);
                }, 2000);

        });
        binding.encodeImgSwitchDisplay.setOnClickListener(v->{
            inputButtonState(false,false,false);
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if(staticReferenceUri==null){
                    Toast.makeText(getContext(),"Upload Image First",Toast.LENGTH_SHORT).show();
                }
                if (isDisplaySwap){
                    isDisplaySwap = false;
                }else {
                    isDisplaySwap = true;
                }
                binding.encodeImgDisplay.post(()->{
                    if(isDisplaySwap){
                        while (binding.encodeImgDisplay.getTag()!=staticReferenceUri.toString()) {
                            Log.d("DISPLAY SWITCH", "initOnClickListeners: Switching to static");
                            binding.encodeImgDisplay.setImageURI(staticReferenceUri);
                            binding.encodeImgDisplay.setTag(staticReferenceUri.toString());
                            getImgMetaData(staticReferenceUri);
                            binding.encodeImgDisplayStatus.setVisibility(VISIBLE);
                            binding.encodeImgDisplayStatusText.setText("Original Img");
                        }
                        inputButtonState(false,true,false);
                    }else{
                        while (binding.encodeImgDisplay.getTag()!=displayUri.toString()){
                            Log.d("DISPLAY SWITCH", "initOnClickListeners: Switching to display");
                            binding.encodeImgDisplay.setImageURI(displayUri);
                            binding.encodeImgDisplay.setTag(displayUri.toString());
                            getImgMetaData(displayUri);

                            binding.encodeImgDisplayStatus.setVisibility(GONE);
                            binding.encodeImgDisplayStatusText.setText("New Update Instance");
                        }
                        inputButtonState(true,true,true);
                    }
                });
            }, 100);
        });
        binding.encodeUploadImgButton.setOnClickListener(v->{
            new Thread(()->{
                inputButtonState(false,false,false);
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.setType("image/*");
                resultLauncher.launch(intent);
                Shift = new Random().nextInt(256 - 1 + 1) + 1;
                while (staticReferenceUri==null){try {Thread.sleep(500);} catch (InterruptedException e) {throw new RuntimeException(e);}}
                while (staticReferenceUri==previousStaticReferenceUri){try {Thread.sleep(500);} catch (InterruptedException e) {throw new RuntimeException(e);}}
                if (binding.encodeImgDisplay.getTag()!=staticReferenceUri.toString()){
                    binding.encodeImgDisplay.post(()->{
                        binding.encodeImgDisplay.setImageURI(staticReferenceUri);
                        binding.encodeImgDisplay.setTag(staticReferenceUri);
                    });
                    GetRehashChunks(staticReferenceUri,ChunkSplitSize);
                }
                try (Cursor cursor = getContext().getContentResolver().query(staticReferenceUri, null, null, null, null)) {
                    if (cursor != null && cursor.moveToFirst()) {
                        int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                        if (nameIndex != -1) {
                            ImgName = cursor.getString(nameIndex);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                while (!binding.encodeImgName.getText().toString().equals(ImgName)){
                    try {
                        binding.encodeImgName.post(()->{
                            Log.d("STATIC REFERENCE", "initOnClickListeners: "+ ImgName);
                            binding.encodeImgName.setText(ImgName);
                        });

                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
                getImgMetaData(staticReferenceUri);
                isClicked = true;
                binding.encodeImgDisplayStatus.post(()->{
                    binding.encodeImgDisplayStatus.setVisibility(VISIBLE);
                });
                binding.encodeUpdateDisplayButton.post(()->{
                    binding.encodeUpdateDisplayButton.setVisibility(VISIBLE);
                });
                previousStaticReferenceUri = staticReferenceUri;
                displayUri = staticReferenceUri;
                inputButtonState(true,true,true);
            }).start();
        });
        binding.encodeUpdateDisplayButton.setOnClickListener(v->{
            new Thread(()->{
                inputButtonState(false,false,false);
                binding.encodeImgDisplayStatus.post(()->{
                    binding.encodeImgDisplayStatus.setVisibility(GONE);
                });
                binding.encodeUpdateDisplayButton.post(()->{
                    binding.encodeUpdateDisplayButton.setVisibility(GONE);
                });
                CompressionRateSlider(Math.round(binding.encodeCompressionSlider.getValues().get(0)),staticReferenceUri);

                while (displayUri==null){
                    try {
                        Log.d("WAITING", "initOnClickListeners: in wait");
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
                while (binding.encodeImgDisplay.getTag()!=displayUri){
                    try {
                        Thread.sleep(500);
                        binding.encodeImgDisplay.post(()->{
                            binding.encodeImgDisplay.setImageURI(displayUri);
                            binding.encodeImgDisplay.setTag(displayUri);
                            binding.encodeImgDisplay.setRotation(0);
                            binding.encodeImgDisplay.setRotationY(0);
                            binding.encodeImgDisplay.setRotationX(0);
                        });
                        binding.encodeImgCropView.post(()->{
                            binding.encodeImgCropView.setRotation(0);
                            binding.encodeImgCropView.setRotationY(0);
                            binding.encodeImgCropView.setRotationX(0);
                        });
                        getImgMetaData(displayUri);
                        GetRehashChunks(displayUri,ChunkSplitSize);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }

                }
                isUpdatedOnce = true;
                inputButtonState(true,true,true);
            }).start();
        });
        binding.encodeImgCropButton.setOnClickListener(v->{
            new Thread(()->{
                inputButtonState(false,true,false);
                binding.encodeImgFinishCrop.post(()->{
                   binding.encodeImgFinishCrop.setVisibility(VISIBLE);
                });
                binding.encodeImgCropView.post(()->{
                    binding.encodeImgCropView.setImageUriAsync(displayUri);
                    binding.encodeImgCropView.setVisibility(VISIBLE);
                });
            }).start();
        });
        binding.encodeImgFinishCrop.setOnClickListener(v->{
            new Thread(()->{
                OutputStream out = null;
                try {
                    inputButtonState(false,false,false);
                    int quality = (Math.round(binding.encodeCompressionSlider.getValues().get(0))==4) ? 64 : 10;
                    Bitmap webpBitmap = binding.encodeImgCropView.getCroppedImage();
                    File file = new File(getContext().getCacheDir(),"temp"+genRandomInt());
                    Uri OutputUri = Uri.fromFile(file);
                    Log.d("FILE URI", "LoopWebpCompress: "+file.getAbsolutePath());
                    out = getContext().getContentResolver().openOutputStream(OutputUri,"wt");
                    webpBitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY,quality,out);
                    webpBitmap.recycle();
                    displayUri = OutputUri;
                    while (displayUri!=OutputUri){
                        Log.d("Crop Uri", "initOnClickListeners: in wait");
                        Thread.sleep(250);
                    }
                    binding.encodeImgFinishCrop.post(()->{
                        binding.encodeImgFinishCrop.setVisibility(GONE);
                    });
                    binding.encodeImgCropView.post(()->{
                        binding.encodeImgCropView.setVisibility(GONE);
                    });
                    binding.encodeImgDisplay.post(()->{
                        binding.encodeImgDisplay.setImageURI(displayUri);
                        GetRehashChunks(displayUri,ChunkSplitSize);
                        getImgMetaData(displayUri);
                    });
                    inputButtonState(true,true,true);
                } catch (FileNotFoundException e) {
                    throw new RuntimeException(e);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }).start();
        });
        binding.encodeImgRotateButton.setOnClickListener(v->{
            RotationNum = (RotationNum==360) ? 0 : RotationNum;
            RotationNum+=90;
            binding.encodeImgDisplay.setRotation(RotationNum);
            binding.encodeImgCropView.setRotation(RotationNum);
        });
        binding.encodeImgFlipHor.setOnClickListener(v->{
            isHorizontalFlip = (isHorizontalFlip) ? false : true;
            int Horizontal = (isHorizontalFlip) ? 180 : 0;
            binding.encodeImgDisplay.setRotationY(Horizontal);
            binding.encodeImgCropView.setRotationY(Horizontal);
        });
        binding.encodeImgFlipVer.setOnClickListener(v->{
            isVerticalFlip = (isVerticalFlip) ? false : true;
            int Vertical = (isVerticalFlip) ? 180 : 0;
            binding.encodeImgDisplay.setRotationX(Vertical);
            binding.encodeImgCropView.setRotationX(Vertical);
        });
    }
    public void CompressionRateSlider(int value,Uri uri){
        Log.d("Compression slider", "CompressionRateSlider: "+value);
        displayUri = null;
        switch (value){
            case 4:
                WebpCompressProcess(uri,50,1,RotationNum,isHorizontalFlip,isVerticalFlip);
                break;
            case 3:
                WebpCompressProcess(uri,0,1,RotationNum,isHorizontalFlip,isVerticalFlip);
                break;
            case 2:
                WebpCompressProcess(uri,0,5,RotationNum,isHorizontalFlip,isVerticalFlip);
                break;
            case 1:
                WebpCompressProcess(uri,0,10,RotationNum,isHorizontalFlip,isVerticalFlip);
                break;
            case 0:
                WebpCompressProcess(uri,0,20,RotationNum,isHorizontalFlip,isVerticalFlip);
                break;
            default:
                break;
        }
    }
    private void GetRehashChunks(Uri uri,int chunkSplitSize){
        Log.d("REHASH GEN THREAD", "GetRehashChunks: starting thread");
        new Thread(()->{
            ContentResolver resolver = requireContext().getContentResolver();
            try ( InputStream inputStream = resolver.openInputStream(uri);
                  BufferedInputStream bis = new BufferedInputStream(inputStream)) {
                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                ConcurrentHashMap<Integer, Character> Hashmap = GenerateEncodingHashMap();
                StringBuilder DIYENCODERSTRING = new StringBuilder();
                int data;
                byte[] bytes = new byte[16384];
                while ((data = bis.read(bytes, 0, bytes.length)) != -1) {
                    buffer.write(bytes, 0, data);
                }
                for (byte variable : buffer.toByteArray()) {
                    int byteInt = variable;
                    DIYENCODERSTRING.append(Hashmap.get(byteInt));
                }
                String encodedText = DIYENCODERSTRING.toString();

                Log.d("ByteArray Num: ", String.valueOf(Arrays.toString(buffer.toByteArray()).length()));
                Log.d("Encoded Text: ",encodedText);
                Log.d("Encoded Text length: ", String.valueOf(encodedText.length()));
                CharCount = encodedText.length();
                int smallestFactor = Math.ceilDivExact(encodedText.length(),chunkSplitSize);
                List<String> chunks = splitStringBySize(encodedText.toString(),Math.ceilDivExact(encodedText.length(),smallestFactor),Shift);
                chunks.removeIf(s -> s.length() <= 2);
                finalRehashChunks = chunks;
                ChunkSize = chunks.size();
                /*
                for (String chunk:chunks) {
                    Thread.sleep(50);
                    Log.d("STRING", "GetRehashChunks: "+chunk.length()+" "+chunk.substring(0, Math.min(chunk.length(), 100)));
                }*/
                Log.d("Chunks", "GetRehashChunks: "+chunks.size());
                binding.encodeImgNumChar.post(()->{
                    binding.encodeImgNumChar.setText("Number of Chars: "+ encodedText.length());
                });
                binding.encodeImgCharPerPar.post(()->{
                    binding.encodeImgCharPerPar.setText("Chars per Partition: "+ChunkSize+" : "+Math.ceilDivExact(encodedText.length(),smallestFactor));
                });
                binding.encodeImgCompPer.post(()->{
                    float origFileSize = 0;
                    float displayFileSize = 0;
                    while (origFileSize==0&&displayFileSize==0){
                        try {
                            Thread.sleep(500);
                            origFileSize = readFile(staticReferenceUri).toByteArray().length;
                            displayFileSize = readFile(displayUri).toByteArray().length;
                            Thread.sleep(500);
                            String compressionPercentage = String.format("%.4f",Math.abs(((displayFileSize /origFileSize)* 100)-100));
                            binding.encodeImgCompPer.setText("Compression: "+compressionPercentage+"%");
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                    }
                });
            } catch (IOException e) {
                Log.d("Error", "GetImage: "+e);
            }
        }).start();
    }
    private ArrayList<String> splitStringBySize(String str, int size,int shift) {
        ArrayList<String> split = new ArrayList<>();
        ConcurrentHashMap<Integer,Character> Hashmap = GenerateRehashHashMap(shift);/*
        Hashmap.forEach((k, v) ->Log.d("HASHVAL","Key: " + k + ", Value: " + v));*/
        int count = 1;
        for (int i = 0; i <= str.length() / size; i++) {
            String chunk = str.substring(i * size, Math.min((i + 1) * size, str.length()));
            chunk = Hashmap.get(count++)+chunk;
            chunk = chunk+Hashmap.get(count++);
            split.add(chunk);
        }
        return split;
    }
    private int genRandomInt(){
        Random random = new Random();
        int min = 100000;
        int max = 999999;
        return random.nextInt(max - min + 1) + min;
    }
    private void WebpCompressProcess(Uri uri, int quality, int iterations, int angle, boolean isFlipHorizontal, boolean isFlipVertical){
        new Thread(()->{
            Log.d("REHASH GEN THREAD","Generating webp");
            Uri CurUri = uri;
            for (int i = 1; i <= iterations; i++) {
                Uri OutputUri = null;
                try (InputStream inputStream = getContext().getContentResolver().openInputStream(CurUri);){
                    Float flipHor = (isFlipHorizontal) ? -1F : 1F;
                    Float flipVer = (isFlipVertical) ? -1F : 1F;
                    File file = new File(getContext().getCacheDir(),"temp"+genRandomInt());
                    OutputUri = Uri.fromFile(file);
                    Log.d("FILE URI", "LoopWebpCompress: "+file.getAbsolutePath());
                    Bitmap rotateBitmap = BitmapFactory.decodeStream(inputStream,null,null);
                    Matrix matrix = new Matrix();
                    matrix.postScale(flipHor,flipVer,rotateBitmap.getWidth()/2F,rotateBitmap.getHeight()/2F);
                    matrix.postRotate(angle);
                    Bitmap webpBitmap = Bitmap.createBitmap(rotateBitmap,0,0,rotateBitmap.getWidth(),rotateBitmap.getHeight(),matrix,true);
                    OutputStream out = getContext().getContentResolver().openOutputStream(OutputUri,"wt");
                    webpBitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY,quality,out);
                    webpBitmap.recycle();
                } catch (FileNotFoundException e) {
                    throw new RuntimeException(e);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                CurUri = OutputUri;
            }
            displayUri = CurUri;
            Log.d("REHASH GEN THREAD","Finished Generating webp");
        }).start();
    }
    public ConcurrentHashMap<Integer, Character> GenerateEncodingHashMap() {
        String EncodingCharMap = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyzÀÁÂÃÄÅÆÇÈÉÊËÌÍÎÏÐÑÒÓÔÕÖØÙÚÛÜÝÞßàáâãäåæçèéêëìíîïðñòóôõöøùúûüýþÿĀāĂăĄąĆćĈĉĊċČčĎďĐđĒēĔĕĖėĘęĚěĜĝĞğĠġĢģĤĥĦħĨĩĪīĬĭĮįİıĲĳĴĵĶķĸĹĺĻļĽľĿŀŁłŃńŅņŇňŉŊŋŌōŎŏŐőŒœŔŕŖŗŘřŚśŜŝŞşŠšŢţŤťŦŧŨũŪūŬŭŮůŰűŲųŴŵŶŷŸŹźŻżŽžſƀƁƂƃƄƆƇƈƉƊƋƌƍƎ";
        ConcurrentHashMap<Integer, Character> HashMap = new ConcurrentHashMap<>();
        int byteDesignationInt = -128;
        for (int i = 0; i < EncodingCharMap.length(); i++) {
            char curChar = EncodingCharMap.charAt(i);
            HashMap.put(byteDesignationInt, curChar);
            byteDesignationInt++;
        }/*
        for (Map.Entry<Integer, Character> entry : HashMap.entrySet()) {
            System.out.println("Key: " + entry.getKey() + " | Value: " + entry.getValue());
        }*/
        return HashMap;
    }
    public ConcurrentHashMap<Integer, Character> GenerateRehashHashMap(int shift) {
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
    public ByteArrayOutputStream readFile(Uri uri) throws IOException {
        InputStream inputStream = getContext().getContentResolver().openInputStream(uri);
        BufferedInputStream bufferedInputStream = new BufferedInputStream(inputStream);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        int data;
        byte[] bytes = new byte[16384];
        while ((data = bufferedInputStream.read(bytes, 0, bytes.length)) != -1) {
            byteArrayOutputStream.write(bytes, 0, data);
        }
        return byteArrayOutputStream;
    }
    public Uri generateFile(Uri uri) throws IOException {
        do {
            Log.d(TAG, "generateFile: Uri Loading");
        }while (uri==null);
        ContentValues cv = new ContentValues();
        cv.put(MediaStore.Images.Media.DISPLAY_NAME,ImgName);
        cv.put(MediaStore.Images.Media.MIME_TYPE,"image/jpeg");
        cv.put(MediaStore.Images.Media.RELATIVE_PATH,"Pictures/Rehash/Output");
        Uri OutputUri = getContext().getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,cv);
        InputStream inputStream = getContext().getContentResolver().openInputStream(uri);
        BufferedInputStream bufferedInputStream = new BufferedInputStream(inputStream);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        int data;
        byte[] bytes = new byte[16384];
        while ((data = bufferedInputStream.read(bytes, 0, bytes.length)) != -1) {
            byteArrayOutputStream.write(bytes, 0, data);
        }
        if (uri!=null){
            Log.d("GENFILE", "generateFile: URI NOT NULL, CONTINUE");
            try (OutputStream output = getContext().getContentResolver().openOutputStream(OutputUri)){
                if (output!=null){
                    output.write(byteArrayOutputStream.toByteArray());
                    output.flush();
                    Log.d("GENFILE", "generateFile: WORKED, CONTINUE");
                    return OutputUri;
                }
            }
        }
        Log.d("GENFILE", "generateFile: NULL ERROR");
        return null;
    }
    private void getImgMetaData(Uri uri){
       new Thread(()->{
           try {
               ImgName = binding.encodeImgName.getText().toString();
               ByteArrayOutputStream byteArrayOutputStream = readFile(uri);
               ImgSize = byteArrayOutputStream.toByteArray().length;
               Log.d("SIZE", String.valueOf(ImgSize));
               if (ImgSize>=1048576){
                   long DisplaySize = ImgSize/1048576;
                   binding.encodeImgSize.post(()->{
                       binding.encodeImgSize.setText(Double.toString(DisplaySize)+" MB");
                   });
               }else if (ImgSize<1048576&&ImgSize>=1048){
                   long DisplaySize = ImgSize/1048;
                   binding.encodeImgSize.post(()->{
                       binding.encodeImgSize.setText(Double.toString(DisplaySize)+" KB");
                   });
               }else {
                   binding.encodeImgSize.post(()->{
                       binding.encodeImgSize.setText(Double.toString(ImgSize)+" B");
                   });
               }
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inJustDecodeBounds = true;

                InputStream inputStream = getContext().getContentResolver().openInputStream(uri);
                BitmapFactory.decodeStream(inputStream, null, options);
                inputStream.close();

                ImgWidth = options.outWidth;
                ImgHeight = options.outHeight;
            } catch (Exception e){
                Log.d("Error", "getImgMetaData: "+e);
            }
            binding.encodeImgName.post(() -> {
                binding.encodeImgName.setText(ImgName);
            });
            binding.encodeImgDimensions.post(()->{
                binding.encodeImgDimensions.setText(ImgWidth+" x "+ImgHeight);
            });
        }).start();
    }
    private int genRandomizer(){
        Random random = new Random();
        int min = -128;
        int max = 127;
        return random.nextInt(max - min + 1) + min;
    }

    public String generateRehashKey(String name,String type,long size,int partitions,int shift){
        ConcurrentHashMap<Integer, Character> numHashMap = GenerateRehashHashMap(shift);
        Log.d("SHIFT", "generateRehashKey: "+shift);
        StringBuilder rehashKeyBuilder = new StringBuilder();
        char stopper = '$';
        rehashKeyBuilder.append(name);
        rehashKeyBuilder.append(stopper);
        rehashKeyBuilder.append(numHashMap.get(genRandomizer()));
        rehashKeyBuilder.append(stopper);
        rehashKeyBuilder.append(type);
        rehashKeyBuilder.append(stopper);
        rehashKeyBuilder.append(size);
        rehashKeyBuilder.append(stopper);
        rehashKeyBuilder.append(shift);
        rehashKeyBuilder.append(stopper);
        rehashKeyBuilder.append(numHashMap.get(partitions));
        rehashKeyBuilder.append(stopper);
        int count = 1;
        for (int i = 0; i < partitions; i++) {
            rehashKeyBuilder.append(numHashMap.get(count));
            count++;
            rehashKeyBuilder.append(numHashMap.get(count));
            count++;
        }
        String Rehashkey = rehashKeyBuilder.toString();
        String EncodedRehashKey = Base64.encodeToString(Rehashkey.getBytes(),Base64.DEFAULT);
        return EncodedRehashKey;
    }


    public void initResultLauncher(){
        resultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), o -> {
            try {
                staticReferenceUri =  o.getData().getData();
            } catch (Exception e) {
                Log.d("error", e.toString());
                Toast.makeText(getContext(), "No Img Selected", Toast.LENGTH_SHORT).show();
                inputButtonState(true,true,true);
                if(staticReferenceUri==null){
                    inputButtonState(false,true,true);
                }
            }
        });
    }
}