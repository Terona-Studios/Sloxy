package com.arkflame.flamecord.natives.compress;

import io.netty.buffer.ByteBuf;
import java.io.Closeable;
import java.util.zip.DataFormatException;

public interface Compressor extends Closeable {
   int OUTPUT_BUFFER_SIZE = 8192;

   void inflate(ByteBuf var1, ByteBuf var2, int var3) throws DataFormatException;

   void deflate(ByteBuf var1, ByteBuf var2) throws DataFormatException;

   boolean isNeedDirectBuffer();
}
