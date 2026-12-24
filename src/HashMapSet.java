package Lab08_Warat;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;

/** เซตที่ใช้ key ของ HashMap เก็บสมาชิก (key ไม่ซ้ำ = สมาชิกไม่ซ้ำ) */
public class HashMapSet<E> implements Set<E> {

    // value ของทุก key ไม่ได้ใช้ ใส่ตัวเดียวกันหมด
    private static final Object PRESENT = new Object();
    private final HashMap<E, Object> map = new HashMap<>();

    public HashMapSet() {
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean isEmpty() {
        return map.isEmpty();
    }

    /** มี o ในเซตไหม */
    @Override
    public boolean contains(Object o) {
        return map.containsKey(o);
    }

    /** true ถ้าเพิ่มได้ (put คืน null = key ใหม่), false ถ้ามีอยู่แล้ว */
    @Override
    public boolean add(E e) {
        return map.put(e, PRESENT) == null;
    }

    /** true ถ้าลบได้, false ถ้าไม่มี o */
    @Override
    public boolean remove(Object o) {
        return map.remove(o) != null;
    }

    /** วนผ่าน key ของ map (it.remove() ลบออกจากเซตจริง) */
    @Override
    public Iterator<E> iterator() {
        return map.keySet().iterator();
    }

    /** this ⊇ c */
    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) {
                return false;
            }
        }
        return true;
    }

    /** this ← this ∪ c, true ถ้าเซตเปลี่ยน */
    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) {
            if (add(e)) {
                changed = true;
            }
        }
        return changed;
    }

    /** this ← this ∩ c, ลบผ่าน iterator กัน ConcurrentModificationException */
    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Iterator<E> it = iterator();
        while (it.hasNext()) {
            if (!c.contains(it.next())) {
                it.remove();
                changed = true;
            }
        }
        return changed;
    }

    /** this ← this − c, true ถ้าเซตเปลี่ยน */
    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) {
            if (remove(o)) {
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public void clear() {
        map.clear();
    }

    /** รูปแบบ [a, b, c] ลำดับไม่แน่นอน */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (E e : this) {
            if (!first) {
                sb.append(", ");
            }
            sb.append(e);
            first = false;
        }
        return sb.append("]").toString();
    }

    /** สมาชิกทุกตัวใน array ใหม่ */
    @Override
    public Object[] toArray() {
        return map.keySet().toArray();
    }

    /** ใส่ลงใน a ถ้าพอ ไม่พอสร้าง array ใหม่ชนิดเดียวกับ a */
    @Override
    public <T> T[] toArray(T[] a) {
        return map.keySet().toArray(a);
    }

    /** เท่ากับ Set ทุกแบบที่มีสมาชิกเหมือนกัน (เช็กผ่าน Set ไม่ใช่ HashMapSet) */
    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        return o instanceof Set<?> other
                && size() == other.size()
                && containsAll(other);
    }

    /** ผลบวก hashCode ของสมาชิก ลำดับจึงไม่มีผล และตรงกับ Set ของ Java */
    @Override
    public int hashCode() {
        int sum = 0;
        for (E e : this) {
            sum += (e == null) ? 0 : e.hashCode();
        }
        return sum;
    }
}
