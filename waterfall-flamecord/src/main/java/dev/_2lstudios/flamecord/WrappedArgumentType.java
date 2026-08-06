package dev._2lstudios.flamecord;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Arrays;
import lombok.Generated;

public class WrappedArgumentType implements ArgumentType<Object> {
   public final String actualKey;
   public final int actualIntKey;
   public final byte[] actualPayload;

   @Override
   public Object parse(StringReader stringReader) throws CommandSyntaxException {
      throw new UnsupportedOperationException("Not supported.");
   }

   @Generated
   public WrappedArgumentType(String actualKey, int actualIntKey, byte[] actualPayload) {
      this.actualKey = actualKey;
      this.actualIntKey = actualIntKey;
      this.actualPayload = actualPayload;
   }

   @Generated
   public String getActualKey() {
      return this.actualKey;
   }

   @Generated
   public int getActualIntKey() {
      return this.actualIntKey;
   }

   @Generated
   public byte[] getActualPayload() {
      return this.actualPayload;
   }

   @Generated
   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof WrappedArgumentType other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (this.getActualIntKey() != other.getActualIntKey()) {
         return false;
      } else {
         Object this$actualKey = this.getActualKey();
         Object other$actualKey = other.getActualKey();
         return (this$actualKey == null ? other$actualKey == null : this$actualKey.equals(other$actualKey))
            ? Arrays.equals(this.getActualPayload(), other.getActualPayload())
            : false;
      }
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof WrappedArgumentType;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getActualIntKey();
      Object $actualKey = this.getActualKey();
      result = result * 59 + ($actualKey == null ? 43 : $actualKey.hashCode());
      return result * 59 + Arrays.hashCode(this.getActualPayload());
   }

   @Generated
   @Override
   public String toString() {
      return "WrappedArgumentType(actualKey="
         + this.getActualKey()
         + ", actualIntKey="
         + this.getActualIntKey()
         + ", actualPayload="
         + Arrays.toString(this.getActualPayload())
         + ")";
   }
}
