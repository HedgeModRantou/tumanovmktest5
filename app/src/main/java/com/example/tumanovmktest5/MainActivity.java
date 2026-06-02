package com.example.tumanovmktest5;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class MainActivity extends AppCompatActivity {

    private EditText etFilename, etContent;
    private TextView tvOutput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etFilename = findViewById(R.id.etFilename);
        etContent  = findViewById(R.id.etContent);
        tvOutput   = findViewById(R.id.tvOutput);

        Button btnSave     = findViewById(R.id.btnSave);
        Button btnRead     = findViewById(R.id.btnRead);
        Button btnDelete   = findViewById(R.id.btnDelete);
        Button btnAppend   = findViewById(R.id.btnAppend);
        Button btnExternal = findViewById(R.id.btnExternal);

        btnSave.setOnClickListener(v     -> saveFile(Context.MODE_PRIVATE));
        btnRead.setOnClickListener(v     -> readFile());
        btnDelete.setOnClickListener(v   -> confirmDelete());
        btnAppend.setOnClickListener(v   -> saveFile(Context.MODE_APPEND));
        btnExternal.setOnClickListener(v ->
                startActivity(new Intent(this, ExternalActivity.class)));
    }

    private void saveFile(int mode) {
        String filename = etFilename.getText().toString().trim();
        String content  = etContent.getText().toString();
        if (filename.isEmpty()) {
            tvOutput.setText("Введите название файла");
            return;
        }
        try (FileOutputStream fos = openFileOutput(filename, mode)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
            tvOutput.setText("Файл сохранён: " + filename);
        } catch (IOException e) {
            tvOutput.setText("Ошибка записи: " + e.getMessage());
        }
    }

    private void readFile() {
        String filename = etFilename.getText().toString().trim();
        if (filename.isEmpty()) {
            tvOutput.setText("Введите название файла");
            return;
        }
        try (FileInputStream fis = openFileInput(filename)) {
            InputStreamReader isr = new InputStreamReader(fis, StandardCharsets.UTF_8);
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(isr)) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line).append('\n');
            }
            tvOutput.setText(sb.toString());
        } catch (IOException e) {
            tvOutput.setText("Ошибка чтения: " + e.getMessage());
        }
    }

    private void confirmDelete() {
        String filename = etFilename.getText().toString().trim();
        if (filename.isEmpty()) {
            tvOutput.setText("Введите название файла");
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Подтверждение")
                .setMessage("Вы уверены, что хотите удалить файл " + filename + "?")
                .setPositiveButton("Да", (d, w) -> performDelete(filename))
                .setNegativeButton("Отмена", (d, w) -> d.dismiss())
                .show();
    }

    private void performDelete(String filename) {
        File file = new File(getFilesDir(), filename);
        if (file.delete()) {
            tvOutput.setText("");
            Toast.makeText(this, "File deleted", Toast.LENGTH_LONG).show();
        } else {
            tvOutput.setText("Не удалось удалить файл");
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("KEY_OUTPUT",   tvOutput.getText().toString());
        outState.putString("KEY_FILENAME", etFilename.getText().toString());
        outState.putString("KEY_CONTENT",  etContent.getText().toString());
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        tvOutput.setText(savedInstanceState.getString("KEY_OUTPUT",   ""));
        etFilename.setText(savedInstanceState.getString("KEY_FILENAME", ""));
        etContent.setText(savedInstanceState.getString("KEY_CONTENT",  ""));
    }
}
