package com.example.rehash.Methods;

import android.net.Uri;
import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.time.LocalDateTime;
import java.util.List;

public class RehashInstanceObject implements Parcelable {
    private String rehashName;
    private String rehashType;
    private LocalDateTime rehashTimestamp;
    private Uri originalFile;
    private Uri outputFile;
    private String rehashKey;
    private int charCount;
    private List<String> rehashChunks;

    public RehashInstanceObject(String rehashName, String rehashType, LocalDateTime rehashTimestamp, Uri originalFile, Uri outputFile, String rehashKey, int charCount, List<String> rehashChunks) {
        this.rehashName = rehashName;
        this.rehashType = rehashType;
        this.rehashTimestamp = rehashTimestamp;
        this.originalFile = originalFile;
        this.outputFile = outputFile;
        this.rehashKey = rehashKey;
        this.charCount = charCount;
        this.rehashChunks = rehashChunks;
    }
    protected RehashInstanceObject(Parcel parcel){
        rehashChunks = parcel.createStringArrayList();
    }

    public static final Creator<RehashInstanceObject> CREATOR = new Creator<RehashInstanceObject>() {
        @Override
        public RehashInstanceObject createFromParcel(Parcel in) {
            return new RehashInstanceObject(in);
        }

        @Override
        public RehashInstanceObject[] newArray(int size) {
            return new RehashInstanceObject[size];
        }
    };

    public String getRehashName() {
        return rehashName;
    }

    public void setRehashName(String rehashName) {
        this.rehashName = rehashName;
    }

    public String getRehashType() {
        return rehashType;
    }

    public void setRehashType(String rehashType) {
        this.rehashType = rehashType;
    }

    public LocalDateTime getRehashTimestamp() {
        return rehashTimestamp;
    }

    public void setRehashTimestamp(LocalDateTime rehashTimestamp) {
        this.rehashTimestamp = rehashTimestamp;
    }

    public Uri getOriginalFile() {
        return originalFile;
    }

    public void setOriginalFile(Uri originalFile) {
        this.originalFile = originalFile;
    }

    public Uri getOutputFile() {
        return outputFile;
    }

    public void setOutputFile(Uri outputFile) {
        this.outputFile = outputFile;
    }

    public String getRehashKey() {
        return rehashKey;
    }

    public void setRehashKey(String rehashKey) {
        this.rehashKey = rehashKey;
    }

    public int getCharCount() {
        return charCount;
    }

    public void setCharCount(int charCount) {
        this.charCount = charCount;
    }

    public List<String> getRehashChunks() {
        return rehashChunks;
    }

    public void setRehashChunks(List<String> rehashChunks) {
        this.rehashChunks = rehashChunks;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(rehashName);
        dest.writeString(rehashType);
        dest.writeString(rehashTimestamp.toString());
        dest.writeString(originalFile.getPath());
        dest.writeString(outputFile.getPath());
        dest.writeString(rehashKey);
        dest.writeInt(charCount);
        dest.writeStringList(rehashChunks);
    }
}
