package com.example.masroofi;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.masroofi.databinding.ActivityExpensesBinding;

public class ExpensesActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY_ID = "CATEGORY_ID";
    public static final String EXTRA_CATEGORY_NAME = "CATEGORY_NAME";

    private ActivityExpensesBinding binding;
    private ExpenseDatabase db;
    private ExpenseAdapter adapter;
    private int categoryId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityExpensesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        categoryId = getIntent().getIntExtra(EXTRA_CATEGORY_ID, -1);
        String categoryName = getIntent().getStringExtra(EXTRA_CATEGORY_NAME);

        if (categoryName != null) {
            setTitle(categoryName);
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = ExpenseDatabase.getInstance(this);

        setupRecyclerView();

        db.expenseDao().getByCategory(categoryId).observe(this, expenses -> {
            adapter.setExpenses(expenses);
        });

        binding.btnAddExpense.setOnClickListener(v -> addExpense());
    }

    private void setupRecyclerView() {
        adapter = new ExpenseAdapter(expense -> showDeleteDialog(expense));
        binding.rvExpenses.setLayoutManager(new LinearLayoutManager(this));
        binding.rvExpenses.setAdapter(adapter);
    }

    private void addExpense() {
        String title = binding.etExpenseTitle.getText().toString().trim();
        String amountStr = binding.etExpenseAmount.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            binding.etExpenseTitle.setError("يرجى إدخال وصف المصروف");
            return;
        }

        if (TextUtils.isEmpty(amountStr)) {
            binding.etExpenseAmount.setError("يرجى إدخال المبلغ");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            binding.etExpenseAmount.setError("المبلغ غير صحيح");
            return;
        }

        long createdAt = System.currentTimeMillis();
        Expense expense = new Expense(categoryId, title, amount, createdAt);

        ExpenseDatabase.databaseWriteExecutor.execute(() -> {
            db.expenseDao().insert(expense);
        });

        binding.etExpenseTitle.setText("");
        binding.etExpenseAmount.setText("");
    }

    private void showDeleteDialog(Expense expense) {
        new AlertDialog.Builder(this)
                .setTitle("تأكيد الحذف")
                .setMessage("هل أنت تأكد من حذف هذا المصروف؟")
                .setPositiveButton("حذف", (dialog, which) -> {
                    ExpenseDatabase.databaseWriteExecutor.execute(() -> {
                        db.expenseDao().delete(expense);
                    });
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
