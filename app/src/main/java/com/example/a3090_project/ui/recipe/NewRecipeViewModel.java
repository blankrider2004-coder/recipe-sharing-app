package com.example.a3090_project.ui.recipe;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class NewRecipeViewModel extends ViewModel{

    private final MutableLiveData<String> mText;

    public NewRecipeViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("This is the New Recipe fragment");
    }

    public LiveData<String> getText() {
        return mText;
    }

}
