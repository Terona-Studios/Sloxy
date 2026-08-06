package dev._2lstudios.flamecord.antibot.proxy;

import dev._2lstudios.flamecord.FlameCord;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Collection;
import java.util.logging.Level;

public class ProxyLoadTask {
   private ProxyCheck proxyCheck;
   private String website;
   private long finishTime = 0L;
   private boolean finished = false;

   public ProxyLoadTask(ProxyCheck proxyCheck, String website) {
      this.proxyCheck = proxyCheck;
      this.website = website;
   }

   public void finish() {
      this.finishTime = System.currentTimeMillis();
      this.finished = true;
   }

   public boolean finished() {
      return this.finished;
   }

   public void start(Collection<ProxyLoadTask> proxyLoadTasks) {
      (new Thread() {
         @Override
         public void run() {
            try {
               URL url = new URL(ProxyLoadTask.this.website);
               HttpURLConnection con = (HttpURLConnection)url.openConnection();
               con.setConnectTimeout(5000);
               con.setReadTimeout(5000);
               con.setRequestMethod("GET");
               int responseCode = con.getResponseCode();
               if (responseCode == 200) {
                  BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));

                  String inputLine;
                  while ((inputLine = in.readLine()) != null) {
                     if (!inputLine.startsWith("#")) {
                        ProxyLoadTask.this.proxyCheck.addProxy(inputLine);
                     }
                  }

                  in.close();
               } else {
                  FlameCord.getInstance().getLoggerWrapper().log(Level.INFO, "Failed to load proxies from " + ProxyLoadTask.this.website);
               }
            } catch (Exception var6) {
               FlameCord.getInstance().getLoggerWrapper().log(Level.INFO, "Error while loading proxies from " + ProxyLoadTask.this.website);
               var6.printStackTrace();
            }

            ProxyLoadTask.this.finish();
         }
      }).start();
   }

   public long getFinishTime() {
      return this.finishTime;
   }
}
