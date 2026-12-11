
package com.example.aviator261pro;

import android.app.*;
import android.os.*;
import android.graphics.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.regex.*;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

public class MainActivity extends Activity {

    ArrayList<Float> vals = new ArrayList<>();
    LinearLayout body;
    EditText entry;

    static final int PICK = 8;
    int dark = Color.rgb(25,25,30);
    int red = Color.rgb(200,45,52);
    int blue = Color.rgb(35,110,190);

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        String saved = prefs().getString("h","");
        if (!saved.isEmpty()) {
            for (String x : saved.split(",")) {
                try {
                    float f = Float.parseFloat(x);
                    if (Float.isFinite(f) && f >= 1 && f <= 1000000)
                        vals.add(f);
                } catch(Exception e) {}
            }
        }

        home();
    }

    android.content.SharedPreferences prefs() {
        return getSharedPreferences("a",0);
    }

    TextView t(String s,int size,int color) {
        TextView v = new TextView(this);
        v.setText(s);
        v.setTextSize(size);
        v.setTextColor(color);
        v.setPadding(10,10,10,10);
        return v;
    }

    Button b(String s) {
        Button x = new Button(this);
        x.setText(s);
        return x;
    }

    String fmt(float f) {
        return String.format(Locale.US,"%.2f",f);
    }

    void base(String title) {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(1);
        page.setPadding(12,10,12,10);
        page.setBackgroundColor(0xfff5f6fa);

        TextView header = t("✈ AVIATOR 261 PRO",23,Color.WHITE);
        header.setGravity(Gravity.CENTER);
        header.setBackgroundColor(dark);
        page.addView(header);

        page.addView(t(title,20,dark));

        ScrollView scroll = new ScrollView(this);
        body = new LinearLayout(this);
        body.setOrientation(1);
        body.setPadding(5,5,5,5);
        scroll.addView(body);

        page.addView(scroll,
            new LinearLayout.LayoutParams(-1,0,1));

        LinearLayout nav = new LinearLayout(this);

        Button h = b("Accueil");
        Button m = b("Manuel");
        Button hi = b("Historique");

        nav.addView(h,new LinearLayout.LayoutParams(0,-2,1));
        nav.addView(m,new LinearLayout.LayoutParams(0,-2,1));
        nav.addView(hi,new LinearLayout.LayoutParams(0,-2,1));

        page.addView(nav);
        setContentView(page);

        h.setOnClickListener(v -> home());
        m.setOnClickListener(v -> manual());
        hi.setOnClickListener(v -> history());
    }

    // ACCUEIL

    void home() {
        base("Tableau de bord");

        body.addView(t("STATISTIQUES GENERALES",17,blue));
        body.addView(t(statsText(),15,dark));

        body.addView(t("GRAPHIQUE DES 20 DERNIERS RESULTATS",16,blue));

        Chart chart = new Chart();
        body.addView(chart,
            new LinearLayout.LayoutParams(-1,220));

        Button ocr = b("Lire une capture Bet261 (OCR)");
        body.addView(ocr);

        ocr.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_GET_CONTENT);
            i.setType("image/*");
            startActivityForResult(
                Intent.createChooser(i,"Choisir une capture"),PICK);
        });

        Button add = b("Ajouter manuellement");
        body.addView(add);
        add.setOnClickListener(v -> manual());

        body.addView(t(
            "Important : les statistiques analysent uniquement les anciens résultats. Elles ne prédisent pas le prochain crash.",
            13,red));
    }

    // STATISTIQUES

    String statsText() {

        int n = vals.size();

        if (n == 0) return "Aucun résultat enregistré.";

        float sum = 0;
        float max = 0;
        int a = 0, c = 0, d = 0, e = 0;

        for (float f : vals) {
            sum += f;
            if (f > max) max = f;

            if (f < 2) a++;
            else if (f < 5) c++;
            else if (f < 10) d++;
            else e++;
        }

        float avg = sum / n;

        return "Total : " + n +
            "\nMoyenne : x" + fmt(avg) +
            "\nMaximum : x" + fmt(max) +
            "\n\nx1 à moins de x2 : " + percent(a,n) +
            "\nx2 à moins de x5 : " + percent(c,n) +
            "\nx5 à moins de x10 : " + percent(d,n) +
            "\nx10 et plus : " + percent(e,n);
    }

    String percent(int count,int total) {
        return count + " (" +
            String.format(Locale.US,"%.1f",100f*count/total) + "%)";
    }

    // AJOUT MANUEL

    void manual() {
        base("Mode manuel");

        entry = new EditText(this);
        entry.setSingleLine(true);
        entry.setHint("Multiplier exemple 2.50");
        entry.setInputType(8194);
        body.addView(entry);

        Button save = b("Enregistrer");
        body.addView(save);

        save.setOnClickListener(v -> {
            try {
                String s = entry.getText().toString()
                    .trim().replace(',','.');

                if (s.isEmpty()) throw new Exception();

                float f = Float.parseFloat(s);

                if (!Float.isFinite(f) || f < 1 || f > 1000000)
                    throw new Exception();

                vals.add(0,f);
                persist();
                toast("Résultat enregistré");
                home();

            } catch(Exception ex) {
                toast("Multiplier invalide. Exemple : 2.50");
            }
        });
    }

    // OCR

    @Override
    protected void onActivityResult(int request,int result,Intent data) {
        super.onActivityResult(request,result,data);

        if (request == PICK && result == RESULT_OK
                && data != null && data.getData() != null) {
            try {
                InputImage image = InputImage.fromFilePath(
                    this,data.getData());

                TextRecognition.getClient(
                    TextRecognizerOptions.DEFAULT_OPTIONS)
                    .process(image)
                    .addOnSuccessListener(this::review)
                    .addOnFailureListener(
                        e -> toast("Erreur de lecture OCR"));
            } catch(Exception e) {
                toast("Impossible d'ouvrir cette image.");
            }
        }
    }

    ArrayList<String> parse(String raw) {

        ArrayList<String> out = new ArrayList<>();

        Pattern p = Pattern.compile(
            "(?<![\\d:])(\\d{1,6}[.,]\\d{1,2})");

        for (String line : raw.split("\\R")) {

            String l = line.toLowerCase(Locale.ROOT);

            if (l.contains("mga") ||
                l.contains("mise") ||
                l.contains("gain") ||
                l.contains("pari")) continue;

            Matcher m = p.matcher(line);

            while (m.find()) {
                String s = m.group(1).replace(',','.');

                try {
                    float f = Float.parseFloat(s);

                    if (f >= 1 && f <= 1000000 &&
                        !out.contains(s)) {
                        out.add(s);
                    }
                } catch(Exception e) {}
            }
        }

        return out;
    }

    void review(Text text) {

        ArrayList<String> found = parse(text.getText());

        base("Vérification OCR");

        if (found.isEmpty()) {
            body.addView(t(
                "Aucun multiplier détecté. Essayez une capture plus nette.",
                15,red));
            return;
        }

        body.addView(t(
            "Vérifiez les nombres détectés avant de les enregistrer.",
            14,dark));

        ArrayList<CheckBox> checks = new ArrayList<>();

        for (String s : found) {
            CheckBox cb = new CheckBox(this);
            cb.setText("x" + s);
            cb.setChecked(true);
            checks.add(cb);
            body.addView(cb);
        }

        Button save = b("Enregistrer les résultats sélectionnés");
        body.addView(save);

        save.setOnClickListener(v -> {
            int n = 0;

            for (CheckBox cb : checks) {
                if (cb.isChecked()) {
                    try {
                        float f = Float.parseFloat(
                            cb.getText().toString().substring(1));

                        vals.add(0,f);
                        n++;
                    } catch(Exception e) {}
                }
            }

            persist();
            toast(n + " résultats enregistrés");
            home();
        });
    }

    // HISTORIQUE

    void history() {

        base("Historique des résultats");

        if (vals.isEmpty()) {
            body.addView(t("Aucun historique disponible.",15,dark));
            return;
        }

        for (int i=0; i<vals.size(); i++) {

            final int index = i;

            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);

            TextView item = t(
                (i+1) + ".  x" + fmt(vals.get(i)),
                16,dark);

            row.addView(item,
                new LinearLayout.LayoutParams(0,-2,1));

            Button del = b("Supprimer");
            row.addView(del);

            body.addView(row);

            del.setOnClickListener(v -> {
                vals.remove(index);
                persist();
                history();
            });
        }

        Button clear = b("Effacer tout l'historique");
        body.addView(clear);

        clear.setOnClickListener(v ->
            new AlertDialog.Builder(this)
                .setTitle("Confirmation")
                .setMessage("Voulez-vous supprimer tous les résultats ?")
                .setNegativeButton("Annuler",null)
                .setPositiveButton("Supprimer",(dialog,which) -> {
                    vals.clear();
                    persist();
                    history();
                }).show());
    }

    // SAUVEGARDE

    void persist() {
        StringJoiner j = new StringJoiner(",");

        for (float f : vals) j.add(Float.toString(f));

        prefs().edit().putString("h",j.toString()).apply();
    }

    void toast(String s) {
        Toast.makeText(this,s,Toast.LENGTH_LONG).show();
    }

    // GRAPHIQUE

    class Chart extends View {

        Paint p = new Paint(3);

        Chart() {
            super(MainActivity.this);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            int w = getWidth();
            int h = getHeight();

            p.setColor(Color.WHITE);
            canvas.drawRect(0,0,w,h,p);

            if (vals.isEmpty()) {
                p.setColor(dark);
                p.setTextSize(15);
                canvas.drawText("Aucun résultat",20,40,p);
                return;
            }

            int count = Math.min(20,vals.size());
            float max = 1;

            for (int i=0; i<count; i++)
                max = Math.max(max,vals.get(count-1-i));

            float left = 35;
            float bottom = h-30;
            float top = 15;
            float chartH = bottom-top;
            float step = (w-left-15)/count;

            p.setColor(0xffdddddd);
            p.setStrokeWidth(1);
            canvas.drawLine(left,top,left,bottom,p);
            canvas.drawLine(left,bottom,w-10,bottom,p);

            for (int i=0; i<count; i++) {

                float value = vals.get(count-1-i);
                float barH = (value/max)*(chartH-15);

                float x = left + i*step + 2;

                p.setColor(value >= 10 ? red :
                    value >= 2 ? blue : 0xff48a878);

                canvas.drawRect(
                    x,bottom-barH,
                    x+Math.max(2,step-4),bottom,p);
            }

            p.setColor(dark);
            p.setTextSize(11);
            canvas.drawText("Max x"+fmt(max),left,12,p);
            canvas.drawText("20 derniers résultats",left,bottom+22,p);
        }
    }
                 }
