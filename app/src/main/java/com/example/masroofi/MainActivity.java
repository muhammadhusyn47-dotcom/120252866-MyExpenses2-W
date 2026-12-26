package com.example.masroofi;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.masroofi.databinding.ActivityMainBinding;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private ExpenseDatabase db;
    private CategoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = ExpenseDatabase.getInstance(this);

        setupRecyclerView();

        db.categoryDao().getCategoriesWithTotal().observe(this, categories -> {
            adapter.setCategories(categories);
        });

        db.expenseDao().getTotalExpenses().observe(this, total -> {
            double totalVal = total != null ? total : 0.0;
            String formattedTotal;
            if (totalVal == (long) totalVal) {
                formattedTotal = String.format(Locale.US, "%d", (long) totalVal);
            } else {
                formattedTotal = String.format(Locale.US, "%.2f", totalVal);
            }
            setTitle("Total: " + formattedTotal);
        });

        binding.btnAddCategory.setOnClickListener(v -> addCategory());
    }

    private void setupRecyclerView() {
        adapter = new CategoryAdapter(
                category -> {
                    Intent intent = new Intent(MainActivity.this, ExpensesActivity.class);
                    intent.putExtra(ExpensesActivity.EXTRA_CATEGORY_ID, category.getId());
                    intent.putExtra(ExpensesActivity.EXTRA_CATEGORY_NAME, category.getName());
                    startActivity(intent);
                },
                category -> showDeleteDialog(category)
        );
        binding.rvCategories.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCategories.setAdapter(adapter);
    }

    private void addCategory() {
        String name = binding.etCategoryName.getText().toString().trim();
        String budgetStr = binding.etCategoryBudget.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            binding.etCategoryName.setError("يرجى إدخال اسم التصنيف");
            return;
        }

        if (TextUtils.isEmpty(budgetStr)) {
            binding.etCategoryBudget.setError("يرجى إدخال الميزانية");
            return;
        }

        double budget;
        try {
            budget = Double.parseDouble(budgetStr);
        } catch (NumberFormatException e) {
            binding.etCategoryBudget.setError("الميزانية غير صحيحة");
            return;
        }

        Category category = new Category(name, budget);

        ExpenseDatabase.databaseWriteExecutor.execute(() -> {
            db.categoryDao().insert(category);
        });

        binding.etCategoryName.setText("");
        binding.etCategoryBudget.setText("");
    }

    private void showDeleteDialog(CategoryTotal category) {
        new AlertDialog.Builder(this)
                .setTitle("تأكيد الحذف")
                .setMessage("هل أنت تأكد من حذف هذا التصنيف؟ ستحذف جميع مصاريفه تلقائياً.")
                .setPositiveButton("حذف", (dialog, which) -> {
                    ExpenseDatabase.databaseWriteExecutor.execute(() -> {
                        db.categoryDao().deleteById(category.getId());
                    });
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }
}
