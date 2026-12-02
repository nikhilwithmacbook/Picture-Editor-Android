package com.example.piceditor;

import static android.Manifest.permission.READ_EXTERNAL_STORAGE;
import static android.Manifest.permission.WRITE_EXTERNAL_STORAGE;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.format.DateFormat;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContract;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.canhub.cropper.CropImageContract;
import com.canhub.cropper.CropImageContractOptions;
import com.canhub.cropper.CropImageOptions;
import com.canhub.cropper.CropImageView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.io.File;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

import yuku.ambilwarna.AmbilWarnaDialog;

public class Editing2 extends AppCompatActivity {

    CardView addTextCardView;
    Button btnClose;
    Button btnZoomIn;
    private ArrayList<Integer> savingList = new ArrayList<>();
    ViewPager2 viewPager;
    ArrayList<EditingFragment> fragmentList = new ArrayList<>();
    Button btnZoomOut;
    static int color = Color.BLACK;
    Button btnRotatePlus;
    Button btnRotateMinus;
    Button btnDelete;
    CardView addBackground;
    CardView addImage;
    CardView addBGColour;
    CardView saveImage;
    CardView layers;
    LinearLayout controls;

    private static ActivityResultLauncher<CropImageContractOptions> cropImage;

    private static ActivityResultLauncher<Intent> activityResultLauncher;
    private static final int WRITE_EXTERNAL_STORAGE_REQUEST = 101;
    private static final int READ_EXTERNAL_STORAGE_REQUEST = 102;

    private void checkAndRequestPermissions() {
        if (ContextCompat.checkSelfPermission(this, WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{WRITE_EXTERNAL_STORAGE},
                    WRITE_EXTERNAL_STORAGE_REQUEST);
        }
        if (ContextCompat.checkSelfPermission(this, READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{READ_EXTERNAL_STORAGE}, READ_EXTERNAL_STORAGE_REQUEST);
        }
    }

    private boolean checkStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return Environment.isExternalStorageManager();
        } else {
            int readcheck = ContextCompat.checkSelfPermission(getApplicationContext(), READ_EXTERNAL_STORAGE);
            int writecheck = ContextCompat.checkSelfPermission(getApplicationContext(), WRITE_EXTERNAL_STORAGE);
            return readcheck == PackageManager.PERMISSION_GRANTED && writecheck == PackageManager.PERMISSION_GRANTED;
        }
    }

    private void requestStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                Intent intent = new Intent();
                intent.setAction(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                intent.addCategory("android.intent.category.DEFAULT");
                intent.setData(Uri.parse("package:" + getApplicationContext().getPackageName()));
                activityResultLauncher.launch(intent);
            } catch (Exception e) {
                Intent intent = new Intent();
                intent.setAction(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                activityResultLauncher.launch(intent);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == WRITE_EXTERNAL_STORAGE_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            } else {
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editing2);
        //getSupportActionBar().setTitle("Editing");
        viewPager = findViewById(R.id.viewPager);

        activityResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
            @Override
            public void onActivityResult(ActivityResult result) {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        if (Environment.isExternalStorageManager()) {

                        } else {

                        }
                    }
                }
            }
        });

        checkAndRequestPermissions();
        if (!checkStoragePermission()) {
            requestStoragePermission();
        }

        addTextCardView = findViewById(R.id.addText);
        btnClose = findViewById(R.id.btnClose);
        btnZoomIn = findViewById(R.id.btnZoomIn);
        btnZoomOut = findViewById(R.id.btnZoomOut);
        btnRotatePlus = findViewById(R.id.btnRotatePlus);
        btnRotateMinus = findViewById(R.id.btnRotateMinus);
        btnDelete = findViewById(R.id.btnDelete);
        addBackground = findViewById(R.id.addBackground);
        addImage = findViewById(R.id.addImage);
        layers = findViewById(R.id.layers);
        addBGColour = findViewById(R.id.addBGColour);
        saveImage = findViewById(R.id.saveImage);
        controls = findViewById(R.id.controls);

        ArrayList<String> textList = getIntent().getStringArrayListExtra("texts");

        int pos = 0;

        for (String text : textList) {
            fragmentList.add(pos, new EditingFragment());
            fragmentList.get(pos).texts = text;
            pos++;
        }

        fragmentList.add(pos, new EditingFragment());

        viewPager.setUserInputEnabled(false);
        PagerAdapter adapter = new PagerAdapter(this, fragmentList);
        viewPager.setAdapter(adapter);

        TabLayout tabLayout = findViewById(R.id.tabLayout);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            for (String text : textList) {
                tab.setText((position + 1) + "");
            }
        }).attach();

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                controls.setVisibility(View.GONE);
                ((ScrollView) findViewById(R.id.controlsScroll)).setVisibility(View.GONE);
                showEditingTools();
                super.onPageSelected(position);
            }
        });

        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                controls.setVisibility(View.GONE);
                ((ScrollView) findViewById(R.id.controlsScroll)).setVisibility(View.GONE);
                showEditingTools();
                int currentItem = viewPager.getCurrentItem();
                Fragment currentFragment = getSupportFragmentManager().findFragmentByTag("f" + currentItem);
                if (currentFragment instanceof EditingFragment) {
                    EditingFragment fragmentTag = ((EditingFragment) currentFragment);
                    if (fragmentTag.type.equals("text")) {

                        ((ConstraintLayout) findViewById(R.id.textUpdation)).setVisibility(View.GONE);

                        TextView textView = (TextView) fragmentTag.list.get(fragmentTag.currentID).get("textview");
                        fragmentTag.canvasLayout.removeView(textView);
                        int postiontobeadded = fragmentTag.canvasViews.indexOf(textView);
                        fragmentTag.canvasViews.remove(textView);
                        EditText edtAddText = findViewById(R.id.edtAddEditText);
                        boolean isBold = false, isItalic = false;
                        textView.setTextColor(color);
                        CheckBox bold = findViewById(R.id.checkBold);
                        CheckBox italic = findViewById(R.id.checkItalic);
                        if (bold.isChecked() && italic.isChecked()) {
                            textView.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD_ITALIC));
                            isBold = true;
                            isItalic = true;
                        } else if (bold.isChecked() && !italic.isChecked()) {
                            textView.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));
                            isBold = true;
                            isItalic = false;
                        } else if (!bold.isChecked() && italic.isChecked()) {
                            textView.setTypeface(Typeface.defaultFromStyle(Typeface.ITALIC));
                            isBold = false;
                            isItalic = true;
                        }
                        String textViewId = "textView_" + fragmentTag.currentID;
                        textView.setId(fragmentTag.currentID);
                        HashMap<String, Object> hashMap = new HashMap<>();
                        hashMap.put("id", textViewId);
                        hashMap.put("textview", textView);
                        hashMap.put("isBold", isBold);
                        hashMap.put("isItalic", isItalic);

                        textView.setText(edtAddText.getText().toString());

                        fragmentTag.list.remove(fragmentTag.currentID);
                        fragmentTag.list.add(fragmentTag.currentID, hashMap);
                        fragmentTag.canvasViews.add(postiontobeadded, textView);
                        fragmentTag.canvasLayout.addView(textView);

                        textView.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                textView.bringToFront();
                                fragmentTag.currentID = Integer.parseInt(hashMap.get("id").toString().replace("textView_", ""));
                                fragmentTag.currentID = Integer.parseInt(hashMap.get("id").toString().replace("textView_", ""));
                                fragmentTag.type = "text";
                                textView.bringToFront();
                                ((LinearLayout) findViewById(R.id.controls)).setVisibility(View.VISIBLE);
                                ((HorizontalScrollView) findViewById(R.id.scroll)).setVisibility(View.GONE);
                                ((ScrollView) findViewById(R.id.controlsScroll)).setVisibility(View.VISIBLE);
                                ((ConstraintLayout) findViewById(R.id.textUpdation)).setVisibility(View.VISIBLE);
                            }
                        });

                        textView.setOnTouchListener(new View.OnTouchListener() {
                            @Override
                            public boolean onTouch(View view, MotionEvent motionEvent) {
                                switch (motionEvent.getActionMasked()) {
                                    case MotionEvent.ACTION_DOWN:
                                        // Capture initial touch coordinates
                                        fragmentTag.dX = view.getX() - motionEvent.getRawX();
                                        fragmentTag.dY = view.getY() - motionEvent.getRawY();
                                        break;
                                    case MotionEvent.ACTION_MOVE:
                                        // Calculate new position of the TextView based on touch movement
                                        float newX = motionEvent.getRawX() + fragmentTag.dX;
                                        float newY = motionEvent.getRawY() + fragmentTag.dY;

                                        // Ensure the TextView stays within the canvas
                                        newX = Math.max(0, newX);
                                        newX = Math.min(fragmentTag.canvasLayout.getWidth() - view.getWidth(), newX);
                                        newY = Math.max(0, newY);
                                        newY = Math.min(fragmentTag.canvasLayout.getHeight() - view.getHeight(), newY);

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

                    }
                }
            }
        });

        layers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                int currentItem = viewPager.getCurrentItem();
                Fragment currentFragment = getSupportFragmentManager().findFragmentByTag("f" + currentItem);
                if (currentFragment instanceof EditingFragment) {
                    EditingFragment fragmentTag = ((EditingFragment) currentFragment);

                    ArrayList<View> viewsList = new ArrayList<>();
                    for (int i = 0; i < fragmentTag.canvasLayout.getChildCount(); i++) {
                        View view2 = fragmentTag.canvasLayout.getChildAt(i);
                        viewsList.add(view2);
                    }
                    Collections.sort(viewsList, new Comparator<View>() {
                        @Override
                        public int compare(View view1, View view2) {
                            float elevation1 = view1.getElevation();
                            float elevation2 = view2.getElevation();
                            return Float.compare(elevation1, elevation2);
                        }
                    });
                    Collections.reverse(viewsList);

                    LayersBottomSheet bottomSheet = new LayersBottomSheet(Editing2.this, viewsList, fragmentTag.canvasLayout);
                    bottomSheet.show(getSupportFragmentManager(), "");
                }

            }
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int currentItem = viewPager.getCurrentItem();
                Fragment currentFragment = getSupportFragmentManager().findFragmentByTag("f" + currentItem);
                if (currentFragment instanceof EditingFragment) {
                    EditingFragment fragmentTag = ((EditingFragment) currentFragment);

                    if (fragmentTag.type.equals("text")) {

                        controls.setVisibility(View.GONE);
                        ((ScrollView) findViewById(R.id.controlsScroll)).setVisibility(View.GONE);
                        showEditingTools();
                        TextView textView = (TextView) fragmentTag.list.get(fragmentTag.currentID).get("textview");
                        fragmentTag.canvasLayout.removeView(textView);
                        fragmentTag.canvasViews.remove(textView);
                        fragmentTag.list.remove(fragmentTag.currentID);

                    } else {

                        controls.setVisibility(View.GONE);
                        ((ScrollView) findViewById(R.id.controlsScroll)).setVisibility(View.GONE);
                        showEditingTools();
                        ImageView imageView = (ImageView) fragmentTag.imagelist.get(fragmentTag.currentID).get("imageview");
                        fragmentTag.canvasLayout.removeView(imageView);
                        fragmentTag.canvasViews.remove(imageView);
                        fragmentTag.imagelist.remove(fragmentTag.currentID);

                    }
                }
            }
        });

        btnZoomIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int currentItem = viewPager.getCurrentItem();
                Fragment currentFragment = getSupportFragmentManager().findFragmentByTag("f" + currentItem);
                if (currentFragment instanceof EditingFragment) {
                    EditingFragment fragmentTag = ((EditingFragment) currentFragment);

                    if (fragmentTag.type.equals("text")) {
                        TextView textView = (TextView) fragmentTag.list.get(fragmentTag.currentID).get("textview");
                        float currentTextSize = textView.getTextSize();
                        currentTextSize *= 1.2f;
                        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, currentTextSize);
                    } else {

                        ImageView imageView = (ImageView) fragmentTag.imagelist.get(fragmentTag.currentID).get("imageview");
                        ViewGroup.LayoutParams params = imageView.getLayoutParams();
                        int newWidth = imageView.getWidth() + 30;
                        int newHeight = imageView.getHeight() + 30;

                        params.width = newWidth;
                        params.height = newHeight;
                        imageView.setLayoutParams(params);

                    }
                }
            }
        });

        ((CardView) findViewById(R.id.deleteFragment)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (fragmentList.size() != 0) {
                    AlertDialog.Builder alert = new AlertDialog.Builder(Editing2.this);
                    alert.setCancelable(false);
                    alert.setTitle("Are you sure?");
                    alert.setMessage("Do you want to delete the Image.");
                    alert.setNegativeButton("No", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            dialogInterface.cancel();
                        }
                    });
                    alert.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            int currentItem = viewPager.getCurrentItem();
                            fragmentList.remove(currentItem);
                            tabLayout.removeTabAt(currentItem);
                            adapter.notifyItemRemoved(currentItem);
                        }
                    });
                    alert.show();
                }
            }
        });

        btnZoomOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int currentItem = viewPager.getCurrentItem();
                Fragment currentFragment = getSupportFragmentManager().findFragmentByTag("f" + currentItem);
                if (currentFragment instanceof EditingFragment) {
                    EditingFragment fragmentTag = ((EditingFragment) currentFragment);

                    if (fragmentTag.type.equals("text")) {
                        TextView textView = (TextView) fragmentTag.list.get(fragmentTag.currentID).get("textview");
                        float currentTextSize = textView.getTextSize();
                        currentTextSize /= 1.2f;
                        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, currentTextSize);
                    } else {

                        ImageView imageView = (ImageView) fragmentTag.imagelist.get(fragmentTag.currentID).get("imageview");
                        ViewGroup.LayoutParams params = imageView.getLayoutParams();
                        int newWidth = imageView.getWidth() - 30;
                        int newHeight = imageView.getHeight() - 30;

                        params.width = newWidth;
                        params.height = newHeight;
                        imageView.setLayoutParams(params);

                    }
                }
            }
        });

        btnRotatePlus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int currentItem = viewPager.getCurrentItem();
                Fragment currentFragment = getSupportFragmentManager().findFragmentByTag("f" + currentItem);
                if (currentFragment instanceof EditingFragment) {
                    EditingFragment fragmentTag = ((EditingFragment) currentFragment);

                    if (fragmentTag.type.equals("text")) {
                        TextView textView = (TextView) fragmentTag.list.get(fragmentTag.currentID).get("textview");
                        textView.setRotation(textView.getRotation() + 15);
                    } else {
                        ImageView imageView = (ImageView) fragmentTag.imagelist.get(fragmentTag.currentID).get("imageview");
                        imageView.setRotation(imageView.getRotation() + 15);
                    }
                }
            }
        });

        btnRotateMinus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int currentItem = viewPager.getCurrentItem();
                Fragment currentFragment = getSupportFragmentManager().findFragmentByTag("f" + currentItem);
                if (currentFragment instanceof EditingFragment) {
                    EditingFragment fragmentTag = ((EditingFragment) currentFragment);

                    if (fragmentTag.type.equals("text")) {
                        TextView textView = (TextView) fragmentTag.list.get(fragmentTag.currentID).get("textview");
                        textView.setRotation(textView.getRotation() - 15);
                    } else {
                        ImageView imageView = (ImageView) fragmentTag.imagelist.get(fragmentTag.currentID).get("imageview");
                        imageView.setRotation(imageView.getRotation() - 15);
                    }
                }
            }
        });

        addTextCardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                int currentItem = viewPager.getCurrentItem();
                Fragment currentFragment = getSupportFragmentManager().findFragmentByTag("f" + currentItem);
                if (currentFragment instanceof EditingFragment) {
                    EditingFragment fragmentTag = ((EditingFragment) currentFragment);

                    TextOptionsBottomSheetDialogFragment bottomSheetFragment = new TextOptionsBottomSheetDialogFragment(fragmentTag, "add", null,
                            Editing2.this, getSupportFragmentManager(), fragmentTag.textViewCounter, fragmentTag.currentID, fragmentTag.color,
                            fragmentTag.canvasLayout, fragmentTag.dX, fragmentTag.dY, fragmentTag.list, fragmentTag.texts, fragmentTag.canvasViews);
                    bottomSheetFragment.show(getSupportFragmentManager(), "add");

                }

            }
        });

        addBackground.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent();
                intent.setType("image/*");
                intent.setAction(Intent.ACTION_GET_CONTENT);
                startActivityForResult(Intent.createChooser(intent, "Add Background"), 2);
            }
        });

        addImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent();
                intent.setType("image/*");
                intent.setAction(Intent.ACTION_GET_CONTENT);
                startActivityForResult(Intent.createChooser(intent, "Add Image"), 1);
            }
        });

        addBGColour.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AmbilWarnaDialog ambilWarnaDialog = new AmbilWarnaDialog(Editing2.this, Color.WHITE, new AmbilWarnaDialog.OnAmbilWarnaListener() {
                    @Override
                    public void onCancel(AmbilWarnaDialog dialog) {

                    }

                    @Override
                    public void onOk(AmbilWarnaDialog dialog, int color1) {

                        int currentItem = viewPager.getCurrentItem();
                        Fragment currentFragment = getSupportFragmentManager().findFragmentByTag("f" + currentItem);
                        if (currentFragment instanceof EditingFragment) {
                            EditingFragment fragmentTag = ((EditingFragment) currentFragment);
                            GradientDrawable drawable = new GradientDrawable();
                            drawable.setShape(GradientDrawable.RECTANGLE);
                            drawable.setColor(color1);
                            fragmentTag.canvasLayout.setBackground(drawable);
                        }

                    }
                });
                ambilWarnaDialog.show();
            }
        });

        saveImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int currentItem = ((ViewPager2) findViewById(R.id.viewPager)).getCurrentItem();
                Fragment currentFragment = getSupportFragmentManager().findFragmentByTag("f" + currentItem);
                if (currentFragment instanceof EditingFragment) {
                    EditingFragment fragmentTag = ((EditingFragment) currentFragment);

                    fragmentTag.canvasLayout.setDrawingCacheEnabled(true);
                    fragmentTag.canvasLayout.buildDrawingCache();
                    Bitmap bitmap = Bitmap.createBitmap(fragmentTag.canvasLayout.getDrawingCache());
                    fragmentTag.canvasLayout.setDrawingCacheEnabled(false);

                    try {
                        ContentResolver contentResolver = getContentResolver();
                        String folderName = "Pic Editor";

                        File picEditorFolder = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM), folderName);
                        if (!picEditorFolder.exists()) {
                            picEditorFolder.mkdirs();
                        }

                        String timeStamp = DateFormat.format("yyyyMMdd_HHmmss", new Date()).toString();
                        String imageFileName = "IMG_" + timeStamp + ".jpg";

                        ContentValues values = new ContentValues();
                        values.put(MediaStore.Images.Media.DISPLAY_NAME, imageFileName);
                        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                        values.put(MediaStore.Images.Media.DATE_ADDED, System.currentTimeMillis() / 1000);
                        values.put(MediaStore.Images.Media.DATE_TAKEN, System.currentTimeMillis());
                        values.put(MediaStore.Images.Media.DATA, picEditorFolder.getAbsolutePath() + File.separator + imageFileName);

                        contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

                        File imageFile = new File(picEditorFolder, imageFileName);
                        OutputStream os = contentResolver.openOutputStream(Uri.fromFile(imageFile));

                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, os);

                        os.close();

                        Toast.makeText(Editing2.this, "Saved!", Toast.LENGTH_SHORT).show();

                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }
            }
        });

        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < fragmentList.size(); i++) {
                    if (fragmentList.get(i).isVisible()) {
                        View layout = getLayoutInflater().inflate(R.layout.tab_view, null);
                        ImageView imageView = layout.findViewById(R.id.tab_icon);
                        imageView.setImageBitmap(fragmentList.get(i).captureScreenshot());
                        tabLayout.getTabAt(i).setCustomView(layout);
                    }
                }
                handler.postDelayed(this, 1);
            }
        }, 1);

        ((Button) findViewById(R.id.btnAddFragment)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AlertDialog.Builder alert = new AlertDialog.Builder(Editing2.this);
                alert.setCancelable(false);
                alert.setTitle("Enter Text");
                EditText editText = new EditText(Editing2.this);
                editText.setHint("Enter...");
                alert.setView(editText);
                alert.setNegativeButton("cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        dialogInterface.cancel();
                    }
                });
                alert.setPositiveButton("ok", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        EditingFragment editingFragment = new EditingFragment();
                        editingFragment.texts = editText.getText().toString();
                        fragmentList.add(editingFragment);
                        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
                            for (String text : textList) {
                                tab.setText((position + 1) + "");
                            }
                        }).attach();
                        viewPager.setCurrentItem(fragmentList.size() - 1);
                        int lastTabIndex = tabLayout.getTabCount() - 1;
                        tabLayout.selectTab(tabLayout.getTabAt(lastTabIndex));
                        adapter.notifyDataSetChanged();
                    }
                });
                alert.show();
            }
        });

        cropImage = registerForActivityResult(new CropImageContract(), new ActivityResultCallback<CropImageView.CropResult>() {
            @Override
            public void onActivityResult(CropImageView.CropResult result) {
                if (result.isSuccessful()) {
                    // Handle the successful result here.
                    Uri croppedUri = result.getUriContent();
                    try {
                        Bitmap originalBitmap = BitmapFactory.decodeStream(getContentResolver().openInputStream(croppedUri));

                        if (originalBitmap != null) {
                            int targetSize = 1080;

                            int width = originalBitmap.getWidth();
                            int height = originalBitmap.getHeight();
                            int x = 0;
                            int y = 0;

                            if (width > height) {
                                x = (width - height) / 2;
                                width = height;
                            } else if (height > width) {
                                y = (height - width) / 2;
                                height = width;
                            }

                            Bitmap croppedBitmap = Bitmap.createBitmap(originalBitmap, x, y, width, height);

                            Bitmap resizedBitmap = Bitmap.createScaledBitmap(croppedBitmap, targetSize, targetSize, false);

                            Drawable drawable = new BitmapDrawable(getResources(), resizedBitmap);

                            int currentItem = ((ViewPager2)findViewById(R.id.viewPager)).getCurrentItem();
                            Fragment currentFragment = getSupportFragmentManager().findFragmentByTag("f" + currentItem);
                            if (currentFragment instanceof EditingFragment) {
                                EditingFragment fragmentTag = ((EditingFragment) currentFragment);
                                fragmentTag.canvasLayout.setBackground(drawable);
                            }

                            originalBitmap = null;
                            croppedBitmap = null;
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    // Handle the error here.
                    Exception error = result.getError();
                }
            }
        });

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menuSaveAll) {
            AlertDialog.Builder alert = new AlertDialog.Builder(Editing2.this);
            alert.setCancelable(false);
            View layout = getLayoutInflater().inflate(R.layout.save_all, null);
            RecyclerView recyclerView = layout.findViewById(R.id.fragmentsRecycler);
            recyclerView.setLayoutManager(new LinearLayoutManager(Editing2.this));
            SaveAll adapter = new SaveAll(Editing2.this, fragmentList);
            ((Button) layout.findViewById(R.id.selectAll)).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    savingList = new ArrayList<>();
                    for (int i = 0; i < fragmentList.size(); i++) {
                        viewPager.setCurrentItem(i);
                        RecyclerView.ViewHolder viewHolder = recyclerView.findViewHolderForAdapterPosition(i);
                        if (viewHolder != null) {
                            SaveAll.CustomViewHolder yourViewHolder = (SaveAll.CustomViewHolder) viewHolder;
                            CheckBox checkBox = yourViewHolder.checkBox;
                            checkBox.setChecked(true);
                            savingList.add(i); // Corrected line
                        }
                    }
                    Set<Integer> set = new LinkedHashSet<>(savingList);
                    ArrayList<Integer> listWithoutDuplicates = new ArrayList<>(set);
                    savingList = listWithoutDuplicates;
                }
            });
            ((Button) layout.findViewById(R.id.deselectAll)).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    savingList = new ArrayList<>();

                    for (int i = 0; i < fragmentList.size(); i++) {

                        RecyclerView.ViewHolder viewHolder = recyclerView
                                .findViewHolderForAdapterPosition(i);

                        if (viewHolder != null) {
                            SaveAll.CustomViewHolder yourViewHolder = (SaveAll.CustomViewHolder) viewHolder;

                            CheckBox checkBox = yourViewHolder.checkBox;

                            checkBox.setChecked(false);

                        }

                    }

                }
            });
            recyclerView.setAdapter(adapter);
            alert.setView(layout);
            alert.setNegativeButton("cancel", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {
                    dialogInterface.cancel();
                }
            });
            alert.setPositiveButton("save", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {
                    if (!savingList.isEmpty()) {
                        int defaultItem = viewPager.getCurrentItem();
                        for (int a : savingList) {
                            viewPager.setCurrentItem(a);
                            Fragment currentFragment = getSupportFragmentManager().findFragmentByTag("f" + viewPager.getCurrentItem());
                            if (currentFragment instanceof EditingFragment) {
                                EditingFragment fragmentTag = ((EditingFragment) currentFragment);
                                saveImage(fragmentTag);
                            }
                        }
                        savingList = new ArrayList<>();
                        viewPager.setCurrentItem(defaultItem);
                        showNotification(Editing2.this,Editing2.this,"Saved!",
                                "All the selected images are saved inside the Pic Editor Folder present in DCIM.");
                        viewPager.setCurrentItem(0);
                    }
                }
            });
            alert.show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private static final String CHANNEL_ID = "peid"; // Unique channel ID

    public static void showNotification(Activity activity, Context context, String title, String message) {
        createNotificationChannel(context);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher_round) // Set the small icon for the notification
                .setContentTitle(title) // Set the title of the notification
                .setContentText(message) // Set the content text of the notification
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);

        // You can use a unique notification ID to update or cancel the notification if needed.
        int notificationId = 1;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 9);
                return;
            }
        }
        notificationManager.notify(notificationId, builder.build());
    }

    private static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Saved!";
            String description = "All the selected images are saved inside the Pic Editor Folder present in DCIM.";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;

            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    void saveImage(EditingFragment editingFragment){
        EditingFragment fragmentTag = editingFragment;

        fragmentTag.canvasLayout.setDrawingCacheEnabled(true);
        fragmentTag.canvasLayout.buildDrawingCache();
        Bitmap bitmap = Bitmap.createBitmap(fragmentTag.canvasLayout.getDrawingCache());
        fragmentTag.canvasLayout.setDrawingCacheEnabled(false);

        try {
            ContentResolver contentResolver = getContentResolver();
            String folderName = "Pic Editor";

            File picEditorFolder = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM), folderName);
            if (!picEditorFolder.exists()) {
                picEditorFolder.mkdirs();
            }

            String timeStamp = DateFormat.format("yyyyMMdd_HHmmss", new Date()).toString();
            String imageFileName = "IMG_" + timeStamp+ System.currentTimeMillis() + ".jpg";

            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, imageFileName);
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            values.put(MediaStore.Images.Media.DATE_ADDED, System.currentTimeMillis() / 1000);
            values.put(MediaStore.Images.Media.DATE_TAKEN, System.currentTimeMillis());
            values.put(MediaStore.Images.Media.DATA, picEditorFolder.getAbsolutePath() + File.separator + imageFileName);

            contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

            File imageFile = new File(picEditorFolder, imageFileName);
            OutputStream os = contentResolver.openOutputStream(Uri.fromFile(imageFile));

            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, os);

            os.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    class SaveAll extends RecyclerView.Adapter<SaveAll.CustomViewHolder> {

        private Context context;
        private ArrayList<EditingFragment> fragmentArrayList;

        public SaveAll(Context context, ArrayList<EditingFragment> fragmentArrayList){
            this.context = context;
            this.fragmentArrayList = fragmentArrayList;
        }

        @NonNull
        @Override
        public CustomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new CustomViewHolder(getLayoutInflater().inflate(R.layout.checkbox,parent,false));
        }

        @Override
        public void onBindViewHolder(@NonNull CustomViewHolder holder, @SuppressLint("RecyclerView") int position) {
            holder.checkBox.setText((position + 1) + "");
            holder.checkBox.setChecked(savingList.contains(position));
            holder.checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                    if (b) {
                        savingList.add(position);
                    } else {
                        savingList.remove((Integer) position);
                    }
                }
            });
        }

        @Override
        public int getItemCount() {
            return fragmentArrayList.size();
        }

        class CustomViewHolder extends RecyclerView.ViewHolder{
            CheckBox checkBox;
            public CustomViewHolder(@NonNull View itemView) {
                super(itemView);
                checkBox = itemView.findViewById(R.id.checkFragments);
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data!=null){
            if (requestCode==1) {

                int currentItem = ((ViewPager2)findViewById(R.id.viewPager)).getCurrentItem();
                Fragment currentFragment = getSupportFragmentManager().findFragmentByTag("f" + currentItem);
                if (currentFragment instanceof EditingFragment) {
                    EditingFragment fragmentTag = ((EditingFragment) currentFragment);

                    ImageView imageView = new ImageView(Editing2.this);
                    imageView.setImageURI(data.getData());
                    String imageViewId = "imageView_" + fragmentTag.imagelist.size();
                    imageView.setId(fragmentTag.imagelist.size());
                    HashMap<String, Object> hashMap = new HashMap<>();
                    hashMap.put("id",imageViewId);
                    hashMap.put("imageview",imageView);
                    fragmentTag.imagelist.add(hashMap);

                    imageView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            imageView.bringToFront();
                            fragmentTag.currentID = Integer.parseInt(hashMap.get("id").toString().replace("imageView_",""));
                            fragmentTag.type = "image";
                            ((ScrollView) findViewById(R.id.controlsScroll)).setVisibility(View.VISIBLE);
                            imageView.bringToFront();
                            ((LinearLayout) findViewById(R.id.controls)).setVisibility(View.VISIBLE);
                            hideEditingTools();
                            ((ConstraintLayout)findViewById(R.id.textUpdation)).setVisibility(View.GONE);
                        }
                    });

                    imageView.setOnTouchListener(new View.OnTouchListener() {
                        @Override
                        public boolean onTouch(View view, MotionEvent motionEvent) {
                            switch (motionEvent.getActionMasked()) {
                                case MotionEvent.ACTION_DOWN:
                                    // Capture initial touch coordinates
                                    fragmentTag.dX = view.getX() - motionEvent.getRawX();
                                    fragmentTag.dY = view.getY() - motionEvent.getRawY();
                                    break;
                                case MotionEvent.ACTION_MOVE:
                                    // Calculate new position of the TextView based on touch movement
                                    float newX = motionEvent.getRawX() + fragmentTag.dX;
                                    float newY = motionEvent.getRawY() + fragmentTag.dY;

                                    // Ensure the TextView stays within the canvas
                                    newX = Math.max(0, newX);
                                    newX = Math.min(fragmentTag.canvasLayout.getWidth() - view.getWidth(), newX);
                                    newY = Math.max(0, newY);
                                    newY = Math.min(fragmentTag.canvasLayout.getHeight() - view.getHeight(), newY);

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

                    fragmentTag.canvasLayout.addView(imageView);
                    fragmentTag.canvasViews.add(imageView);

                }

            }else if (requestCode == 2) {

                CropImageOptions options = new CropImageOptions();
                options.guidelines = CropImageView.Guidelines.ON;
                options.outputCompressFormat = Bitmap.CompressFormat.PNG;

                cropImage.launch(new CropImageContractOptions(data.getData(), options));

            }
        }
    }

    public class PagerAdapter extends FragmentStateAdapter {
        private final ArrayList<EditingFragment> fragmentArrayList;

        public PagerAdapter(@NonNull FragmentActivity fragmentActivity, ArrayList<EditingFragment> fragmentArrayList) {
            super(fragmentActivity);
            this.fragmentArrayList = fragmentArrayList;
        }

        @Override
        public Fragment createFragment(int position) {
            return fragmentArrayList.get(position);
        }

        @Override
        public int getItemCount() {
            return fragmentArrayList.size();
        }
    }

    public void showEditingTools(){
        ((HorizontalScrollView)findViewById(R.id.scroll)).setVisibility(View.VISIBLE);
    }

    public void hideEditingTools(){
        ((HorizontalScrollView)findViewById(R.id.scroll)).setVisibility(View.GONE);
    }

}
