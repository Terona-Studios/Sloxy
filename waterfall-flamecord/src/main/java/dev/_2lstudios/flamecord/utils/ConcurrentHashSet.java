package dev._2lstudios.flamecord.utils;

import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;

public class ConcurrentHashSet<E> implements Iterable<E> {
   private final ConcurrentHashMap<E, Boolean> map = new ConcurrentHashMap<>();

   public boolean add(E element) {
      return this.map.putIfAbsent(element, Boolean.TRUE) == null;
   }

   public boolean contains(E element) {
      return this.map.containsKey(element);
   }

   public boolean remove(E element) {
      return this.map.remove(element) != null;
   }

   public int size() {
      return this.map.size();
   }

   @Override
   public Iterator<E> iterator() {
      return this.map.keySet().iterator();
   }
}
