package com.testforge.datastructure;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HashTableTest {
    @Test void storesAndUpdatesValues(){
        HashTable<String,Integer> map=new HashTable<>();
        map.put("case-1",10);map.put("case-1",11);
        assertEquals(11,map.get("case-1"));assertEquals(1,map.size());
    }
    @Test void resizesWithoutLosingEntries(){
        HashTable<Integer,String> map=new HashTable<>(2);
        for(int i=0;i<100;i++)map.put(i,"v"+i);
        for(int i=0;i<100;i++)assertEquals("v"+i,map.get(i));
        assertEquals(100,map.size());
    }
    @Test void removesMissingAndExistingKeys(){
        HashTable<String,String> map=new HashTable<>();
        map.put("a","alpha");assertEquals("alpha",map.remove("a"));
        assertNull(map.remove("missing"));assertTrue(map.isEmpty());
    }
    @Test void rejectsNullKeyAndNullValue(){
        HashTable<String,String> map=new HashTable<>();
        assertThrows(NullPointerException.class,()->map.put(null,"x"));
        assertThrows(NullPointerException.class,()->map.put("x",null));
    }
}
