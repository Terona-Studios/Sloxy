package dev._2lstudios.flamecord.forge;

import lombok.NonNull;
import net.md_5.bungee.UserConnection;
import net.md_5.bungee.forge.ForgeClientHandler;

public class ModernForgeClientHandler extends ForgeClientHandler {
   public ModernForgeClientHandler(@NonNull UserConnection con) {
      super(con);
      if (con == null) {
         throw new NullPointerException("con is marked non-null but is null");
      }
   }

   @Override
   public void resetHandshake() {
   }
}
