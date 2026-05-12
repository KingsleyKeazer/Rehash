package com.example.rehash.Fragments.ProcessesFragmentsNested.EncodeNested.EncodeTxt;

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
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavDirections;
import androidx.navigation.fragment.NavHostFragment;

import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.Toast;

import com.example.rehash.Fragments.ProcessesFragment.ProcessesDirections;
import com.example.rehash.Methods.RehashInstanceDatabase;
import com.example.rehash.Methods.RehashInstanceObject;
import com.example.rehash.R;
import com.example.rehash.databinding.FragmentEncodeTxtNestedBinding;
import com.github.barteksc.pdfviewer.util.FitPolicy;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import com.pdftron.common.PDFNetException;
import com.pdftron.pdf.Optimizer;
import com.pdftron.pdf.PDFDoc;
import com.pdftron.pdf.PDFDraw;
import com.pdftron.pdf.Page;
import com.pdftron.sdf.SDFDoc;
import com.tapadoo.alerter.Alerter;

import java.io.BufferedInputStream;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

public class encodeTxtNested extends Fragment {
    private EncodeTxtNestedViewModel mViewModel;
    private String TxtName,outFileFormat,TxtType,TxtAppend;
    private int TxtSize,SelectedPage,CharCount,Shift,ChunkSize,ChunkSplitSize,CurCount;
    private Uri outputUri,staticReferenceUri,previousStaticReferenceUri;
    ActivityResultLauncher<Intent> resultLauncher;
    private SharedPreferences preferences;
    private FragmentEncodeTxtNestedBinding binding;
    RehashInstanceDatabase rehashInstanceDatabase;
    List<String> finalRehashChunks = null;
    private final static String TAG = "encodeTxt";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding =FragmentEncodeTxtNestedBinding.inflate(inflater, container, false);
        View v = binding.getRoot();
        return v;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mViewModel = new ViewModelProvider(this).get(EncodeTxtNestedViewModel.class);
        rehashInstanceDatabase = new RehashInstanceDatabase(getContext());
        preferences = requireActivity().getSharedPreferences("ProcessesFrag", Context.MODE_PRIVATE);
        initResultLauncher();
        initListeners(view);
        binding.encodeTxtFormatPdf.setChecked(true);
        binding.encodeTxt5kChunks.setChecked(true);
    }
    public String getPathFromUri(Context context, Uri uri) {
        File copyFile = new File(context.getCacheDir(), "file");
        try (InputStream in = context.getContentResolver().openInputStream(uri);
             OutputStream out = new FileOutputStream(copyFile)) {
            byte[] buf = new byte[8192];
            int len;
            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
            }
            return copyFile.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    private void GenFileInstance(Uri uri,String outFormat,int PageNumber){
        new Thread(()->{
            try{
                binding.encodeTxtLoadingScreen.post(()->{
                    binding.encodeTxtLoadingScreen.setVisibility(VISIBLE);
                });
                InputStream inputStream = getContext().getContentResolver().openInputStream(uri);
                File tempFile = null;
                switch (outFormat){
                    case "pdf":
                        tempFile = new File(getContext().getCacheDir(),"tempPdf"+genRandomInt()+".pdf");
                        break;
                    case "txt":
                        tempFile = new File(getContext().getCacheDir(),"tempTxt"+genRandomInt()+".txt");
                        break;
                    case "img":
                        tempFile = new File(getContext().getCacheDir(),"tempImg"+genRandomInt()+".jpg");
                        break;
                    default:break;
                };
                outputUri = Uri.fromFile(tempFile);
                OutputStream outputStream = getContext().getContentResolver().openOutputStream(outputUri,"w");
                if(inputStream==null){Thread.sleep(100);}
                PDFDoc inputPdf = new PDFDoc(inputStream);
                Log.d(TAG, "GenFileInstance: "+inputPdf.getPageCount());
                if(inputPdf==null){Thread.sleep(100);}
                switch (outFormat){
                    case "pdf":
                        PDFDoc outputPdf = new PDFDoc();
                        if(outputPdf==null){Thread.sleep(100);}
                        inputPdf.initSecurityHandler();
                        outputPdf.insertPages(0,inputPdf,PageNumber,PageNumber, PDFDoc.InsertBookmarkMode.NONE,null);
                        Log.d(TAG, "GenFileInstance: "+outputPdf.getPageCount());
                        Optimizer.optimize(outputPdf);
                        outputPdf.getPage(1).annotRemove(0);
                        outputPdf.save(outputStream, SDFDoc.SaveMode.REMOVE_UNUSED,null);

                        genPageSizeMetaData(outputUri);
                        GetRehashChunks(outputUri,ChunkSplitSize);
                        break;
                    case "txt":
                        PDFDraw draw = new PDFDraw();
                        Page pg = inputPdf.getPage(PageNumber);
                        File tempImg = new File(getContext().getCacheDir(),"tempImg"+genRandomInt()+".png");
                        draw.export(pg,tempImg.getAbsolutePath());
                        Uri fileUri = Uri.fromFile(tempImg);
                        Log.d(TAG, "GenFileInstance: "+fileUri.getPath());
                        getTextFromImg(fileUri,getContext(),outputStream);

                        genPageSizeMetaData(outputUri);
                        GetRehashChunks(outputUri,ChunkSplitSize);
                        break;
                    case "img":
                        PDFDraw drawImg = new PDFDraw();
                        Page pdfPage = inputPdf.getPage(PageNumber);
                        File tempImgFile = new File(getContext().getCacheDir(),"tempImg"+genRandomInt()+".png");
                        drawImg.export(pdfPage,tempImgFile.getAbsolutePath());
                        Uri uriFIle = Uri.fromFile(tempImgFile);
                        InputStream outputInputStream = getContext().getContentResolver().openInputStream(uriFIle);
                        Bitmap webpBitmap = BitmapFactory.decodeStream(outputInputStream,null,null);
                        webpBitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY,0,outputStream);
                        webpBitmap.recycle();
                        Log.d(TAG, "GenFileInstance: "+uriFIle.getPath());

                        genPageSizeMetaData(outputUri);
                        GetRehashChunks(outputUri,ChunkSplitSize);
                        break;
                    default:break;
                };
            } catch (FileNotFoundException e) {
                binding.encodeTxtLoadingScreen.post(()->{
                    binding.encodeTxtLoadingScreen.setVisibility(GONE);
                });
                throw new RuntimeException(e);
            } catch (IOException e) {
                binding.encodeTxtLoadingScreen.post(()->{
                    binding.encodeTxtLoadingScreen.setVisibility(GONE);
                });
                throw new RuntimeException(e);
            } catch (PDFNetException e) {
                binding.encodeTxtLoadingScreen.post(()->{
                    binding.encodeTxtLoadingScreen.setVisibility(GONE);
                });
                throw new RuntimeException(e);
            } catch (InterruptedException e) {
                binding.encodeTxtLoadingScreen.post(()->{
                    binding.encodeTxtLoadingScreen.setVisibility(GONE);
                });
                throw new RuntimeException(e);
            }
        }).start();

    }public ConcurrentHashMap<Integer, Character> GenerateEncodingHashMap() {
        String EncodingCharMap = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyzÀÁÂÃÄÅÆÇÈÉÊËÌÍÎÏÐÑÒÓÔÕÖØÙÚÛÜÝÞßàáâãäåæçèéêëìíîïðñòóôõöøùúûüýþÿĀāĂăĄąĆćĈĉĊċČčĎďĐđĒēĔĕĖėĘęĚěĜĝĞğĠġĢģĤĥĦħĨĩĪīĬĭĮįİıĲĳĴĵĶķĸĹĺĻļĽľĿŀŁłŃńŅņŇňŉŊŋŌōŎŏŐőŒœŔŕŖŗŘřŚśŜŝŞşŠšŢţŤťŦŧŨũŪūŬŭŮůŰűŲųŴŵŶŷŸŹźŻżŽžſƀƁƂƃƄƆƇƈƉƊƋƌƍƎ";
        ConcurrentHashMap<Integer, Character> HashMap = new ConcurrentHashMap<>();
        int byteDesignationInt = -128;
        for (int i = 0; i < EncodingCharMap.length(); i++) {
            char curChar = EncodingCharMap.charAt(i);
            HashMap.put(byteDesignationInt, curChar);
            byteDesignationInt++;
        }
        for (Map.Entry<Integer, Character> entry : HashMap.entrySet()) {
            System.out.println("Key: " + entry.getKey() + " | Value: " + entry.getValue());
        }
        return HashMap;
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
                Log.d("Chunks", "GetRehashChunks: "+chunks.size());
                binding.encodeTxtNumChar.post(()->{
                    binding.encodeTxtNumChar.setText("Number of Chars: "+ encodedText.length());
                });
                binding.encodeTxtCharPerPar.post(()->{
                    binding.encodeTxtCharPerPar.setText("Chars per Partition: "+ChunkSize+" : "+Math.ceilDivExact(encodedText.length(),smallestFactor));
                });
                binding.encodeTxtCompPer.post(()->{
                    float origFileSize = 0;
                    float displayFileSize = 0;
                    while (origFileSize==0&&displayFileSize==0){
                        try {
                            Thread.sleep(500);
                            origFileSize = readFile(staticReferenceUri).toByteArray().length;
                            displayFileSize = readFile(outputUri).toByteArray().length;
                            Thread.sleep(500);
                            String compressionPercentage = String.format("%.4f",Math.abs(((displayFileSize /origFileSize)* 100)-100));
                            binding.encodeTxtCompPer.setText("Compression: "+compressionPercentage+"%");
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
            binding.encodeTxtLoadingScreen.post(()->{
                binding.encodeTxtLoadingScreen.setVisibility(GONE);
            });
        }).start();
    }public ConcurrentHashMap<Integer, Character> GenerateRehashHashMap(int shift) {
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
        int nameSize = 20;
        int typeSize = 5;
        int charSize = 8;
        int encodingScheme = 1;
        int partitionSize = 1;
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
    private void getTextFromImg(Uri uri,Context context,OutputStream outputStream) throws IOException {
        InputImage inputImage;
        TextRecognizer recognizer =
                TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        OutputStreamWriter outputStreamWriter = new OutputStreamWriter(outputStream);
        BufferedWriter bufferedWriter = new BufferedWriter(outputStreamWriter);
        try {
            inputImage = InputImage.fromFilePath(context, uri);
            Task<Text> result =
                    recognizer.process(inputImage).addOnSuccessListener(visionText -> {
                    }).addOnFailureListener(e -> {
                        Log.d(TAG, "TempGetText: Welp it no work "+e);
                    });
            Tasks.await(result);
            for (Text.TextBlock block : result.getResult().getTextBlocks()) {
                bufferedWriter.write(block.getText()+"\n");
                bufferedWriter.newLine();
            }
        } catch (IOException e) {
            Log.d(TAG, "getTextFromImg: "+e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            bufferedWriter.flush();
            bufferedWriter.close();
            outputStream.close();
        }
    }
    private int genRandomInt(){
        Random random = new Random();
        int min = 100000;
        int max = 999999;
        return random.nextInt(max - min + 1) + min;
    }
    private void initListeners(View view){
        binding.encodeTxtGenChunksButton.setOnClickListener(v->{
            if (staticReferenceUri==null){
                Alerter.create(getActivity())
                        .setTitle("No Inputs")
                        .setText("Set Converstion Matrix")
                        .setDuration(2000)
                        .setBackgroundColorInt(Color.parseColor("#9d210e"))
                        .show();
                return;
            }
            binding.encodeTxtLoadingScreen.setVisibility(VISIBLE);
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try {
                    if (ChunkSize > 128) {
                        Toast.makeText(getContext(), "File Too Large and IMPRACTICAL to send", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    outputUri = generateFile(outputUri,outFileFormat,CurCount);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                switch (outFileFormat){
                    case "pdf":
                        TxtType="TXTPDF";
                        break;
                    case "txt":
                        TxtType="TXTPLAIN";
                        break;
                    case "img":
                        TxtType="TXTIMG";
                        break;
                    default:break;
                };
                RehashInstanceObject rehashInstance = new RehashInstanceObject(TxtName+TxtAppend,TxtType, LocalDateTime.now(),staticReferenceUri,outputUri,generateRehashKey(TxtName+TxtAppend,TxtType,TxtSize,ChunkSize,Shift),CharCount,finalRehashChunks);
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
                binding.encodeTxtLoadingScreen.setVisibility(GONE);
            }, 2000);

        });
        binding.encodeTxtChunkSize.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId != -1) {
                RadioButton radioButton = view.findViewById(checkedId);
                if (checkedId==R.id.encodeTxt5kChunks){
                    ChunkSplitSize=5000;
                    if(CurCount!=0){
                        switch (outFileFormat){
                            case "pdf":
                                TxtAppend=":Page:"+CurCount+".pdf";
                                break;
                            case "txt":
                                TxtAppend=":Page:"+CurCount+".txt";
                                break;
                            case "img":
                                TxtAppend=":Page:"+CurCount+".jpg";
                                break;
                            default:break;
                        };
                        binding.encodeTxtAppend.setText(TxtAppend);
                    }
                    if(staticReferenceUri!=null&&CurCount!=0){
                        GenFileInstance(staticReferenceUri,outFileFormat,CurCount);
                    }
                    Log.d(TAG, "initOnClickListeners: 5k");
                }else {
                    ChunkSplitSize=10000;
                    if(CurCount!=0){
                        switch (outFileFormat){
                            case "pdf":
                                TxtAppend=":Page:"+CurCount+".pdf";
                                break;
                            case "txt":
                                TxtAppend=":Page:"+CurCount+".txt";
                                break;
                            case "img":
                                TxtAppend=":Page:"+CurCount+".jpg";
                                break;
                            default:break;
                        };
                        binding.encodeTxtAppend.setText(TxtAppend);
                    }
                    if(staticReferenceUri!=null&&CurCount!=0){
                        GenFileInstance(staticReferenceUri,outFileFormat,CurCount);
                    }
                    Log.d(TAG, "initOnClickListeners: 10k");
                }

            }
        });
        binding.encodeTxtFormatGroup.setOnCheckedChangeListener((group, checkedId) -> {
            for (int i = 0; i < group.getChildCount(); i++) {
                int curCount = i+1;
                RadioButton curButton = (RadioButton) group.getChildAt(i);
                if (curButton.isChecked()){
                    outFileFormat = curButton.getTag().toString();
                    curButton.setTextColor(ContextCompat.getColor(getContext(),R.color.darkGray));
                    if(CurCount!=0){
                        switch (outFileFormat){
                            case "pdf":
                                TxtAppend=":Page:"+CurCount+".pdf";
                                break;
                            case "txt":
                                TxtAppend=":Page:"+CurCount+".txt";
                                break;
                            case "img":
                                TxtAppend=":Page:"+CurCount+".jpg";
                                break;
                            default:break;
                        };
                        binding.encodeTxtAppend.setText(TxtAppend);
                    }
                    if(staticReferenceUri!=null&&CurCount!=0){
                        GenFileInstance(staticReferenceUri,outFileFormat,CurCount);
                    }
                }else {
                    curButton.setTextColor(ContextCompat.getColor(getContext(),R.color.lighrGray));
                }

            }
        });
        binding.encodeTxtPagesRadioList.setOnCheckedChangeListener((group, checkedId) -> {
            for (int i = 0; i < group.getChildCount(); i++) {
                int curCount = i+1;
                RadioButton curButton = (RadioButton) group.getChildAt(i);
                if (curButton.isChecked()){
                    Log.d(TAG, "initListeners: "+checkedId);
                    curButton.setText(String.format("Selected : Page %d",curCount));
                    binding.encodeTxtViewer.jumpTo(i);
                    binding.encodeTxtCurPageCount.setText(String.format("Page: %d / %d",curCount,group.getChildCount()));
                    CurCount=curCount;
                    if(CurCount!=0){
                        switch (outFileFormat){
                            case "pdf":
                                TxtAppend=":Page:"+CurCount+".pdf";
                                break;
                            case "txt":
                                TxtAppend=":Page:"+CurCount+".txt";
                                break;
                            case "img":
                                TxtAppend=":Page:"+CurCount+".jpg";
                                break;
                            default:break;
                        };
                        binding.encodeTxtAppend.setText(TxtAppend);
                    }
                    GenFileInstance(staticReferenceUri,outFileFormat,curCount);
                }else {
                    curButton.setText(String.format("Page %d",curCount));

                }

            }
        });
        binding.encodeTxtUploadButton.setOnClickListener(v->{
            new Thread(()->{
                try {
                    staticReferenceUri=null;
                    Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("application/pdf");
                    resultLauncher.launch(intent);
                    do{
                        if(staticReferenceUri!=null){
                            Log.d(TAG, "initListeners: "+staticReferenceUri.getEncodedPath());
                        }
                    } while (staticReferenceUri==null);
                        Cursor cursor = getContext().getContentResolver().query(staticReferenceUri, null, null, null, null);
                        if (cursor != null && cursor.moveToFirst()) {
                            int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                            if (nameIndex != -1) {
                                TxtName = cursor.getString(nameIndex);
                                String[] name = TxtName.split("\\.");
                                TxtName = name[0];
                                TxtAppend = name[1];
                                binding.encodeTxtName.post(()->{
                                    binding.encodeTxtName.setText(name[0]);
                                });
                                binding.encodeTxtAppend.post(()->{
                                    binding.encodeTxtAppend.setText(name[1]);
                                });
                            }
                        }
                    Thread.sleep(100);
                    getImgMetaData(staticReferenceUri);
                    InputStream inputStream = getContext().getContentResolver().openInputStream(staticReferenceUri);
                    PDFDoc pdfDoc = new PDFDoc(inputStream);
                    genPagesListInstances(pdfDoc);
                    }catch (Exception e){
                        Log.d(TAG, "initListeners: "+e);
                }
            }).start();
        });
    }
    private void genPagesListInstances(PDFDoc pdf) {
        new Thread(()->{
            int pageCount = 0;
            try {
                pageCount = pdf.getPageCount();
            } catch (PDFNetException e) {
                throw new RuntimeException(e);
            }
            Log.d(TAG, "genPagesListInstances: "+pageCount);
            binding.encodeTxtPagesRadioList.post(()->{
                binding.encodeTxtPagesRadioList.removeAllViews();
            });
            for (int i = 1; i <= pageCount; i++) {
                RadioButton button = new RadioButton(getContext());
                LinearLayout.LayoutParams Params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                Params.setMargins(8,2,12,2);
                button.setBackgroundResource(R.drawable.custom_radio_button_3);
                button.setPadding(16,4,24,4);
                button.setButtonDrawable(null);
                button.setLayoutParams(Params);
                button.setTag(String.format("encodeTxtPagePicker%d",i));
                button.setId(View.generateViewId());
                button.setText(String.format("Page %d",i));
                binding.encodeTxtPagesRadioList.post(()->{
                    binding.encodeTxtPagesRadioList.addView(button);
                });
            }

        }).start();
    }

    public Uri generateFile(Uri uri,String outFormat, int PageNumber) throws IOException {
        ContentValues values = new ContentValues();
        switch (outFormat){
            case "pdf":
                values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, TxtName+TxtAppend);
                break;
                case "txt":
                    values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
                    values.put(MediaStore.MediaColumns.DISPLAY_NAME, TxtName+TxtAppend);
                    break;
                case "img":
                    values.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpg");
                    values.put(MediaStore.MediaColumns.DISPLAY_NAME, TxtName+TxtAppend);
                    break;
                default:break;
                };
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS + "/Rehash");
        Uri OutputUri = getContext().getContentResolver().insert(MediaStore.Files.getContentUri("external"), values);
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
    private void genPageSizeMetaData(Uri uri) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = readFile(uri);
        TxtSize = byteArrayOutputStream.toByteArray().length;
        Log.d("SIZE", String.valueOf(TxtSize));
        if (TxtSize>=1048576){
            long DisplaySize = TxtSize/1048576;
            binding.encodeTxtCurPageSize.post(()->{
                binding.encodeTxtCurPageSize.setText(Double.toString(DisplaySize)+" MB");
            });
        }else if (TxtSize<1048576&&TxtSize>=1048){
            long DisplaySize = TxtSize/1048;
            binding.encodeTxtCurPageSize.post(()->{
                binding.encodeTxtCurPageSize.setText(Double.toString(DisplaySize)+" KB");
            });
        }else {
            binding.encodeTxtCurPageSize.post(()->{
                binding.encodeTxtCurPageSize.setText(Double.toString(TxtSize)+" B");
            });
        }
    }
    private void getImgMetaData(Uri uri){
        new Thread(()->{
            try {
                TxtName = binding.encodeTxtName.getText().toString();
                ByteArrayOutputStream byteArrayOutputStream = readFile(uri);
                TxtSize = byteArrayOutputStream.toByteArray().length;
                Log.d("SIZE", String.valueOf(TxtSize));
                if (TxtSize>=1048576){
                    long DisplaySize = TxtSize/1048576;
                    binding.encodeTxtSize.post(()->{
                        binding.encodeTxtSize.setText(Double.toString(DisplaySize)+" MB");
                    });
                }else if (TxtSize<1048576&&TxtSize>=1048){
                    long DisplaySize = TxtSize/1048;
                    binding.encodeTxtSize.post(()->{
                        binding.encodeTxtSize.setText(Double.toString(DisplaySize)+" KB");
                    });
                }else {
                    binding.encodeTxtSize.post(()->{
                        binding.encodeTxtSize.setText(Double.toString(TxtSize)+" B");
                    });
                }
                binding.encodeTxtCurPageCount.post(()->{
                   binding.encodeTxtCurPageCount.setVisibility(VISIBLE);
                });
            } catch (Exception e){
                Log.d("Error", "getTxtMetaData: "+e);
            }
            binding.encodeTxtName.post(() -> {
                binding.encodeTxtName.setText(TxtName);
            });
        }).start();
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
    public void initResultLauncher(){
        resultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), o -> {
            try {
                staticReferenceUri =  o.getData().getData();
                binding.encodeTxtViewer.fromUri(staticReferenceUri).defaultPage(0)
                        .enableSwipe(true)
                        .swipeHorizontal(true)
                        .enableDoubletap(true)
                        .pageFitPolicy(FitPolicy.WIDTH)
                        .pageSnap(true)
                        .pageFling(true)
                        .enableAnnotationRendering(false)
                        .nightMode(true)
                        .onPageChange((page, pageCount) -> {
                            int tempInt = binding.encodeTxtViewer.getCurrentPage()+1;
                            binding.encodeTxtPages.setText(String.format("%d Pages",pageCount));
                            binding.encodeTxtCurPageCount.setText(String.format("Page: %d / %d",tempInt,pageCount));
                        })
                        .load();
            } catch (Exception e) {
                Log.d("error", e.toString());
                Toast.makeText(getContext(), "No Img Selected", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onStop() {
        super.onStop();
        preferences.edit().putString("LastFragment","encodeTxt").apply();
    }
}