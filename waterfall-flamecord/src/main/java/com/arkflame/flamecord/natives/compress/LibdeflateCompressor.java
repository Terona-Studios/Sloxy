package com.arkflame.flamecord.natives.compress;

import com.arkflame.natives.compression.NativeZlibDeflate;
import com.arkflame.natives.compression.NativeZlibInflate;
import com.google.common.base.Preconditions;
import io.netty.buffer.ByteBuf;
import java.util.zip.DataFormatException;

public class LibdeflateCompressor implements Compressor {
   private final long inflateCtx;
   private final long deflateCtx;
   private boolean disposed = false;

   public LibdeflateCompressor(int level) {
      int correctedLevel = level == -1 ? 6 : level;
      if (correctedLevel <= 12 && correctedLevel >= 1) {
         this.inflateCtx = NativeZlibInflate.init();
         this.deflateCtx = NativeZlibDeflate.init(correctedLevel);
      } else {
         throw new IllegalArgumentException("Invalid compression level " + level);
      }
   }

   @Override
   public void inflate(ByteBuf source, ByteBuf destination, int uncompressedSize) throws DataFormatException {
      this.ensureNotDisposed();
      destination.ensureWritable(uncompressedSize);
      if (source.hasMemoryAddress() && destination.hasMemoryAddress()) {
         long sourceAddress = source.memoryAddress() + source.readerIndex();
         long destinationAddress = destination.memoryAddress() + destination.writerIndex();
         boolean success = NativeZlibInflate.process(this.inflateCtx, sourceAddress, source.readableBytes(), destinationAddress, uncompressedSize);
         if (!success) {
            throw new DataFormatException("Failed to inflate data");
         } else {
            destination.writerIndex(destination.writerIndex() + uncompressedSize);
            source.readerIndex(source.writerIndex());
         }
      } else {
         int srcLength = source.readableBytes();
         byte[] srcArray;
         int srcOffset;
         if (source.hasArray()) {
            srcArray = source.array();
            srcOffset = source.arrayOffset() + source.readerIndex();
         } else {
            srcArray = new byte[srcLength];
            source.readBytes(srcArray);
            srcOffset = 0;
         }

         byte[] dstArray;
         int dstOffset;
         if (destination.hasArray()) {
            dstArray = destination.array();
            dstOffset = destination.arrayOffset() + destination.writerIndex();
         } else {
            dstArray = new byte[uncompressedSize];
            dstOffset = 0;
         }

         boolean success = NativeZlibInflate.processHeap(this.inflateCtx, srcArray, srcOffset, srcLength, dstArray, dstOffset, uncompressedSize);
         if (!success) {
            throw new DataFormatException("Failed to inflate data on heap");
         } else {
            if (destination.hasArray()) {
               destination.writerIndex(destination.writerIndex() + uncompressedSize);
            } else {
               destination.writeBytes(dstArray, 0, uncompressedSize);
            }

            source.readerIndex(source.writerIndex());
         }
      }
   }

   @Override
   public void deflate(ByteBuf source, ByteBuf destination) throws DataFormatException {
      this.ensureNotDisposed();
      if (source.hasMemoryAddress() && destination.hasMemoryAddress()) {
         long sourceAddress = source.memoryAddress() + source.readerIndex();
         int sourceLength = source.readableBytes();

         while (true) {
            long destinationAddress = destination.memoryAddress() + destination.writerIndex();
            int destinationLength = destination.writableBytes();
            int produced = NativeZlibDeflate.process(this.deflateCtx, sourceAddress, sourceLength, destinationAddress, destinationLength);
            if (produced > 0) {
               destination.writerIndex(destination.writerIndex() + produced);
               source.readerIndex(source.writerIndex());
               return;
            }

            if (produced != 0) {
               throw new DataFormatException("libdeflate returned error code " + produced);
            }

            destination.ensureWritable(destination.capacity() * 2);
         }
      } else {
         int srcLength = source.readableBytes();
         byte[] srcArray;
         int srcOffset;
         if (source.hasArray()) {
            srcArray = source.array();
            srcOffset = source.arrayOffset() + source.readerIndex();
         } else {
            srcArray = new byte[srcLength];
            source.readBytes(srcArray);
            srcOffset = 0;
         }

         while (true) {
            int dstLength = destination.writableBytes();
            byte[] dstArray;
            int dstOffset;
            if (destination.hasArray()) {
               dstArray = destination.array();
               dstOffset = destination.arrayOffset() + destination.writerIndex();
            } else {
               dstArray = new byte[dstLength];
               dstOffset = 0;
            }

            int producedx = NativeZlibDeflate.processHeap(this.deflateCtx, srcArray, srcOffset, srcLength, dstArray, dstOffset, dstLength);
            if (producedx > 0) {
               if (destination.hasArray()) {
                  destination.writerIndex(destination.writerIndex() + producedx);
               } else {
                  destination.writeBytes(dstArray, 0, producedx);
               }

               source.readerIndex(source.writerIndex());
               return;
            }

            if (producedx != 0) {
               throw new DataFormatException("libdeflate returned error code " + producedx + " on heap");
            }

            destination.ensureWritable(destination.capacity() * 2);
         }
      }
   }

   private void ensureNotDisposed() {
      Preconditions.checkState(!this.disposed, "Object already disposed");
   }

   @Override
   public void close() {
      if (!this.disposed) {
         NativeZlibInflate.free(this.inflateCtx);
         NativeZlibDeflate.free(this.deflateCtx);
      }

      this.disposed = true;
   }

   @Override
   public boolean isNeedDirectBuffer() {
      return false;
   }
}
