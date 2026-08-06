package com.arkflame.flamecord.natives;

import com.arkflame.flamecord.natives.compress.Compressor;
import com.arkflame.flamecord.natives.compress.CompressorFactory;
import com.arkflame.flamecord.natives.compress.JavaCompressor;
import com.arkflame.flamecord.natives.compress.LibdeflateCompressor;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

public class Natives {
   private static final CompressorFactory COMPRESSOR_FACTORY = loadAvailableCompressFactory();

   public static CompressorFactory getCompressorFactory() {
      return COMPRESSOR_FACTORY;
   }

   public static List<CompressorFactory> getAvailableCompressorFactories() {
      return Arrays.asList(new CompressorFactory() {
         @Override
         public String getName() {
            return "Libdeflate (linux_x86_64)";
         }

         @Override
         public boolean isCorrectEnvironment() {
            return NativeEnvironmentDetector.isLinux_X86_64();
         }

         @Override
         public String getNativePath() {
            return "/libdeflate_x86_64.so";
         }

         @Override
         public Compressor create(int level) {
            return new LibdeflateCompressor(level);
         }
      }, new CompressorFactory() {
         @Override
         public String getName() {
            return "Libdeflate (linux_aarch64)";
         }

         @Override
         public boolean isCorrectEnvironment() {
            return NativeEnvironmentDetector.isLinux_AARCH64();
         }

         @Override
         public String getNativePath() {
            return "/libdeflate_aarch64.so";
         }

         @Override
         public Compressor create(int level) {
            return new LibdeflateCompressor(level);
         }
      }, new CompressorFactory() {
         @Override
         public String getName() {
            return "Java";
         }

         @Override
         public boolean isCorrectEnvironment() {
            return true;
         }

         @Override
         public String getNativePath() {
            return null;
         }

         @Override
         public Compressor create(int level) {
            return new JavaCompressor(level);
         }
      });
   }

   public static CompressorFactory loadAvailableCompressFactory() {
      Iterator var0 = getAvailableCompressorFactories().iterator();

      CompressorFactory factory;
      while (true) {
         if (!var0.hasNext()) {
            throw new IllegalStateException("None of the compress factories recognized the environment!");
         }

         factory = (CompressorFactory)var0.next();
         if (factory.isCorrectEnvironment()) {
            String nativePath = factory.getNativePath();
            if (nativePath == null) {
               break;
            }

            try {
               copyAndLoadNative(nativePath);
               break;
            } catch (Exception var4) {
            }
         }
      }

      return factory;
   }

   private static void copyAndLoadNative(String path) {
      try {
         InputStream nativeLib = Natives.class.getResourceAsStream(path);
         if (nativeLib == null) {
            throw new IllegalStateException("Native library " + path + " not found.");
         } else {
            Path tempFile = Files.createTempFile("native-", path.substring(path.lastIndexOf(46)));
            Files.copy(nativeLib, tempFile, StandardCopyOption.REPLACE_EXISTING);
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
               try {
                  Files.deleteIfExists(tempFile);
               } catch (IOException var2x) {
               }
            }));

            try {
               System.load(tempFile.toAbsolutePath().toString());
            } catch (UnsatisfiedLinkError var4) {
               throw new RuntimeException("Unable to load native " + tempFile.toAbsolutePath(), var4);
            }
         }
      } catch (IOException var5) {
         throw new RuntimeException("Unable to copy natives", var5);
      }
   }
}
