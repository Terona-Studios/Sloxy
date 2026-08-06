package dev._2lstudios.flamecord.antibot.utils;

import dev._2lstudios.flamecord.FlameCord;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.HashSet;
import java.util.Set;

public class Whitelist {
   private String fileName;
   private Set<String> loadedEntries = new HashSet<>();
   private Set<String> newEntries = new HashSet<>();

   public Whitelist(String fileName) {
      this.fileName = fileName;
   }

   public void add(String entry) {
      if (entry != null) {
         if (!this.loadedEntries.contains(entry)) {
            this.newEntries.add(entry);
            this.loadedEntries.add(entry);
         }
      }
   }

   public void load() {
      String line;
      try (BufferedReader reader = new BufferedReader(new FileReader(this.fileName))) {
         while ((line = reader.readLine()) != null) {
            this.loadedEntries.add(line);
         }
      } catch (FileNotFoundException var6) {
      } catch (Exception var7) {
         FlameCord.getInstance().getLoggerWrapper().info("Error while loading whitelisted items from file.");
      }
   }

   public void save() {
      File file = new File(this.fileName);
      if (!file.exists()) {
         File parentDir = file.getParentFile();
         if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
         }
      }

      try (PrintWriter writer = new PrintWriter(new FileWriter(this.fileName, true))) {
         for (String item : this.newEntries) {
            writer.println(item);
         }

         this.newEntries.clear();
      } catch (Exception var7) {
         FlameCord.getInstance().getLoggerWrapper().info("Error while saving whitelisted items to file.");
      }
   }

   public void clear() {
      this.loadedEntries.clear();
      this.newEntries.clear();
   }

   public boolean contains(String entry) {
      return this.loadedEntries.contains(entry);
   }
}
