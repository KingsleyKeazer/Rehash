package com.example.rehash.Fragments.HistoryFragment.HistoryRecyclerView;

import android.net.Uri;

import java.time.LocalDateTime;

public class HistoryObject {
    private Uri HistoryImage;
    private LocalDateTime HistoryTimestamp;
    private String HistoryName,HistoryType;
    private String HistoryCharPerPartition;
    private String HistoryRehashKey;

    public HistoryObject(Uri historyImage, LocalDateTime historyTimestamp, String historyName, String historyType, String historyCharPerPartition, String historyRehashKey) {
        HistoryImage = historyImage;
        HistoryTimestamp = historyTimestamp;
        HistoryName = historyName;
        HistoryType = historyType;
        HistoryCharPerPartition = historyCharPerPartition;
        HistoryRehashKey = historyRehashKey;
    }

    public Uri getHistoryImage() {
        return HistoryImage;
    }

    public void setHistoryImage(Uri historyImage) {
        HistoryImage = historyImage;
    }

    public LocalDateTime getHistoryTimestamp() {
        return HistoryTimestamp;
    }

    public void setHistoryTimestamp(LocalDateTime historyTimestamp) {
        HistoryTimestamp = historyTimestamp;
    }

    public String getHistoryName() {
        return HistoryName;
    }

    public void setHistoryName(String historyName) {
        HistoryName = historyName;
    }

    public String getHistoryType() {
        return HistoryType;
    }

    public void setHistoryType(String historyType) {
        HistoryType = historyType;
    }

    public String getHistoryCharPerPartition() {
        return HistoryCharPerPartition;
    }

    public void setHistoryCharPerPartition(String historyCharPerPartition) {
        HistoryCharPerPartition = historyCharPerPartition;
    }

    public String getHistoryRehashKey() {
        return HistoryRehashKey;
    }

    public void setHistoryRehashKey(String historyRehashKey) {
        HistoryRehashKey = historyRehashKey;
    }
}
