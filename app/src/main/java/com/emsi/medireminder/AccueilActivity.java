/*
 * Projet : MediReminder
 * Fichier : AccueilActivity.java
 * Description : Liste des médicaments, PopupMenu, menu d'options, dialogues et cycle de vie
 * Responsable:
 * - Nassiri Ghizlane
 */

package com.emsi.medireminder;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;

public class AccueilActivity extends AppCompatActivity {

    private static final String TAG = "CycleVie";
    private static final ArrayList<String[]> medicaments = new ArrayList<>();

    static {
        medicaments.add(new String[]{"Doliprane", "500 mg", "3 fois par jour", "08:00,14:00,20:00", "0"});
        medicaments.add(new String[]{"Amoxicilline", "1 g", "2 fois par jour", "08:30,20:30", "0"});
        medicaments.add(new String[]{"Vitamine D", "1000 UI", "1 fois par semaine", "20:00", "1"});
    }

    private final ArrayList<String> affichage = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private String userId;
    private final ActivityResultLauncher<Intent> ajoutLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Intent d = result.getData();
                    int position = d.getIntExtra("position", -1);
                    String nom = d.getStringExtra("nom");
                    String dosage = d.getStringExtra("dosage");
                    String frequence = d.getStringExtra("frequence");
                    String heure = d.getStringExtra("heure");

                    if (position == -1) {
                        medicaments.add(new String[]{nom, dosage, frequence, heure, "0"});
                        Toast.makeText(this, R.string.msg_ajoute, Toast.LENGTH_SHORT).show();
                    } else if (position < medicaments.size()) {
                        String[] m = medicaments.get(position);
                        m[0] = nom;
                        m[1] = dosage;
                        m[2] = frequence;
                        m[3] = heure;
                        Toast.makeText(this, R.string.msg_modifie, Toast.LENGTH_SHORT).show();
                    }
                    rafraichir();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_accueil);
        Log.d(TAG, "Accueil : onCreate");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(R.string.titre_accueil);

        userId = getIntent().getStringExtra("user_id");
        TextView tvBienvenue = findViewById(R.id.tvBienvenue);
        tvBienvenue.setText(getString(R.string.bienvenue, userId));

        ListView listMedicaments = findViewById(R.id.listMedicaments);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, affichage);
        listMedicaments.setAdapter(adapter);
        rafraichir();

        listMedicaments.setOnItemClickListener((parent, view, position, id) ->
                afficherPopup(view, position));

        Button btnAjouter = findViewById(R.id.btnAjouter);
        btnAjouter.setOnClickListener(v -> {
            Intent intent = new Intent(AccueilActivity.this, AjoutMedicamentActivity.class);
            intent.putExtra("user_id", userId);
            ajoutLauncher.launch(intent);
        });
    }
    private void rafraichir() {
        affichage.clear();
        for (String[] m : medicaments) {
            String etat = getString(m[4].equals("1") ? R.string.etat_pris : R.string.etat_attente);
            affichage.add(m[0] + " - " + m[1] + "\n" + m[3].replace(",", ", ") + " • " + etat);
        }
        adapter.notifyDataSetChanged();
    }

    private void afficherPopup(View ancre, int position) {
        PopupMenu popup = new PopupMenu(this, ancre);
        popup.getMenuInflater().inflate(R.menu.menu_popup, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.popup_details) {
                afficherDetails(position);
            } else if (itemId == R.id.popup_modifier) {
                modifier(position);
            } else if (itemId == R.id.popup_valider) {
                medicaments.get(position)[4] = "1";
                rafraichir();
                Toast.makeText(this, R.string.msg_pris, Toast.LENGTH_SHORT).show();
            } else if (itemId == R.id.popup_supprimer) {
                confirmerSuppression(position);
            } else {
                return false;
            }
            return true;
        });
        popup.show();
    }

    private void afficherDetails(int position) {
        String[] m = medicaments.get(position);
        String etat = getString(m[4].equals("1") ? R.string.etat_pris : R.string.etat_attente);
        new AlertDialog.Builder(this)
                .setTitle(m[0])
                .setMessage(getString(R.string.detail_format, m[1], m[2], m[3].replace(",", ", "), etat))
                .setPositiveButton(R.string.btn_fermer, null)
                .show();
    }

    private void modifier(int position) {
        String[] m = medicaments.get(position);
        Intent intent = new Intent(this, AjoutMedicamentActivity.class);
        intent.putExtra("position", position);
        intent.putExtra("nom", m[0]);
        intent.putExtra("dosage", m[1]);
        intent.putExtra("frequence", m[2]);
        intent.putExtra("heure", m[3]);
        ajoutLauncher.launch(intent);
    }
    private void confirmerSuppression(int position) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_titre)
                .setMessage(R.string.dialog_message)
                .setPositiveButton(R.string.oui, (dialog, which) -> {
                    medicaments.remove(position);
                    rafraichir();
                    Toast.makeText(this, R.string.msg_supprime, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.non, null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_accueil, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_reinitialiser) {
            for (String[] m : medicaments) {
                m[4] = "0";
            }
            rafraichir();
            Toast.makeText(this, R.string.msg_reinit, Toast.LENGTH_SHORT).show();
            return true;
        } else if (item.getItemId() == R.id.action_deconnexion) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "Accueil : onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "Accueil : onResume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "Accueil : onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "Accueil : onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "Accueil : onDestroy");
    }
}