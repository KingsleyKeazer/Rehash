package com.example.rehash.Fragments.HistoryFragment;

import androidx.lifecycle.ViewModel;

public class HistoryViewModel extends ViewModel {
    boolean isList = true;
    boolean isReversed = true;

    public void setList(boolean list) {
        isList = list;
    }

    public void setReversed(boolean reversed) {
        isReversed = reversed;
    }
}