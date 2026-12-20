package fr.dominique.pilot;
import android.app.*;
import android.widget.*;
import android.content.*;
import android.appwidget.*;
public class Setup extends Activity{
 public void onCreate(android.os.Bundle b){
 super.onCreate(b);
 SharedPreferences p=getSharedPreferences("prefs",0);
 LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(45,90,45,45);
 TextView h=new TextView(this);h.setText("DOMINIQUE   /   Météo\n\nMétéo par Open-Meteo.com\nLe rappel reste affiché sans notification.\n");h.setTextSize(18);l.addView(h);
 EditText city=new EditText(this);city.setHint("Ville pour la météo");city.setSingleLine(true);city.setText(p.getString("city",""));l.addView(city);
 EditText n=new EditText(this);n.setHint("Mon rappel");n.setText(p.getString("note",""));l.addView(n);
 CheckBox t=new CheckBox(this);t.setText("Afficher les titres sur l’accueil");t.setChecked(p.getBoolean("titles",false));l.addView(t);
 Button a=new Button(this);a.setText("Autoriser la lecture de l’agenda");a.setOnClickListener(v->requestPermissions(new String[]{"android.permission.READ_CALENDAR"},1));l.addView(a);
 Button save=new Button(this);save.setText("Enregistrer");save.setOnClickListener(v->{
 SharedPreferences.Editor e=p.edit().putBoolean("titles",t.isChecked());
 String town=city.getText().toString().trim();
 if(!town.equals(p.getString("city","")))e.remove("sky");
 e.putString("city",town);
 String s=n.getText().toString().trim();if(s.isEmpty())e.remove("note");else e.putString("note",s);e.apply();sendBroadcast(new Intent(this,Panel.class).setAction("reload"));Toast.makeText(this,"Enregistré",Toast.LENGTH_SHORT).show();});l.addView(save);
 Button pin=new Button(this);pin.setText("Ajouter le widget");pin.setOnClickListener(v->{
 if(!AppWidgetManager.getInstance(this).requestPinAppWidget(new ComponentName(this,Panel.class),null,null))Toast.makeText(this,"Appui long sur l’accueil puis Widgets",Toast.LENGTH_LONG).show();});l.addView(pin);
 ScrollView sc=new ScrollView(this);sc.addView(l);setContentView(sc);
 }
 public void onRequestPermissionsResult(int r,String[] a,int[] g){super.onRequestPermissionsResult(r,a,g);Panel.refresh(this);}
}
