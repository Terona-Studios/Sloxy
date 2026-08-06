package dev._2lstudios.flamecord.antibot.proxy;

import dev._2lstudios.flamecord.FlameCord;
import java.util.Collection;

public class ProxyRecurringCheck {
   public static void start(final Collection<ProxyLoadTask> proxyLoadTasks, final IPCollection proxies) {
      final long startTime = System.currentTimeMillis();
      (new Thread() {
         @Override
         public void run() {
            int taskCount = proxyLoadTasks.size();
            int finishedCount = 0;

            for (ProxyLoadTask loadingTask : proxyLoadTasks) {
               if (loadingTask.finished()) {
                  finishedCount++;
               }
            }

            if (finishedCount < taskCount) {
               String finishedPercentage = String.format("%.2f", (double)finishedCount / taskCount * 100.0);
               FlameCord.getInstance().getLoggerWrapper().info("Loading proxies (" + finishedPercentage + "%)");

               try {
                  Thread.sleep(2000L);
               } catch (InterruptedException var9) {
               }

               this.run();
            } else {
               long finishTime = 0L;

               for (ProxyLoadTask loadingTaskx : proxyLoadTasks) {
                  long loadingFinishTime = loadingTaskx.getFinishTime();
                  if (loadingFinishTime > finishTime) {
                     finishTime = loadingFinishTime;
                  }
               }

               String timeTook = String.format("%.2f", (finishTime - startTime) / 1000.0);
               FlameCord.getInstance().getLoggerWrapper().info("Loaded a total of " + proxies.size() + " proxies to the database (" + timeTook + "s)!");
            }
         }
      }).start();
   }
}
