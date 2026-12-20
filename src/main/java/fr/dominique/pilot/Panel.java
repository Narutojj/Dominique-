package fr.dominique.pilot;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.widget.*;
import android.net.Uri;
import android.provider.CalendarContract.Instances;
import java.net.*;
import java.util.*;
import org.json.*;
public class Panel extends AppWidgetProvider {
 static PendingIntent link(Context c,int id,Intent i){return PendingIntent.getActivity(c,id,i,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);}
 static Intent web(String url){return new Intent(Intent.ACTION_VIEW,Uri.parse(url));}
 static void refresh(Context c){
 RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.panel);
 SharedPreferences p=c.getSharedPreferences("prefs",0);
 v.setTextViewText(R.id.sky,p.getString("sky","Configurer la ville dans Dominique")+"  ↻");
 v.setTextViewText(R.id.note,"✎   "+p.getString("note","Ajouter un rappel"));
 v.setOnClickPendingIntent(R.id.note,link(c,1,new Intent(c,Setup.class)));
 v.setOnClickPendingIntent(R.id.chat,link(c,2,web("https://chatgpt.com/")));
 v.setOnClickPendingIntent(R.id.mail,link(c,3,web("https://mail.google.com/mail/u/0/#search/is%3Aimportant%20is%3Aunread")));
 v.setOnClickPendingIntent(R.id.sky,PendingIntent.getBroadcast(c,4,new Intent(c,Panel.class).setAction("reload"),PendingIntent.FLAG_IMMUTABLE));
 long now=System.currentTimeMillis();
 String s="Agenda · activer dans Dominique";
 if(c.checkSelfPermission("android.permission.READ_CALENDAR")==0){
 s="Agenda · rien sous 7 jours";
 try(android.database.Cursor r=Instances.query(c.getContentResolver(),new String[]{"begin","title","allDay"},now,now+604800000L)){
 while(r!=null && r.moveToNext()){
 if(r.getLong(0)<now||r.getInt(2)!=0)continue;
 s=android.text.format.DateFormat.format("EEE dd HH:mm",r.getLong(0))+"   "+(p.getBoolean("titles",false)?r.getString(1):"Rendez-vous");break;}
 }catch(Exception e){s="Agenda indisponible";}
 }
 v.setTextViewText(R.id.agenda,s);
 v.setOnClickPendingIntent(R.id.agenda,link(c,5,c.checkSelfPermission("android.permission.READ_CALENDAR")==0?web("https://calendar.google.com/"):new Intent(c,Setup.class)));
 AppWidgetManager.getInstance(c).updateAppWidget(new ComponentName(c,Panel.class),v);
 }
 public void onReceive(Context c,Intent i){
 refresh(c);
 if(!("reload".equals(i.getAction())||AppWidgetManager.ACTION_APPWIDGET_UPDATE.equals(i.getAction())))return;
 SharedPreferences prefs=c.getSharedPreferences("prefs",0);
 String city=prefs.getString("city","");
 if(city.isEmpty())return;
 PendingResult token=goAsync();
 new Thread(()->{
 try{
 URLConnection geo=new URL("https://geocoding-api.open-meteo.com/v1/search?count=1&language=fr&name="+Uri.encode(city)).openConnection();
 geo.setConnectTimeout(1800);geo.setReadTimeout(1800);
 JSONObject place;
 try(Scanner scan=new Scanner(geo.getInputStream(),"UTF-8")){
 place=new JSONObject(scan.useDelimiter("\\A").next()).getJSONArray("results").getJSONObject(0);}
 URLConnection u=new URL("https://api.open-meteo.com/v1/forecast?latitude="+place.getDouble("latitude")+"&longitude="+place.getDouble("longitude")+"&current=temperature_2m,weather_code").openConnection();
 u.setConnectTimeout(1800);u.setReadTimeout(1800);
 try(Scanner input=new Scanner(u.getInputStream(),"UTF-8")){
 JSONObject j=new JSONObject(input.useDelimiter("\\A").next()).getJSONObject("current");
 int w=j.getInt("weather_code");
 String a=w==0?"Ciel clair":w<4?"Nuages":w<50?"Brume":w<70?"Pluie":w<80?"Neige":w<85?"Averses":w<90?"Neige":"Orage";
 if(!city.equals(prefs.getString("city","")))return;
 prefs.edit().putString("sky",place.getString("name")+"  "+Math.round(j.getDouble("temperature_2m"))+"°  "+a+" · "+android.text.format.DateFormat.format("dd/MM HH:mm",System.currentTimeMillis())).apply();
 }
 refresh(c);
 }catch(Exception ignored){
 if(city.equals(prefs.getString("city",""))&&!prefs.contains("sky")){
 prefs.edit().putString("sky","Météo indisponible · vérifier la ville").apply();refresh(c);}}finally{token.finish();}
 }).start();
 }
}
