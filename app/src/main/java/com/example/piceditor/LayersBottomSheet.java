package com.example.piceditor;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.piceditor.R;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import java.util.ArrayList;
import java.util.Collections;

public class LayersBottomSheet extends BottomSheetDialogFragment {

    public class ItemTouchHelperCallback extends ItemTouchHelper.Callback {
        private final ItemTouchHelperAdapter adapter;

        public ItemTouchHelperCallback(ItemTouchHelperAdapter adapter) {
            this.adapter = adapter;
        }

        @Override
        public int getMovementFlags(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder) {
            int dragFlags = ItemTouchHelper.UP | ItemTouchHelper.DOWN;
            return makeMovementFlags(dragFlags, 0);
        }

        @Override
        public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
            return adapter.onItemMove(viewHolder.getAdapterPosition(), target.getAdapterPosition());
        }

        @Override
        public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
            adapter.onItemDismiss(viewHolder.getAdapterPosition());
        }
    }

    private Context context;
    private ArrayList<View> arrayList;
    private ConstraintLayout canvasLayout;

    public LayersBottomSheet(Context context, ArrayList<View> arrayList, ConstraintLayout canvasLayout) {
        this.context = context;
        this.arrayList = arrayList;
        this.canvasLayout = canvasLayout;
    }

    @SuppressLint("RestrictedApi")
    @Override
    public void setupDialog(Dialog dialog, int style) {
        super.setupDialog(dialog, style);
        setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.layers, container);

        RecyclerView recyclerView = view.findViewById(R.id.layersRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        YourCustomAdapter adapter = new YourCustomAdapter(arrayList);
        recyclerView.setAdapter(adapter);

        // Set up the ItemTouchHelper
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelperCallback(adapter));
        itemTouchHelper.attachToRecyclerView(recyclerView);

        ((Button) view.findViewById(R.id.btnHide)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                for (int i = arrayList.size()-1; i >= 0; i--) {
                    View view1 = arrayList.get(i);
                    view1.bringToFront();
                }

                dismiss();
            }
        });

        return view;
    }

    class YourCustomAdapter extends RecyclerView.Adapter<YourCustomAdapter.CustomViewHolder> implements ItemTouchHelperAdapter {
        private ArrayList<View> itemList;

        public YourCustomAdapter(ArrayList<View> itemList) {
            this.itemList = itemList;
        }

        @NonNull
        @Override
        public CustomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new CustomViewHolder(LayoutInflater.from(context).inflate(R.layout.layers_item, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull CustomViewHolder holder, int position) {
            if (itemList.get(position) instanceof TextView) {
                holder.textView.setVisibility(View.VISIBLE);
                holder.textView.setText(((TextView) itemList.get(position)).getText().toString());
                holder.textView.setTextColor(((TextView) itemList.get(position)).getCurrentTextColor());
                holder.textView.setTypeface(((TextView) itemList.get(position)).getTypeface());
            } else {
                holder.imageView.setVisibility(View.VISIBLE);
                holder.imageView.setImageDrawable(((ImageView) itemList.get(position)).getDrawable());
            }
        }

        @Override
        public int getItemCount() {
            return itemList.size();
        }

        @Override
        public boolean onItemMove(int fromPosition, int toPosition) {
            if (fromPosition < toPosition) {
                for (int i = fromPosition; i < toPosition; i++) {
                    Collections.swap(itemList, i, i + 1);
                }
            } else {
                for (int i = fromPosition; i > toPosition; i--) {
                    Collections.swap(itemList, i, i - 1);
                }
            }
            notifyItemMoved(fromPosition, toPosition);
            return true;
        }

        @Override
        public void onItemDismiss(int position) {
            // Handle item swiping if needed
        }

        class CustomViewHolder extends RecyclerView.ViewHolder {
            TextView textView;
            ImageView imageView;

            public CustomViewHolder(@NonNull View itemView) {
                super(itemView);
                textView = itemView.findViewById(R.id.txt);
                imageView = itemView.findViewById(R.id.img);
            }
        }
    }

    public interface ItemTouchHelperAdapter {
        boolean onItemMove(int fromPosition, int toPosition);
        void onItemDismiss(int position);
    }
}
