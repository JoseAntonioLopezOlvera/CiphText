package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import android.content.res.AssetManager;
import android.os.Environment;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.view.View;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import com.chaquo.python.PyObject;
import com.chaquo.python.Python;
import com.chaquo.python.android.AndroidPlatform;

import android.Manifest;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import android.os.SystemClock;

public class MainActivity extends AppCompatActivity {

    private EditText NombreNota;
    private EditText MensajeUsuarioSend;
    private Button botonenviar;
    private Button LauncDescifrado;
    private TextView TextoTiempo;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        NombreNota = findViewById(R.id.NombreNota);
        MensajeUsuarioSend = findViewById(R.id.ContenidoMensaje);
        botonenviar = findViewById(R.id.BtnEnviar);
        LauncDescifrado = findViewById(R.id.btnDescifrado);
        TextoTiempo = findViewById(R.id.TiempoEjecucion);
        getPermission();
        if (!Python.isStarted()) {
            Python.start(new AndroidPlatform(this));
        }

        botonenviar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String texto = MensajeUsuarioSend.getText().toString();
                // Nombre del archivo
                String nombreArchivo = "huffman_codes.txt";
                // Leer el archivo desde la carpeta assets
                try {
                    long startTime = SystemClock.elapsedRealtime();
                    AssetManager assetManager = getAssets();
                    InputStream inputStream = assetManager.open(nombreArchivo);
                    int size = inputStream.available();
                    byte[] buffer = new byte[size];
                    inputStream.read(buffer);
                    inputStream.close();
                    String contenido = new String(buffer);

                    Python py = Python.getInstance();
                    PyObject module = py.getModule("algo");
                    PyObject fc = module.get("CodificacionYCifrado");
                    String fcRes = String.valueOf(fc.call(contenido, texto));

                    File ruta = getPermission();
                    File contentfilename = new File(ruta, NombreNota.getText().toString().concat(".txt"));
                    try {
                        FileOutputStream stream = new FileOutputStream(contentfilename);
                        stream.write(MensajeUsuarioSend.getText().toString().getBytes());
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                    contentfilename = new File(ruta, NombreNota.getText().toString().concat("ciph.txt"));
                    try {
                        FileOutputStream stream = new FileOutputStream(contentfilename);
                        stream.write(fcRes.getBytes());
                        Toast.makeText(MainActivity.this, "Se guardaron los archivos", Toast.LENGTH_SHORT).show();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }

                    // Enviar el archivo cifrado
                    Uri contentUri = FileProvider.getUriForFile(MainActivity.this, "com.example.myapplication.fileprovider", contentfilename);
                    Intent bluetoothIntent = new Intent(Intent.ACTION_SEND);
                    bluetoothIntent.setType("text/plain");
                    bluetoothIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
                    bluetoothIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    bluetoothIntent.setPackage("com.android.bluetooth"); // Establece la aplicación Bluetooth predeterminada
                    long endTime = SystemClock.elapsedRealtime();
                    long elapsedTime = endTime - startTime;

                    // Mostrar el tiempo transcurrido en el TextView
                    TextoTiempo.setText("Tiempo transcurrido: " + elapsedTime + " ms");
//                  Inicia la actividad con el Intent explícito para enviar el archivo por Bluetooth
                    startActivity(bluetoothIntent);
                } catch (IOException e) {
                    e.printStackTrace();
                }

            }

        });

        LauncDescifrado.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, MainDescifrado.class);
                startActivity(intent);
            }
        });
    }
    private int contarPalabras(String texto) {
        String[] palabras = texto.split("\\s+");
        return palabras.length;
    }
    private File getPermission() {
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "MsjSent");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, PackageManager.PERMISSION_GRANTED);

            // Crear directorio si no existe
            if (!dir.exists()) {
                if (dir.mkdirs()) {
                    // Directorio creado
                } else {
                    // No se pudo crear el directorio
                }
            } else {
                // El directorio ya existe
            }
        }
        return dir;
    }
}
