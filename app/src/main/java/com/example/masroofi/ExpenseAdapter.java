package com.example.masroofi;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.masroofi.databinding.ItemExpenseBinding;

import java.util.ArrayList;
import java.util.List;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    public interface OnExpenseLongClickListener {
        void onExpenseLongClick(Expense expense);
    }

    private List<Expense> expenseList = new ArrayList<>();
    private final OnExpenseLongClickListener longClickListener;

    public ExpenseAdapter(OnExpenseLongClickListener longClickListener) {
        this.longClickListener = longClickListener;
    }

    public void setExpenses(List<Expense> expenses) {
        this.expenseList = expenses != null ? expenses : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemExpenseBinding binding = ItemExpenseBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ExpenseViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = expenseList.get(position);
        holder.bind(expense, longClickListener);
    }

    @Override
    public int getItemCount() {
        return expenseList.size();
    }

    static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        private final ItemExpenseBinding binding;

        public ExpenseViewHolder(@NonNull ItemExpenseBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Expense expense, OnExpenseLongClickListener longClickListener) {
            binding.tvExpenseTitle.setText(expense.getTitle());
            binding.tvExpenseAmount.setText(formatAmount(expense.getAmount()));

            itemView.setOnLongClickListener(v -> {
                if (longClickListener != null) {
                    longClickListener.onExpenseLongClick(expense);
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
