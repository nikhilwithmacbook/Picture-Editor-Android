package com.example.piceditor;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;
import java.util.HashMap;

import yuku.ambilwarna.AmbilWarnaDialog;

public class EditingFragment extends Fragment {

     int textViewCounter = 0, currentID;
     String type = "text";
     int color = Color.BLACK;
     ConstraintLayout canvasLayout;
     float dX;
     float dY;
     ArrayList<HashMap<String, Object>> list = new ArrayList<>();
     ArrayList<HashMap<String, Object>> imagelist = new ArrayList<>();
    ArrayList<View> canvasViews = new ArrayList<>();
    String texts;

    public EditingFragment() {

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View layout = inflater.inflate(R.layout.fragment_editing, container, false);

        canvasLayout = layout.findViewById(R.id.canvas);

        ViewGroup.LayoutParams layoutParams = canvasLayout.getLayoutParams();
        layoutParams.width = 1080;
        layoutParams.height = 1080;
        canvasLayout.setLayoutParams(layoutParams);

        TextOptionsBottomSheetDialogFragment bottomSheetFragment = new TextOptionsBottomSheetDialogFragment(this, "pre",null, getActivity(), getActivity().getSupportFragmentManager(), textViewCounter, currentID, color, canvasLayout, dX, dY, list, texts, canvasViews);
        bottomSheetFragment.show(getActivity().getSupportFragmentManager(), "pre");

        return layout;
    }

    public Bitmap captureScreenshot() {
        canvasLayout.setDrawingCacheEnabled(true);
        canvasLayout.buildDrawingCache();
        Bitmap bitmap = Bitmap.createBitmap(canvasLayout.getDrawingCache());
        canvasLayout.setDrawingCacheEnabled(false);
        return bitmap;
    }

}