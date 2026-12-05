package com.testforge.datastructure;
import java.util.Objects;

public final class HashTable<K,V> {
    private static final class Entry<K,V> {
        final K key; V value; Entry<K,V> next;
        Entry(K k,V v,Entry<K,V> n){key=k;value=v;next=n;}
    }
    private Entry<K,V>[] buckets; private int size;
    public HashTable(){this(16);}
    @SuppressWarnings("unchecked") public HashTable(int capacity){
        if(capacity<2) throw new IllegalArgumentException("Capacity must be at least 2.");
        buckets=(Entry<K,V>[])new Entry[capacity];
    }
    public void put(K key,V value){
        Objects.requireNonNull(key,"Key is required.");
        Objects.requireNonNull(value,"Null values are not supported.");
        int i=index(key);
        for(Entry<K,V> e=buckets[i];e!=null;e=e.next) if(e.key.equals(key)){e.value=value;return;}
        buckets[i]=new Entry<>(key,value,buckets[i]); size++;
        if((double)size/buckets.length>0.75) resize();
    }
    public V get(K key){
        Objects.requireNonNull(key,"Key is required.");
        for(Entry<K,V> e=buckets[index(key)];e!=null;e=e.next) if(e.key.equals(key)) return e.value;
        return null;
    }
    public boolean containsKey(K key){return get(key)!=null;}
    public V remove(K key){
        Objects.requireNonNull(key,"Key is required.");
        int i=index(key); Entry<K,V> prev=null,cur=buckets[i];
        while(cur!=null){
            if(cur.key.equals(key)){if(prev==null)buckets[i]=cur.next;else prev.next=cur.next;size--;return cur.value;}
            prev=cur;cur=cur.next;
        }
        return null;
    }
    public int size(){return size;}
    public boolean isEmpty(){return size==0;}
    private int index(K key){return (key.hashCode()&0x7fffffff)%buckets.length;}
    @SuppressWarnings("unchecked") private void resize(){
        Entry<K,V>[] old=buckets; buckets=(Entry<K,V>[])new Entry[old.length*2]; size=0;
        for(Entry<K,V> h:old) for(Entry<K,V> e=h;e!=null;e=e.next) put(e.key,e.value);
    }
}
