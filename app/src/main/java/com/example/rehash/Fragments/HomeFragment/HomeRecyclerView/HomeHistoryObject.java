package com.example.rehash.Fragments.HomeFragment.HomeRecyclerView;

import android.net.Uri;

public class HomeHistoryObject {
    private Uri HomeHistoryImage;
    private String HomeHistoryName,HomeHistoryType,HomeHistoryRehashKey;
    private int HomeHistoryCharPerPartition;
    private int HomeHistoryPartitionNumber;

    public HomeHistoryObject(Uri homeHistoryImage, String homeHistoryName, String homeHistoryType, String homeHistoryRehashKey, int homeHistoryCharPerPartition, int homeHistoryPartitionNumber) {
        HomeHistoryImage = homeHistoryImage;
        HomeHistoryName = homeHistoryName;
        HomeHistoryType = homeHistoryType;
        HomeHistoryRehashKey = homeHistoryRehashKey;
        HomeHistoryCharPerPartition = homeHistoryCharPerPartition;
        HomeHistoryPartitionNumber = homeHistoryPartitionNumber;
    }

    public Uri getHomeHistoryImage() {
        return HomeHistoryImage;
    }

    public void setHomeHistoryImage(Uri homeHistoryImage) {
        HomeHistoryImage = homeHistoryImage;
    }

    public String getHomeHistoryName() {
        return HomeHistoryName;
    }

    public void setHomeHistoryName(String homeHistoryName) {
        HomeHistoryName = homeHistoryName;
    }

    public String getHomeHistoryType() {
        return HomeHistoryType;
    }

    public void setHomeHistoryType(String homeHistoryType) {
        HomeHistoryType = homeHistoryType;
    }

    public String getHomeHistoryRehashKey() {
        return HomeHistoryRehashKey;
    }

    public void setHomeHistoryRehashKey(String homeHistoryRehashKey) {
        HomeHistoryRehashKey = homeHistoryRehashKey;
    }

    public int getHomeHistoryCharPerPartition() {
        return HomeHistoryCharPerPartition;
    }

    public void setHomeHistoryCharPerPartition(int homeHistoryCharPerPartition) {
        HomeHistoryCharPerPartition = homeHistoryCharPerPartition;
    }

    public int getHomeHistoryPartitionNumber() {
        return HomeHistoryPartitionNumber;
    }

    public void setHomeHistoryPartitionNumber(int homeHistoryPartitionNumber) {
        HomeHistoryPartitionNumber = homeHistoryPartitionNumber;
    }
}
