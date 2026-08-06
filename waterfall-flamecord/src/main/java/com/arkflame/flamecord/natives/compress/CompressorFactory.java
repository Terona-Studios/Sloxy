package com.arkflame.flamecord.natives.compress;

public interface CompressorFactory {
   String getName();

   boolean isCorrectEnvironment();

   String getNativePath();

   Compressor create(int var1);
}
