package com.example.myapplication;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.AssetManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.chaquo.python.PyObject;
import com.chaquo.python.Python;
import com.chaquo.python.android.AndroidPlatform;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class MainDescifrado extends AppCompatActivity {

    private static final int STORAGE_PERMISSION_CODE = 1;
    EditText TextSel;
    ActivityResultLauncher<Intent> FileLauncher;
    Button BotonLlamar,BotonCifrado;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_descifrado);
        TextSel = findViewById(R.id.ContenidoMensaje);
        BotonLlamar = findViewById(R.id.BtnAbrir);
        BotonCifrado = findViewById(R.id.btnCifrado);
        if (!Python.isStarted()) {
            Python.start(new AndroidPlatform(this));
        }
        RegisterFile();
        BotonLlamar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SelectFile();
            }
        });
        BotonCifrado.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainDescifrado.this, MainActivity.class);
                startActivity(intent);
            }
        });
    }
    private void RegisterFile() {
        FileLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            Uri fileUri = result.getData().getData();
                            String nombreArchivo = "huffman_codes.txt";
                            try {
                                String content = readTextFromUri(fileUri);



                                AssetManager assetManager = getAssets();
                                InputStream inputStream = assetManager.open(nombreArchivo);
                                int size = inputStream.available();
                                byte[] buffer = new byte[size];
                                inputStream.read(buffer);
                                inputStream.close();
                                String contenido = new String(buffer);

                                Python py = Python.getInstance();
                                PyObject module = py.getModule("algo");
                                PyObject fc = module.get("Decoder");
                                String fcRes = String.valueOf(fc.call(contenido, content));
                                TextSel.setText(fcRes);
//                                TextSel.setEnabled(false);
                            } catch (IOException e) {
                                e.printStackTrace();
                                Toast.makeText(MainDescifrado.this, "Error al leer el archivo", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(MainDescifrado.this, "Selecciona un archivo de texto", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
    }

    private String readTextFromUri(Uri uri) throws IOException {
        InputStream inputStream = getContentResolver().openInputStream(uri);
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"));
        StringBuilder stringBuilder = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            stringBuilder.append(line).append('\n');
        }
        reader.close();
        inputStream.close();
        return stringBuilder.toString();
    }


    private void SelectFile() {
//        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
//        intent.setType("text/plain");
//        intent.addCategory(Intent.CATEGORY_OPENABLE);
//        FileLauncher.launch(intent);
        Uri downloadsUri = Uri.parse(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getPath());

        // Crear el intent para seleccionar archivos
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("text/plain");
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        // Configurar filtro de archivos .txt
        String[] mimeTypes = {"text/plain"};
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        intent.putExtra(DocumentsContract.EXTRA_INITIAL_URI, downloadsUri);

        // Lanzar el intent
        FileLauncher.launch(intent);

    }
//
//    private void Permisos() {
//        if (ActivityCompat.checkSelfPermission(MainDescifrado.this,
//                android.Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
//            ActivityCompat.requestPermissions(MainDescifrado.this,
//                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, STORAGE_PERMISSION_CODE);
//        } else {
//            SelectFile();
//        }
//    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                SelectFile();
            } else {
                Toast.makeText(MainDescifrado.this, "No tienes permiso de almacenamiento", Toast.LENGTH_SHORT).show();
            }
        }
    }
}