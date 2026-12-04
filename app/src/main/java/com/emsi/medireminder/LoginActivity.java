/*
 * Projet : MediReminder
 * Fichier : LoginActivity.java
 * Description : Page de connexion
 * Responsable :
 * - Abounan Nihad
 */
package com.emsi.medireminder;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etIdentifiant, etMotDePasse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etIdentifiant = findViewById(R.id.etIdentifiant);
        etMotDePasse = findViewById(R.id.etMotDePasse);
        CheckBox cbAfficher = findViewById(R.id.cbAfficherLogin);
        Button btnConnexion = findViewById(R.id.btnConnexion);

        cbAfficher.setOnCheckedChangeListener((bouton, coche) -> {
            if (coche) {
                etMotDePasse.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            } else {
                etMotDePasse.setTransformationMethod(PasswordTransformationMethod.getInstance());
            }
            etMotDePasse.setSelection(etMotDePasse.getText().length());
        });

        btnConnexion.setOnClickListener(v -> {
            String id = etIdentifiant.getText().toString().trim();
            String mdp = etMotDePasse.getText().toString();

            if (id.isEmpty() || mdp.isEmpty()) {
                Toast.makeText(this, R.string.erreur_champs, Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(LoginActivity.this, AccueilActivity.class);
            intent.putExtra("user_id", id);
            startActivity(intent);
            finish();
        });
    }
}