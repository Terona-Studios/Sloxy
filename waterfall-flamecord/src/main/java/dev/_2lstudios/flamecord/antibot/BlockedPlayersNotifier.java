package dev._2lstudios.flamecord.antibot;

public class BlockedPlayersNotifier {
   private long currentWindowSecond;
   private int currentCount;
   private String firstSubject;
   private String readySingleSubject;
   private int readyCount;

   public synchronized void recordBlocked(String subject) {
      if (subject == null || subject.isEmpty()) {
         subject = "unknown";
      }

      long nowSecond = System.currentTimeMillis() / 1000L;
      if (nowSecond != this.currentWindowSecond) {
         this.flushCurrentWindowIfExpired(nowSecond);
         this.currentWindowSecond = nowSecond;
         this.currentCount = 0;
         this.firstSubject = null;
      }

      this.currentCount++;
      if (this.firstSubject == null) {
         this.firstSubject = subject;
      }
   }

   public synchronized BlockedPlayersNotifier.Summary drainReadySummary() {
      if (this.readyCount == 0) {
         return null;
      } else {
         BlockedPlayersNotifier.Summary summary = new BlockedPlayersNotifier.Summary(this.readySingleSubject, this.readyCount);
         this.readySingleSubject = null;
         this.readyCount = 0;
         return summary;
      }
   }

   private void flushCurrentWindowIfExpired(long nowSecond) {
      if (this.currentWindowSecond != nowSecond && this.currentCount > 0) {
         this.readySingleSubject = this.firstSubject;
         this.readyCount = this.currentCount;
         this.currentCount = 0;
         this.firstSubject = null;
      }
   }

   public static class Summary {
      private final String singleSubject;
      private final int count;

      public Summary(String singleSubject, int count) {
         this.singleSubject = singleSubject;
         this.count = count;
      }

      public String getSingleSubject() {
         return this.singleSubject;
      }

      public int getCount() {
         return this.count;
      }

      public boolean isSingle() {
         return this.count == 1;
      }
   }
}
