package com.example.expensetracker;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private ListView expenseListView;
    private TextView totalExpenseText;
    private Button addExpenseButton;
    private ArrayList<String> expenses;
    private ExpenseAdapter adapter;
    private ExpenseDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        expenseListView = findViewById(R.id.expenseListView);
        totalExpenseText = findViewById(R.id.totalExpenseText);
        addExpenseButton = findViewById(R.id.addExpenseButton);

        dbHelper = new ExpenseDatabaseHelper(this);
        loadExpenses();

        addExpenseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddExpenseDialog();
            }
        });
    }

    private void loadExpenses() {
        expenses = dbHelper.getAllExpenses();
        adapter = new ExpenseAdapter(this, expenses);
        expenseListView.setAdapter(adapter);
        updateTotalDisplay();
    }

    private void showAddExpenseDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_expense, null);
        builder.setView(dialogView);

        EditText nameEdit = dialogView.findViewById(R.id.expenseNameEdit);
        EditText amountEdit = dialogView.findViewById(R.id.expenseAmountEdit);
        Button saveButton = dialogView.findViewById(R.id.saveExpenseButton);

        AlertDialog dialog = builder.create();

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = nameEdit.getText().toString().trim();
                String amountStr = amountEdit.getText().toString().trim();
                if (!name.isEmpty() && !amountStr.isEmpty()) {
                    try {
                        double amount = Double.parseDouble(amountStr);
                        dbHelper.addExpense(name, amount);
                        loadExpenses();
                        dialog.dismiss();
                    } catch (NumberFormatException e) {
                        Toast.makeText(MainActivity.this, "Invalid amount", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                }
            }
        });

        dialog.show();
    }

    private void updateTotalDisplay() {
        double total = dbHelper.getTotalExpenses();
        totalExpenseText.setText("Total Expenses: ₹" + String.format("%.2f", total));
    }

    // Custom Adapter for aesthetic list items
    private class ExpenseAdapter extends ArrayAdapter<String> {
        public ExpenseAdapter(MainActivity context, ArrayList<String> expenses) {
            super(context, 0, expenses);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_expense, parent, false);
            }

            TextView expenseText = convertView.findViewById(R.id.expenseText);
            ImageView icon = convertView.findViewById(R.id.expenseIcon);

            String expense = getItem(position);
            expenseText.setText(expense);

            return convertView;
        }
    }
}