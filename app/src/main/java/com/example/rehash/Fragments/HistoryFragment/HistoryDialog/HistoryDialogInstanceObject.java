package com.example.rehash.Fragments.HistoryFragment.HistoryDialog;

public class HistoryDialogInstanceObject {
    private String RehashChunks;
    private boolean isClicked = false;

    public boolean isClicked() {
        return isClicked;
    }

    public void setClicked(boolean clicked) {
        isClicked = clicked;
    }

    public String getRehashChunks() {
        return RehashChunks;
    }

    public void setRehashChunks(String rehashChunks) {
        RehashChunks = rehashChunks;
    }

    public HistoryDialogInstanceObject(String rehashChunks) {
        RehashChunks = rehashChunks;
    }
}
