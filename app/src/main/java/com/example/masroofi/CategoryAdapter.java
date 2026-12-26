package com.example.masroofi;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.masroofi.databinding.ItemCategoryBinding;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    public interface OnCategoryClickListener {
        void onCategoryClick(CategoryTotal category);
    }

    public interface OnCategoryLongClickListener {
        void onCategoryLongClick(CategoryTotal category);
    }

    private List<CategoryTotal> categoryList = new ArrayList<>();
    private final OnCategoryClickListener clickListener;
    private final OnCategoryLongClickListener longClickListener;

    public CategoryAdapter(OnCategoryClickListener clickListener, OnCategoryLongClickListener longClickListener) {
        this.clickListener = clickListener;
        this.longClickListener = longClickListener;
    }

    public void setCategories(List<CategoryTotal> categories) {
        this.categoryList = categories != null ? categories : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategoryBinding binding = ItemCategoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CategoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        CategoryTotal category = categoryList.get(position);
        holder.bind(category, clickListener, longClickListener);
    }

    @Override
    public int getItemCount() {
        return categoryList.size();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        private final ItemCategoryBinding binding;

        public CategoryViewHolder(@NonNull ItemCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(CategoryTotal category, OnCategoryClickListener clickListener, OnCategoryLongClickListener longClickListener) {
            binding.tvCategoryName.setText(category.getName());

            String totalStr = formatAmount(category.getTotal());
            String budgetStr = formatAmount(category.getBudget());
            binding.tvCategoryTotalBudget.setText(totalStr + " / " + budgetStr);

            if (category.getTotal() > category.getBudget()) {
                binding.tvCategoryTotalBudget.setTextColor(Color.RED);
            } else {
                binding.tvCategoryTotalBudget.setTextColor(Color.parseColor("#333333"));
            }

            itemView.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onCategoryClick(category);
                }
            });

            itemView.setOnLongClickListener(v -> {
                if (longClickListener != null) {
                    longClickListener.onCategoryLongClick(category);
                }
                return true;
            });
        }

        private static String formatAmount(double value) {
            if (value == (long) value) {
                return String.format(java.util.Locale.US, "%d", (long) value);
            } else {
                return String.format(java.util.Locale.US, "%.2f", value);
            }
        }
    }
}
