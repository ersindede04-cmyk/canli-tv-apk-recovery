package com.canlitv.independent;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.text.InputType;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    static class Channel { String name,url; Channel(String n,String u){name=n;url=u;} }
    private final ArrayList<Channel> channels=new ArrayList<>();
    private ExoPlayer player; private PlayerView playerView; private LinearLayout channelList;
    private EditText playlistUrl; private TextView status;
    private final ExecutorService io=Executors.newSingleThreadExecutor();
    @Override public void onCreate(Bundle state){
        super.onCreate(state); getWindow().setStatusBarColor(Color.rgb(12,18,28)); getWindow().setNavigationBarColor(Color.BLACK);
        player=new ExoPlayer.Builder(this).build();
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(Color.rgb(12,18,28));
        TextView title=new TextView(this); title.setText("CANLI TV"); title.setTextColor(Color.WHITE); title.setTextSize(22); title.setGravity(Gravity.CENTER_VERTICAL); title.setPadding(16,10,16,10); root.addView(title);
        LinearLayout entry=new LinearLayout(this); entry.setPadding(10,4,10,8);
        playlistUrl=new EditText(this); playlistUrl.setSingleLine(true); playlistUrl.setTextColor(Color.WHITE); playlistUrl.setHintTextColor(Color.LTGRAY); playlistUrl.setHint("M3U kanal listesi URL'si"); playlistUrl.setInputType(InputType.TYPE_TEXT_VARIATION_URI); entry.addView(playlistUrl,new LinearLayout.LayoutParams(0,dp(52),1));
        Button load=new Button(this); load.setText("Yükle"); entry.addView(load); root.addView(entry);
        status=new TextView(this); status.setTextColor(Color.LTGRAY); status.setPadding(14,2,14,8); status.setText("Kullanma izniniz olan M3U kanal listesinin adresini girin."); root.addView(status);
        playerView=new PlayerView(this); playerView.setPlayer(player); playerView.setUseController(true); root.addView(playerView,new LinearLayout.LayoutParams(-1,dp(220)));
        ScrollView scroll=new ScrollView(this); channelList=new LinearLayout(this); channelList.setOrientation(LinearLayout.VERTICAL); scroll.addView(channelList); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root); load.setOnClickListener(v->loadPlaylist(playlistUrl.getText().toString().trim()));
    }
    private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
    private void loadPlaylist(String address){
        if(!(address.startsWith("https://")||address.startsWith("http://"))){status.setText("Geçerli bir http/https M3U adresi girin.");return;}
        status.setText("Kanal listesi yükleniyor…");
        io.execute(()->{ArrayList<Channel> found=new ArrayList<>(); HttpURLConnection c=null;
            try{
                c=(HttpURLConnection)new URL(address).openConnection(); c.setConnectTimeout(15000); c.setReadTimeout(20000); c.setRequestProperty("User-Agent","CanliTVIndependent/1.0");
                if(c.getResponseCode()<200||c.getResponseCode()>=300)throw new Exception("HTTP "+c.getResponseCode());
                BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8")); String line,name="Kanal";
                while((line=r.readLine())!=null){line=line.trim(); if(line.startsWith("#EXTINF")){int comma=line.lastIndexOf(',');name=comma>=0?line.substring(comma+1).trim():"Kanal";}
                    else if(!line.isEmpty()&&!line.startsWith("#")&&(line.startsWith("http://")||line.startsWith("https://"))){found.add(new Channel(name,line));name="Kanal";}}
                r.close();
                runOnUiThread(()->{channels.clear();channels.addAll(found);channelList.removeAllViews();for(int i=0;i<channels.size();i++){final int ix=i;Button item=new Button(this);item.setText(channels.get(i).name);item.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);item.setOnClickListener(v->play(ix));channelList.addView(item,new LinearLayout.LayoutParams(-1,dp(50)));}status.setText(channels.size()+" kanal yüklendi.");});
            }catch(Exception e){runOnUiThread(()->status.setText("Liste yüklenemedi: "+e.getMessage()));}finally{if(c!=null)c.disconnect();}
        });
    }
    private void play(int index){
        Channel ch=channels.get(index);status.setText("Açılıyor: "+ch.name);player.setMediaItem(MediaItem.fromUri(ch.url));player.prepare();player.play();
    }
    @Override protected void onStop(){super.onStop();if(player!=null)player.pause();}
    @Override protected void onDestroy(){super.onDestroy();if(player!=null)player.release();io.shutdownNow();}
}
