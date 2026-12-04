/*
 * Projet : MediReminder
 * Fichier : AjoutMedicamentActivity.java
 * Description : Formulaire d'ajout et de modification d'un médicament
 * Responsable :
 * - Fessar Najat
 */
package com.emsi.medireminder;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.Locale;

public class AjoutMedicamentActivity extends AppCompatActivity {
    private EditText etNom, etDosage;
    private Spinner spinnerFrequence;
    private LinearLayout layoutHeures;
    private TextView tvInfo;
    private int position = -1;
    private String frequenceInit = "";
    private String[] heuresInit = new String[0];
    private String[] heures = new String[]{""};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajout_medicament);

        position = getIntent().getIntExtra("position", -1);
        boolean modification = position != -1;

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(modification ? R.string.titre_modifier : R.string.titre_ajout);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        etNom = findViewById(R.id.etNom);
        etDosage = findViewById(R.id.etDosage);
        spinnerFrequence = findViewById(R.id.spinnerFrequence);
        layoutHeures = findViewById(R.id.layoutHeures);
        tvInfo = findViewById(R.id.tvInfo);
        Button btnEnregistrer = findViewById(R.id.btnEnregistrer);
        Button btnAnnuler = findViewById(R.id.btnAnnuler);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.frequences, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFrequence.setAdapter(adapter);
        if (modification) {
            etNom.setText(getIntent().getStringExtra("nom"));
            etDosage.setText(getIntent().getStringExtra("dosage"));
            frequenceInit = getIntent().getStringExtra("frequence");
            heuresInit = getIntent().getStringExtra("heure").split(",");

            String[] frequences = getResources().getStringArray(R.array.frequences);
            for (int i = 0; i < frequences.length; i++) {
                if (frequences[i].equals(frequenceInit)) {
                    spinnerFrequence.setSelection(i);
                }
            }
        }
        spinnerFrequence.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                construireHeures();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btnEnregistrer.setOnClickListener(v -> {
            String nom = etNom.getText().toString().trim();
            String dosage = etDosage.getText().toString().trim();
            String freq = spinnerFrequence.getSelectedItem().toString();

            boolean heureManquante = false;
            for (String h : heures) {
                if (h.isEmpty()) heureManquante = true;
            }
            if (nom.isEmpty() || dosage.isEmpty() || heureManquante) {
                Toast.makeText(this, R.string.erreur_champs, Toast.LENGTH_SHORT).show();
                return;
            }

            Intent result = new Intent();
            result.putExtra("position", position);
            result.putExtra("nom", nom);
            result.putExtra("dosage", dosage);
            result.putExtra("frequence", freq);
            result.putExtra("heure", construireChaineHeures(freq));
            setResult(RESULT_OK, result);
            finish();
        });

        btnAnnuler.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }
    private int nbHeures(String freq) {
        if (freq.startsWith("2 fois par jour")) return 2;
        if (freq.startsWith("3 fois par jour")) return 3;
        return 1;
    }

    private boolean estToutesLes8h(String freq) {
        return freq.contains("8 heures");
    }

    private String construireChaineHeures(String freq) {
        if (estToutesLes8h(freq)) {
            String[] p = heures[0].split(":");
            int h = Integer.parseInt(p[0]);
            return String.format(Locale.getDefault(), "%02d:%s,%02d:%s,%02d:%s",
                    h, p[1], (h + 8) % 24, p[1], (h + 16) % 24, p[1]);
        }
        return TextUtils.join(",", heures);
    }

    private void construireHeures() {
        String freq = spinnerFrequence.getSelectedItem().toString();
        int nb = nbHeures(freq);
        heures = new String[nb];
        layoutHeures.removeAllViews();

        boolean memeFrequence = position != -1 && freq.equals(frequenceInit);
        int marge = (int) (10 * getResources().getDisplayMetrics().density);

        for (int i = 0; i < nb; i++) {
            final int index = i;
            heures[i] = (memeFrequence && i < heuresInit.length) ? heuresInit[i].trim() : "";

            Button bouton = new Button(this);
            bouton.setBackgroundResource(R.drawable.bg_button);
            bouton.setTextColor(getResources().getColor(R.color.white));
            bouton.setText(getString(R.string.btn_heure_n, i + 1,
                    heures[i].isEmpty() ? getString(R.string.choisir) : heures[i]));

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = marge;
            bouton.setLayoutParams(lp);

            bouton.setOnClickListener(v -> {
                int h0 = 8, m0 = 0;
                if (!heures[index].isEmpty()) {
                    String[] p = heures[index].split(":");
                    h0 = Integer.parseInt(p[0]);
                    m0 = Integer.parseInt(p[1]);
                }
                TimePickerDialog dialog = new TimePickerDialog(this, (vue, hh, mm) -> {
                    heures[index] = String.format(Locale.getDefault(), "%02d:%02d", hh, mm);
                    bouton.setText(getString(R.string.btn_heure_n, index + 1, heures[index]));
                }, h0, m0, true);
                dialog.show();
            });
            layoutHeures.addView(bouton);
        }
        tvInfo.setVisibility(estToutesLes8h(freq) ? View.VISIBLE : View.GONE);
    }
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}