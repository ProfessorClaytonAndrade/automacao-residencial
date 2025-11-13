package com.example.automacaoresidencial;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private static final String ESP_IP = "192.168.0.105";
    private Button btnLamp;
    private boolean isOn = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnLamp = findViewById(R.id.btnLamp);

        getLampState();

        btnLamp.setOnClickListener(v -> {
            if (isOn) enviarComando("/lamp1/off");
            else enviarComando("/lamp1/on");
        });
    }

    private void getLampState() {
        new Thread(() -> {
            try {
                URL url = new URL("http://" + ESP_IP + "/lamp1/state");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String response = in.readLine();
                JSONObject json = new JSONObject(response);
                String state = json.getString("state");

                isOn = state.equals("on");

                runOnUiThread(this::atualizarBotao);

            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Erro ao obter estado: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
            }
        }).start();
    }

    private void enviarComando(String rota) {
        new Thread(() -> {
            try {
                URL url = new URL("http://" + ESP_IP + rota);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String response = in.readLine();
                JSONObject json = new JSONObject(response);
                String state = json.getString("state");

                isOn = state.equals("on");

                runOnUiThread(() -> {
                    atualizarBotao();
                    Toast.makeText(this, "Comando enviado!", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Falha: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
            }
        }).start();
    }

    private void atualizarBotao() {
        if (isOn) {
            btnLamp.setText("LÂMPADA LIGADA");
            btnLamp.setBackgroundColor(Color.parseColor("#4CAF50")); // verde
        } else {
            btnLamp.setText("LÂMPADA DESLIGADA");
            btnLamp.setBackgroundColor(Color.parseColor("#F44336")); // vermelho
        }
    }
}