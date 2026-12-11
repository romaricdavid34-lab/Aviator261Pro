package com.example.aviator261pro;
import android.app.*; import android.os.*; import android.graphics.Color; import android.content.*; import android.net.Uri; import android.view.Gravity; import android.widget.*; import java.util.*; import java.util.regex.*;
import com.google.mlkit.vision.common.InputImage; import com.google.mlkit.vision.text.Text; import com.google.mlkit.vision.text.TextRecognition; import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
public class MainActivity extends Activity {
 ArrayList<Float> vals=new ArrayList<>(); LinearLayout body; TextView stats; EditText entry; static final int PICK=8; int dark=Color.rgb(25,25,30),red=Color.rgb(200,45,52);
 public void onCreate(Bundle b){super.onCreate(b);String s=prefs().getString("h","");if(!s.isEmpty())for(String x:s.split(","))try{vals.add(Float.parseFloat(x));}catch(Exception e){} home();}
 android.content.SharedPreferences prefs(){return getSharedPreferences("a",0);}
 TextView t(String s,int z,int c){TextView v=new TextView(this);v.setText(s);v.setTextSize(z);v.setTextColor(c);v.setPadding(8,8,8,8);return v;}
 Button b(String s){Button x=new Button(this);x.setText(s);return x;}
 void base(String title){LinearLayout page=new LinearLayout(this);page.setOrientation(1);page.setPadding(14,12,14,12);page.setBackgroundColor(0xfff7f7f9);TextView h=t("✈ AVIATOR 261 PRO",22,-1);h.setGravity(Gravity.CENTER);h.setBackgroundColor(dark);page.addView(h);page.addView(t(title,19,dark));ScrollView sc=new ScrollView(this);body=new LinearLayout(this);body.setOrientation(1);body.setPadding(8,8,8,8);sc.addView(body);page.addView(sc,new LinearLayout.LayoutParams(-1,0,1));LinearLayout nav=new LinearLayout(this);Button hbtn=b("Accueil"),m=b("Manuel"),his=b("Historique");nav.addView(hbtn,new LinearLayout.LayoutParams(0,-2,1));nav.addView(m,new LinearLayout.LayoutParams(0,-2,1));nav.addView(his,new LinearLayout.LayoutParams(0,-2,1));page.addView(nav);setContentView(page);hbtn.setOnClickListener(v->home());m.setOnClickListener(v->manual());his.setOnClickListener(v->history());}
 void home(){base("Tableau de bord");stats=t("",16,dark);body.addView(stats);refresh();Button o=b("Lire une capture d'écran Bet261 (OCR)");body.addView(o);o.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_GET_CONTENT);i.setType("image/*");startActivityForResult(Intent.createChooser(i,"Choisir une capture"),PICK);});body.addView(t("Misafidiana screenshot ao amin'ny galerie. Haseho aloha ireo isa hita mba hohamarininao. Tsy mamaky live screen ity kinova ity.",14,dark));Button a=b("Ajouter manuellement");body.addView(a);a.setOnClickListener(v->manual());body.addView(t("Tsy maminavina ny prochain crash. Mety diso ny OCR: hamarino ny isa alohan'ny hitahirizana.",14,red));}
 protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==PICK&&c==RESULT_OK&&d!=null){try{InputImage im=InputImage.fromFilePath(this,d.getData());TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).process(im).addOnSuccessListener(this::review).addOnFailureListener(e->toast("Tsy voavaky ilay sary."));}catch(Exception e){toast("Tsy afaka manokatra sary.");}}}
 ArrayList<String> parse(String raw){ArrayList<String> out=new ArrayList<>();Pattern p=Pattern.compile("(?<![\\d:])(\\d{1,3}[.,]\\d{1,2})");for(String line:raw.split("\\R")){String l=line.toLowerCase(Locale.ROOT);if(l.contains("mga")||l.contains("mise")||l.contains("gain")||l.contains("pari"))continue;Matcher m=p.matcher(line);while(m.find()){String s=m.group(1).replace(',','.');try{float f=Float.parseFloat(s);if(f>=1&&f<=100&&!out.contains(s))out.add(s);}catch(Exception e){}}}return out;}
 void review(Text text){ArrayList<String> found=parse(text.getText());base("Hamarino ny multipliers");if(found.isEmpty()){body.addView(t("Tsy nahita multiplier. Andramo recadrer ny laharan'ny résultats.",15,red));return;}body.addView(t("Esory ny marika amin'ireo isa tsy multiplier. Jereo tsara alohan'ny hitahirizana.",14,dark));ArrayList<CheckBox> checks=new ArrayList<>();for(String s:found){CheckBox cb=new CheckBox(this);cb.setText("x"+s);cb.setChecked(true);checks.add(cb);body.addView(cb);}Button save=b("Tehirizo ireo voafidy");body.addView(save);save.setOnClickListener(v->{int n=0;for(CheckBox cb:checks)if(cb.isChecked())try{vals.add(0,Float.parseFloat(cb.getText().toString().substring(1)));n++;}catch(Exception e){}persist();toast(n+" résultat voatahiry");home();});}

void manual(){
    base("Mode manuel");

    entry=new EditText(this);
    entry.setHint("Multiplier ohatra 2.50");
    entry.setInputType(8194);
    body.addView(entry);

    Button save=b("Enregistrer");
    body.addView(save);

    save.setOnClickListener(v->{
        try{
            float f=Float.parseFloat(
                entry.getText().toString().replace(',','.')
            );

            if(f<1 || f>1000000) throw new Exception();

            vals.add(0,f);
            persist();
            toast("Voatahiry");
            home();

        }catch(Exception e){
            toast("Ampidiro isa manomboka amin'ny 1.00");
        }
    });
}


 void history(){base("Historique");for(int i=0;i<vals.size();i++)body.addView(t((i+1)+". x"+String.format(Locale.US,"%.2f",vals.get(i)),16,dark));Button clear=b("Fafao ny historique");body.addView(clear);clear.setOnClickListener(v->{vals.clear();persist();history();});}
 void refresh(){if(vals.isEmpty()){stats.setText("Résultats: 0");return;}float sum=0;int a=0,z=0;for(float f:vals){sum+=f;if(f>=2)a++;if(f>=10)z++;}stats.setText("Résultats: "+vals.size()+"\nMoyenne: x"+String.format(Locale.US,"%.2f",sum/vals.size())+"\n≥x2: "+a+" | ≥x10: "+z);}
 void persist(){StringJoiner j=new StringJoiner(",");for(float f:vals)j.add(""+f);prefs().edit().putString("h",j.toString()).apply();}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
