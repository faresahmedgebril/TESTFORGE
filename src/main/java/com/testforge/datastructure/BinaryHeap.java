package com.testforge.datastructure;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.Objects;

public final class BinaryHeap<T> {
    private final ArrayList<T> values=new ArrayList<>();
    private final Comparator<? super T> comparator;
    public BinaryHeap(Comparator<? super T> comparator){this.comparator=Objects.requireNonNull(comparator);}
    public void offer(T value){values.add(Objects.requireNonNull(value));up(values.size()-1);}
    public T peek(){if(values.isEmpty())throw new NoSuchElementException("Heap is empty.");return values.get(0);}
    public T poll(){
        if(values.isEmpty())throw new NoSuchElementException("Heap is empty.");
        T result=values.get(0),last=values.remove(values.size()-1);
        if(!values.isEmpty()){values.set(0,last);down(0);}
        return result;
    }
    public int size(){return values.size();}
    public boolean isEmpty(){return values.isEmpty();}
    private void up(int i){
        while(i>0){int p=(i-1)/2;if(comparator.compare(values.get(i),values.get(p))>=0)break;swap(i,p);i=p;}
    }
    private void down(int i){
        while(true){
            int l=i*2+1,r=l+1,s=i;
            if(l<values.size()&&comparator.compare(values.get(l),values.get(s))<0)s=l;
            if(r<values.size()&&comparator.compare(values.get(r),values.get(s))<0)s=r;
            if(s==i)return;swap(i,s);i=s;
        }
    }
    private void swap(int a,int b){T t=values.get(a);values.set(a,values.get(b));values.set(b,t);}
}
