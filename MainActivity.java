package com.stickerrestore;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 100;
    private static final int MANAGE_STORAGE_REQUEST_CODE = 101;

    private RecyclerView recyclerView;
    private StickerPackAdapter adapter;
    private TextView tvStatus;
    private Button btnScan;
    private Button btnRestoreAll;
    private ProgressBar progressBar;

    private List<StickerPack> stickerPacks = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        tvStatus = findViewById(R.id.tvStatus);
        btnScan = findViewById(R.id.btnScan);
        btnRestoreAll = findViewById(R.id.btnRestoreAll);
        progressBar = findViewById(R.id.progressBar);

        recyclerView.setLayoutManager(new GridLayoutManager(this, 1));
        adapter = new StickerPackAdapter(this, stickerPacks);
        recyclerView.setAdapter(adapter);

        btnScan.setOnClickListener(v -> checkPermissionsAndScan());
        btnRestoreAll.setOnClickListener(v -> restoreAllPacks());
        btnRestoreAll.setEnabled(false);
    }

    private void checkPermissionsAndScan() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                new AlertDialog.Builder(this)
                        .setTitle("Permissão necessária")
                        .setMessage("Para acessar as figurinhas do WhatsApp, o app precisa de permissão para acessar todos os arquivos. Clique em OK e ative a opção para este app.")
                        .setPositiveButton("OK", (d, w) -> {
                            Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                            intent.setData(Uri.parse("package:" + getPackageName()));
                            startActivityForResult(intent, MANAGE_STORAGE_REQUEST_CODE);
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            } else {
                scanForStickers();
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        PERMISSION_REQUEST_CODE);
            } else {
                scanForStickers();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == MANAGE_STORAGE_REQUEST_CODE) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && Environment.isExternalStorageManager()) {
                scanForStickers();
            } else {
                Toast.makeText(this, "Permissão necessária para continuar.", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                scanForStickers();
            } else {
                Toast.makeText(this, "Permissão necessária para continuar.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void scanForStickers() {
        stickerPacks.clear();
        progressBar.setVisibility(View.VISIBLE);
        tvStatus.setText("Procurando figurinhas...");
        btnScan.setEnabled(false);

        new Thread(() -> {
            List<StickerPack> found = StickerScanner.scan(this);

            runOnUiThread(() -> {
                progressBar.setVisibility(View.GONE);
                btnScan.setEnabled(true);

                if (found.isEmpty()) {
                    tvStatus.setText("Nenhuma figurinha encontrada.\nVerifique se o WhatsApp está instalado e já foi usado.");
                    btnRestoreAll.setEnabled(false);
                } else {
                    stickerPacks.addAll(found);
                    adapter.notifyDataSetChanged();
                    tvStatus.setText(found.size() + " pack(s) encontrado(s)!");
                    btnRestoreAll.setEnabled(true);
                }
            });
        }).start();
    }

    private void restoreAllPacks() {
        if (stickerPacks.isEmpty()) return;

        new AlertDialog.Builder(this)
                .setTitle("Restaurar todas as figurinhas?")
                .setMessage("Isso vai enviar " + stickerPacks.size() + " pack(s) para o WhatsApp instalar. Deseja continuar?")
                .setPositiveButton("Sim", (d, w) -> {
                    for (StickerPack pack : stickerPacks) {
                        StickerInstaller.install(this, pack);
                    }
                    Toast.makeText(this, "Packs enviados para o WhatsApp!", Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
