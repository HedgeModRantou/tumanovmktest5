package com.example.tumanovmktest5;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Environment;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class ExternalActivity extends AppCompatActivity {

    private static final int PERM_CODE = 1;

    private EditText etFilename, etContent;
    private TextView tvOutput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_external);

        etFilename = findViewById(R.id.etFilename);
        etContent  = findViewById(R.id.etContent);
        tvOutput   = findViewById(R.id.tvOutput);

        Button btnCreate = findViewById(R.id.btnCreate);
        Button btnAppend = findViewById(R.id.btnAppend);
        Button btnDelete = findViewById(R.id.btnDelete);

        btnCreate.setOnClickListener(v -> withPermission(() -> writeFile(false)));
        btnAppend.setOnClickListener(v -> withPermission(() -> writeFile(true)));
        btnDelete.setOnClickListener(v -> withPermission(this::confirmDelete));

        requestStoragePermissions();
    }

    private void requestStoragePermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.WRITE_EXTERNAL_STORAGE,
                            Manifest.permission.READ_EXTERNAL_STORAGE
                    }, PERM_CODE);
        }
    }

    private void withPermission(Runnable action) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED) {
            action.run();
        } else {
            requestStoragePermissions();
        }
    }

    private File getTargetFile() {
        File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, etFilename.getText().toString().trim());
    }

    private void writeFile(boolean append) {
        String filename = etFilename.getText().toString().trim();
        String content  = etContent.getText().toString();
        if (filename.isEmpty()) {
            tvOutput.setText("Введите название файла");
            return;
        }
        File file = getTargetFile();
        try (FileWriter writer = new FileWriter(file, append)) {
            writer.write(content);
            tvOutput.setText(append ? "Данные добавлены: " + filename
                                    : "Файл создан: " + filename);
        } catch (IOException e) {
            tvOutput.setText("Ошибка: " + e.getMessage());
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
                .setPositiveButton("Да", (d, w) -> performDelete())
                .setNegativeButton("Отмена", (d, w) -> d.dismiss())
                .show();
    }

    private void performDelete() {
        File file = getTargetFile();
        if (file.delete()) {
            tvOutput.setText("");
            Toast.makeText(this, "File deleted", Toast.LENGTH_LONG).show();
        } else {
            tvOutput.setText("Не удалось удалить файл");
        }
    }

    @Override
    public void onRequestPermissionsResult(int code, @NonNull String[] perms,
                                           @NonNull int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (code == PERM_CODE) {
            tvOutput.setText(results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED
                    ? "Разрешения получены"
                    : "Разрешения не предоставлены");
        }
    }
}
