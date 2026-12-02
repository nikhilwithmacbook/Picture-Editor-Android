package com.example.piceditor;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;
import java.util.HashMap;

import yuku.ambilwarna.AmbilWarnaDialog;

public class TextOptionsBottomSheetDialogFragment extends BottomSheetDialogFragment {

    EditingFragment editingFragment;
    String tag;
    View rootView;
    Activity activity;
    FragmentManager fragmentManager;

    int currentID;
    int color = Color.BLACK;
    ConstraintLayout canvasLayout;
    float dX;
    float dY;
    ArrayList<HashMap<String, Object>> list;
    String texts;
    ArrayList<View> canvasViews;

    public TextOptionsBottomSheetDialogFragment(EditingFragment editingFragment, String tag, View rootView, Activity activity, FragmentManager fragmentManager,
                                                int textViewCounter, int currentID, int color, ConstraintLayout canvasLayout, float dX, float dY,
                                                ArrayList<HashMap<String, Object>> list, String texts, ArrayList<View> canvasViews){
        this.editingFragment=editingFragment;
        this.tag=tag;
        this.rootView=rootView;
        this.activity=activity;
        this.fragmentManager=fragmentManager;
//        this.textViewCounter = textViewCounter;
        this.canvasViews = canvasViews;
        this.currentID = currentID;
        this.color = color;
        this.canvasLayout = canvasLayout;
        this.dX = dX;
        this.dY = dY;
        this.list = list;
        this.texts = texts;
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View addingLayout = inflater.inflate(R.layout.add_edit_text, container, false);

        if (tag=="pre"){

            boolean isBold = false, isItalic = false;

            TextView textView = new TextView(getContext());
            textView.setTextColor(color);

            String textViewId = "textView_" + list.size();
            textView.setId(list.size());
            HashMap<String, Object> hashMap = new HashMap<>();
            hashMap.put("id",textViewId);
            hashMap.put("textview",textView);
            hashMap.put("isBold",isBold);
            hashMap.put("isItalic",isItalic);
            list.add(hashMap);

            Log.d("fulldebugging", textViewId+" id");

            textView.setText(texts);
            textView.setTextSize(16);
            textView.setPadding(16, 16, 16, 16);
            textView.setGravity(Gravity.CENTER);

            canvasLayout.addView(textView);
            canvasViews.add(textView);

            textView.setOnClickListener(new DoubleTapClickListener(new Runnable() {
                @Override
                public void run() {
                    textView.bringToFront();
                    currentID = Integer.parseInt(hashMap.get("id").toString().replace("textView_",""));
                    Log.d("fulldebugging", currentID+" ci");
                    editingFragment.currentID = Integer.parseInt(hashMap.get("id").toString().replace("textView_",""));
                    editingFragment.type = "text";
                    ((LinearLayout) activity.findViewById(R.id.controls)).setVisibility(View.VISIBLE);
                    ((HorizontalScrollView)activity.findViewById(R.id.scroll)).setVisibility(View.GONE);
                    ((ScrollView)activity.findViewById(R.id.controlsScroll)).setVisibility(View.VISIBLE);
                    ((ConstraintLayout)activity.findViewById(R.id.textUpdation)).setVisibility(View.VISIBLE);

                    TextView textView = (TextView) list.get(currentID).get("textview");
                    EditText edtAddText = activity.findViewById(R.id.edtAddEditText);
                    edtAddText.setText(textView.getText().toString());
                    Button btnPickColour = activity.findViewById(R.id.btnSelectTextColour);
                    CheckBox bold = activity.findViewById(R.id.checkBold);
                    CheckBox italic = activity.findViewById(R.id.checkItalic);
                    bold.setChecked((Boolean) list.get(currentID).get("isBold"));
                    italic.setChecked((Boolean) list.get(currentID).get("isItalic"));
                    btnPickColour.setBackgroundColor(color);
                    btnPickColour.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            AmbilWarnaDialog ambilWarnaDialog = new AmbilWarnaDialog(activity, Color.BLACK, new AmbilWarnaDialog.OnAmbilWarnaListener() {
                                @Override
                                public void onCancel(AmbilWarnaDialog dialog) {

                                }

                                @Override
                                public void onOk(AmbilWarnaDialog dialog, int color1) {
                                    color = color1;
                                    btnPickColour.setBackgroundColor(color1);
                                    Editing2.color = color1;
                                }
                            });
                            ambilWarnaDialog.show();
                        }
                    });

                }
            }, new Runnable() {
                @Override
                public void run() {
                    currentID = Integer.parseInt(hashMap.get("id").toString().replace("textView_",""));
                    editingFragment.currentID = Integer.parseInt(hashMap.get("id").toString().replace("textView_",""));
                    editingFragment.type = "text";
//                    TextOptionsBottomSheetDialogFragment bottomSheetFragment = new TextOptionsBottomSheetDialogFragment(editingFragment, textView.getText().toString(),rootView,activity,fragmentManager, list.size(), currentID, color, canvasLayout, dX, dY, list, texts);
//                    bottomSheetFragment.show(fragmentManager, textView.getText().toString());
                }
            }));

            textView.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    switch (motionEvent.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            // Capture initial touch coordinates
                            dX = view.getX() - motionEvent.getRawX();
                            dY = view.getY() - motionEvent.getRawY();
                            break;
                        case MotionEvent.ACTION_MOVE:
                            // Calculate new position of the TextView based on touch movement
                            float newX = motionEvent.getRawX() + dX;
                            float newY = motionEvent.getRawY() + dY;

                            // Ensure the TextView stays within the canvas
                            newX = Math.max(0, newX);
                            newX = Math.min(canvasLayout.getWidth() - view.getWidth(), newX);
                            newY = Math.max(0, newY);
                            newY = Math.min(canvasLayout.getHeight() - view.getHeight(), newY);

                            // Set the new position of the TextView
                            view.setX(newX);
                            view.setY(newY);
                            break;
                        default:
                            return false;
                    }
                    // Return false to allow the click event to propagate
                    return false;
                }
            });

//            textViewCounter++;

//            Log.d("fulldebugging", textViewCounter+" tvc");

            dismiss();

        } else if (tag=="add"){

            EditText edtAddText = addingLayout.findViewById(R.id.edtAddEditText);
            Button btnPickColour = addingLayout.findViewById(R.id.btnSelectTextColour);
            Button btnAddText = addingLayout.findViewById(R.id.btnDone);
            CheckBox bold = addingLayout.findViewById(R.id.checkBold);
            CheckBox italic = addingLayout.findViewById(R.id.checkItalic);
            btnPickColour.setBackgroundColor(color);
            btnPickColour.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    AmbilWarnaDialog ambilWarnaDialog = new AmbilWarnaDialog(getContext(), Color.BLACK, new AmbilWarnaDialog.OnAmbilWarnaListener() {
                        @Override
                        public void onCancel(AmbilWarnaDialog dialog) {

                        }

                        @Override
                        public void onOk(AmbilWarnaDialog dialog, int color1) {
                            color = color1;
                            btnPickColour.setBackgroundColor(color1);
                            Editing2.color = color1;
                        }
                    });
                    ambilWarnaDialog.show();
                }
            });

            btnAddText.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    boolean isBold = false, isItalic = false;

                    TextView textView = new TextView(getContext());
                    textView.setTextColor(color);
                    if (bold.isChecked() && italic.isChecked()){
                        textView.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD_ITALIC));
                        isBold = true;
                        isItalic = true;
                    }else if (bold.isChecked() && !italic.isChecked()){
                        textView.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));
                        isBold = true;
                        isItalic = false;
                    }else if (!bold.isChecked() && italic.isChecked()){
                        textView.setTypeface(Typeface.defaultFromStyle(Typeface.ITALIC));
                        isBold = false;
                        isItalic = true;
                    }
                    String textViewId = "textView_" + list.size();
                    textView.setId(list.size());
                    HashMap<String, Object> hashMap = new HashMap<>();
                    hashMap.put("id",textViewId);
                    hashMap.put("textview",textView);
                    hashMap.put("isBold",isBold);
                    hashMap.put("isItalic",isItalic);
                    list.add(hashMap);

                    Log.d("fulldebugging", textViewId+" id");

                    textView.setText(edtAddText.getText().toString());
                    textView.setTextSize(16);
                    textView.setPadding(16, 16, 16, 16);
                    textView.setGravity(Gravity.CENTER);

                    canvasLayout.addView(textView);
                    canvasViews.add(textView);

                    textView.setOnClickListener(new DoubleTapClickListener(new Runnable() {
                        @Override
                        public void run() {
                            textView.bringToFront();
                            currentID = Integer.parseInt(hashMap.get("id").toString().replace("textView_",""));
                            Log.d("fulldebugging", currentID+" ci");
                            editingFragment.currentID = Integer.parseInt(hashMap.get("id").toString().replace("textView_",""));
                            editingFragment.type = "text";
                            ((LinearLayout) activity.findViewById(R.id.controls)).setVisibility(View.VISIBLE);
                            ((HorizontalScrollView)activity.findViewById(R.id.scroll)).setVisibility(View.GONE);
                            ((ScrollView)activity.findViewById(R.id.controlsScroll)).setVisibility(View.VISIBLE);
                            ((ConstraintLayout)activity.findViewById(R.id.textUpdation)).setVisibility(View.VISIBLE);

                            TextView textView = (TextView) list.get(currentID).get("textview");
                            EditText edtAddText = activity.findViewById(R.id.edtAddEditText);
                            edtAddText.setText(textView.getText().toString());
                            Button btnPickColour = activity.findViewById(R.id.btnSelectTextColour);
                            CheckBox bold = activity.findViewById(R.id.checkBold);
                            CheckBox italic = activity.findViewById(R.id.checkItalic);
                            bold.setChecked((Boolean) list.get(currentID).get("isBold"));
                            italic.setChecked((Boolean) list.get(currentID).get("isItalic"));
                            btnPickColour.setBackgroundColor(color);
                            btnPickColour.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    AmbilWarnaDialog ambilWarnaDialog = new AmbilWarnaDialog(activity, Color.BLACK, new AmbilWarnaDialog.OnAmbilWarnaListener() {
                                        @Override
                                        public void onCancel(AmbilWarnaDialog dialog) {

                                        }

                                        @Override
                                        public void onOk(AmbilWarnaDialog dialog, int color1) {
                                            color = color1;
                                            btnPickColour.setBackgroundColor(color1);
                                        }
                                    });
                                    ambilWarnaDialog.show();
                                }
                            });

                        }
                    }, new Runnable() {
                        @Override
                        public void run() {
                            currentID = Integer.parseInt(hashMap.get("id").toString().replace("textView_",""));
                            editingFragment.currentID = Integer.parseInt(hashMap.get("id").toString().replace("textView_",""));
                            editingFragment.type = "text";
//                            TextOptionsBottomSheetDialogFragment bottomSheetFragment = new TextOptionsBottomSheetDialogFragment(editingFragment, textView.getText().toString(),rootView,activity,fragmentManager, list.size(), currentID, color, canvasLayout, dX, dY, list, texts);
//                            bottomSheetFragment.show(fragmentManager, textView.getText().toString());
                        }
                    }));

                    textView.setOnTouchListener(new View.OnTouchListener() {
                        @Override
                        public boolean onTouch(View view, MotionEvent motionEvent) {
                            switch (motionEvent.getActionMasked()) {
                                case MotionEvent.ACTION_DOWN:
                                    // Capture initial touch coordinates
                                    dX = view.getX() - motionEvent.getRawX();
                                    dY = view.getY() - motionEvent.getRawY();
                                    break;
                                case MotionEvent.ACTION_MOVE:
                                    // Calculate new position of the TextView based on touch movement
                                    float newX = motionEvent.getRawX() + dX;
                                    float newY = motionEvent.getRawY() + dY;

                                    // Ensure the TextView stays within the canvas
                                    newX = Math.max(0, newX);
                                    newX = Math.min(canvasLayout.getWidth() - view.getWidth(), newX);
                                    newY = Math.max(0, newY);
                                    newY = Math.min(canvasLayout.getHeight() - view.getHeight(), newY);

                                    // Set the new position of the TextView
                                    view.setX(newX);
                                    view.setY(newY);
                                    break;
                                default:
                                    return false;
                            }
                            // Return false to allow the click event to propagate
                            return false;
                        }
                    });

//                    textViewCounter++;

                    //Log.d("fulldebugging", textViewCounter+" tvc");

                    dismiss();
                }
            });

        }

        return addingLayout;
    }

    public class DoubleTapClickListener implements View.OnClickListener {
        private static final long DOUBLE_TAP_TIME_DELTA = 500;
        private long lastClickTime = 0;
        private Runnable onSingleClick;
        private Runnable onDoubleTap;

        public DoubleTapClickListener(Runnable onSingleClick, Runnable onDoubleTap) {
            this.onSingleClick = onSingleClick;
            this.onDoubleTap = onDoubleTap;
        }

        @Override
        public void onClick(View v) {
            long clickTime = System.currentTimeMillis();

            if (clickTime - lastClickTime < DOUBLE_TAP_TIME_DELTA) {
                // Double tap detected
                if (onDoubleTap != null) {
                    onDoubleTap.run();
                }
            } else {
                // Single tap
                if (onSingleClick != null) {
                    onSingleClick.run();
                }
            }

            lastClickTime = clickTime;
        }
    }

}
