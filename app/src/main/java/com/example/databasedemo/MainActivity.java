package com.example.databasedemo;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText keyEditText, valueEditText;
    private TextView resultTextView;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        keyEditText = findViewById(R.id.keyEditText);
        valueEditText = findViewById(R.id.valueEditText);
        resultTextView = findViewById(R.id.resultTextView);

        Button insertButton = findViewById(R.id.insertButton);
        Button selectButton = findViewById(R.id.selectButton);
        Button updateButton = findViewById(R.id.updateButton);
        Button deleteButton = findViewById(R.id.deleteButton);

        databaseHelper = new DatabaseHelper(this);

        insertButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                insertData();
            }
        });

        selectButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectData();
            }
        });

        updateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateData();
            }
        });

        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDeleteConfirmationDialog();
            }
        });
    }

    private void insertData() {
        String key = keyEditText.getText().toString().trim();
        String value = valueEditText.getText().toString().trim();

        if (TextUtils.isEmpty(key)) {
            showErrorDialog(getString(R.string.empty_key));
            return;
        }

        if (TextUtils.isEmpty(value)) {
            showErrorDialog(getString(R.string.empty_value));
            return;
        }

        if (databaseHelper.isKeyExists(key)) {
            showErrorDialog(String.format(getString(R.string.key_exists), key));
            return;
        }

        boolean inserted = databaseHelper.insertData(key, value);
        if (inserted) {
            Toast.makeText(this, R.string.insert_success, Toast.LENGTH_SHORT).show();
            clearInputs();
            resultTextView.setText("");
        }
    }

    private void selectData() {
        String key = keyEditText.getText().toString().trim();

        if (TextUtils.isEmpty(key)) {
            showErrorDialog(getString(R.string.empty_key));
            return;
        }

        String value = databaseHelper.getValue(key);
        if (value != null) {
            String result = String.format(getString(R.string.select_success), key, value);
            resultTextView.setText(result);
            valueEditText.setText(value);
        } else {
            showErrorDialog(String.format(getString(R.string.key_not_found), key));
            resultTextView.setText("");
            valueEditText.setText("");
        }
    }

    private void updateData() {
        String key = keyEditText.getText().toString().trim();
        String newValue = valueEditText.getText().toString().trim();

        if (TextUtils.isEmpty(key)) {
            showErrorDialog(getString(R.string.empty_key));
            return;
        }

        if (TextUtils.isEmpty(newValue)) {
            showErrorDialog(getString(R.string.empty_value));
            return;
        }

        if (!databaseHelper.isKeyExists(key)) {
            showErrorDialog(String.format(getString(R.string.key_not_found), key));
            return;
        }

        boolean updated = databaseHelper.updateData(key, newValue);
        if (updated) {
            Toast.makeText(this,
                    String.format(getString(R.string.update_success), key),
                    Toast.LENGTH_SHORT).show();
            resultTextView.setText("");
        }
    }

    private void deleteData() {
        String key = keyEditText.getText().toString().trim();

        if (TextUtils.isEmpty(key)) {
            showErrorDialog(getString(R.string.empty_key));
            return;
        }

        if (!databaseHelper.isKeyExists(key)) {
            showErrorDialog(String.format(getString(R.string.key_not_found), key));
            return;
        }

        boolean deleted = databaseHelper.deleteData(key);
        if (deleted) {
            Toast.makeText(this,
                    String.format(getString(R.string.delete_success), key),
                    Toast.LENGTH_SHORT).show();
            clearInputs();
            resultTextView.setText("");
        }
    }

    private void showDeleteConfirmationDialog() {
        String key = keyEditText.getText().toString().trim();

        if (TextUtils.isEmpty(key)) {
            showErrorDialog(getString(R.string.empty_key));
            return;
        }

        if (!databaseHelper.isKeyExists(key)) {
            showErrorDialog(String.format(getString(R.string.key_not_found), key));
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.confirm_delete);
        builder.setMessage(String.format(getString(R.string.delete_message), key));
        builder.setIcon(android.R.drawable.ic_dialog_alert);

        builder.setPositiveButton("Да", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                deleteData();
            }
        });

        builder.setNegativeButton("Нет", null);
        builder.show();
    }

    private void showErrorDialog(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.error_title);
        builder.setMessage(message);
        builder.setIcon(android.R.drawable.ic_dialog_alert);
        builder.setPositiveButton("OK", null);
        builder.show();
    }

    private void clearInputs() {
        keyEditText.setText("");
        valueEditText.setText("");
        keyEditText.requestFocus();
    }
}