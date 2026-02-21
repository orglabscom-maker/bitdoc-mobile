package com.exemplo.bitdoc;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.AlignmentSpan;
import android.text.style.StyleSpan;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int PICK_FILE = 1;
    private static final int SAVE_FILE = 2;

    private EditText etTitle;
    private LinearLayout sectionsContainer;
    private List<View> sectionViews = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etTitle = findViewById(R.id.et_title);
        sectionsContainer = findViewById(R.id.sections_container);

        findViewById(R.id.btn_add_section).setOnClickListener(v -> addSection("", ""));
        findViewById(R.id.btn_open).setOnClickListener(v -> openFile());
        findViewById(R.id.btn_save).setOnClickListener(v -> saveFile());
        findViewById(R.id.btn_preview).setOnClickListener(v -> showPreview());
        
        // Iniciar com uma seção vazia
        addSection("", "");
    }

    private void addSection(String name, String content) {
        final LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(0, 16, 0, 16);

        EditText etName = new EditText(this);
        etName.setHint("Nome da Seção");
        etName.setText(name);
        etName.setTypeface(null, Typeface.BOLD);

        EditText etContent = new EditText(this);
        etContent.setHint("Conteúdo da Seção");
        etContent.setText(content);
        etContent.setMinLines(2);

        Button btnRemove = new Button(this);
        btnRemove.setText("Remover Seção");
        btnRemove.setOnClickListener(v -> {
            sectionsContainer.removeView(layout);
            sectionViews.remove(layout);
        });

        layout.addView(etName);
        layout.addView(etContent);
        layout.addView(btnRemove);

        sectionsContainer.addView(layout);
        sectionViews.add(layout);
    }

    private String getDocumentJson() {
        try {
            JSONObject json = new JSONObject();
            json.put("titulo", etTitle.getText().toString());
            JSONArray secoes = new JSONArray();
            for (View v : sectionViews) {
                LinearLayout layout = (LinearLayout) v;
                String name = ((EditText) layout.getChildAt(0)).getText().toString();
                String content = ((EditText) layout.getChildAt(1)).getText().toString();
                
                JSONObject secao = new JSONObject();
                secao.put("nome", name);
                secao.put("conteudo", content);
                secoes.put(secao);
            }
            json.put("secoes", secoes);
            return json.toString(2);
        } catch (Exception e) {
            return "{}";
        }
    }

    private void loadDocumentJson(String jsonStr) {
        try {
            JSONObject json = new JSONObject(jsonStr);
            etTitle.setText(json.optString("titulo", ""));
            sectionsContainer.removeAllViews();
            sectionViews.clear();
            JSONArray secoes = json.optJSONArray("secoes");
            if (secoes != null) {
                for (int i = 0; i < secoes.length(); i++) {
                    JSONObject s = secoes.getJSONObject(i);
                    addSection(s.optString("nome", ""), s.optString("conteudo", ""));
                }
            }
            if (sectionViews.isEmpty()) addSection("", "");
        } catch (Exception e) {
            Toast.makeText(this, "Erro ao carregar JSON", Toast.LENGTH_SHORT).show();
        }
    }

    private void showPreview() {
        String tituloText = etTitle.getText().toString().toUpperCase();
        SpannableStringBuilder ssb = new SpannableStringBuilder();

        // Título centralizado e em negrito
        int start = ssb.length();
        ssb.append(tituloText);
        ssb.setSpan(new AlignmentSpan.Standard(Layout.Alignment.ALIGN_CENTER), start, ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ssb.setSpan(new StyleSpan(Typeface.BOLD), start, ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ssb.append("\n\n\n"); // Quebra 2 linhas (Título + 1 extra para o espaço de 2 linhas)

        for (View v : sectionViews) {
            LinearLayout layout = (LinearLayout) v;
            String name = ((EditText) layout.getChildAt(0)).getText().toString();
            String content = ((EditText) layout.getChildAt(1)).getText().toString();

            if (name.trim().isEmpty() && content.trim().isEmpty()) continue;

            // Nome da Seção em Negrito
            start = ssb.length();
            ssb.append(name);
            ssb.setSpan(new StyleSpan(Typeface.BOLD), start, ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            ssb.append("\n"); // Uma linha de espaço para o conteúdo

            // Conteúdo da Seção
            ssb.append(content);
            ssb.append("\n\n"); // Uma linha de espaço para a próxima seção
        }

        TextView previewTv = new TextView(this);
        previewTv.setPadding(48, 48, 48, 48);
        previewTv.setTextSize(18);
        previewTv.setTextColor(Color.BLACK);
        previewTv.setText(ssb);

        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(previewTv);

        new AlertDialog.Builder(this)
                .setTitle("Prévia")
                .setView(scrollView)
                .setPositiveButton("Fechar", null)
                .show();
    }

    private void openFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        startActivityForResult(intent, PICK_FILE);
    }

    private void saveFile() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        intent.putExtra(Intent.EXTRA_TITLE, "documento.json");
        startActivityForResult(intent, SAVE_FILE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null) return;
        Uri uri = data.getData();

        if (requestCode == PICK_FILE) {
            try (InputStream is = getContentResolver().openInputStream(uri);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                loadDocumentJson(sb.toString());
            } catch (Exception e) {
                Toast.makeText(this, "Erro ao abrir arquivo", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == SAVE_FILE) {
            try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                os.write(getDocumentJson().getBytes(StandardCharsets.UTF_8));
                Toast.makeText(this, "Arquivo salvo!", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Erro ao salvar arquivo", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
