package Lab08_Warat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** ทดสอบ equals, hashCode, toArray และ comparator แต่ละข้อพิมพ์ PASS / FAIL */
public class Lab08 {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testEquals();
        testInteroperability();
        testHashCode();
        testToArray();
        testShortlex();
        testSortSetsOfStrings();
        testSortSetsOfIntegers();
        testTotalOrderLaws();

        System.out.println();
        System.out.println("passed " + passed + ", failed " + failed);
    }

    private static void testEquals() {
        System.out.println("== equals ==");
        Set<String> a = setOf("hello", "world");
        Set<String> b = setOf("world", "hello");
        Set<String> c = setOf("hello", "world", "hello");
        check("different objects", false, a == b);
        check("reflexive", true, a.equals(a));
        check("insertion order does not matter", true, a.equals(b));
        check("symmetric", true, b.equals(a));
        check("transitive", true, b.equals(c) && a.equals(c));
        check("not equal to null", false, a.equals(null));
        check("different size", false, a.equals(setOf("hello")));
        check("same size, different elements", false, a.equals(setOf("hello", "java")));
        check("a list is not a set", false, a.equals(List.of("hello", "world")));
        check("empty sets", true, setOf().equals(setOf()));
        check("sets with null", true, setOf("a", null).equals(setOf(null, "a")));
        check("null is not a missing element", false, setOf("a", null).equals(setOf("a", "b")));
    }

    // เทียบกับ Set ของ Java ต้องได้ผลเดียวกันทั้งสองทิศ
    private static void testInteroperability() {
        System.out.println("== interoperability with Java sets ==");
        Set<String> mine = setOf("hello", "world");
        Set<String> hash = new HashSet<>(List.of("world", "hello"));
        Set<String> tree = new TreeSet<>(List.of("hello", "world"));
        check("mine equals HashSet", true, mine.equals(hash));
        check("HashSet equals mine", true, hash.equals(mine));
        check("mine equals TreeSet", true, mine.equals(tree));
        check("TreeSet equals mine", true, tree.equals(mine));
        check("mine equals Set.of", true, mine.equals(Set.of("hello", "world")));
        hash.add("java");
        check("mine not equal after HashSet changes", false, mine.equals(hash));
        check("HashSet not equal to mine", false, hash.equals(mine));
        check("empty mine equals empty TreeSet", true, setOf().equals(new TreeSet<>()));
    }

    private static void testHashCode() {
        System.out.println("== hashCode ==");
        Set<String> mine = setOf("hello", "world");
        check("equal sets, equal hash", mine.hashCode(), setOf("world", "hello").hashCode());
        check("same hash as HashSet", new HashSet<>(mine).hashCode(), mine.hashCode());
        check("same hash as TreeSet", new TreeSet<>(mine).hashCode(), mine.hashCode());
        check("empty set", 0, setOf().hashCode());
        check("null counts as 0", setOf("a").hashCode(), setOf("a", null).hashCode());

        Set<Set<Integer>> sets = new HashMapSet<>();
        sets.add(setOf(1, 2));
        check("set of sets rejects equal set", false, sets.add(setOf(2, 1)));
        check("found through a HashSet", true, sets.contains(new HashSet<>(List.of(1, 2))));
    }

    private static void testToArray() {
        System.out.println("== toArray ==");
        Set<Integer> s = setOf(3, 1, 2);
        Object[] objects = s.toArray();
        Arrays.sort(objects);
        check("toArray()", "[1, 2, 3]", Arrays.toString(objects));

        Integer[] small = s.toArray(new Integer[0]);
        Arrays.sort(small);
        check("toArray(T[]) too small makes new array", "[1, 2, 3]", Arrays.toString(small));

        Integer[] big = new Integer[5];
        check("toArray(T[]) big enough is reused", true, s.toArray(big) == big);
        check("null after last element", true, big[3] == null);

        objects[0] = 99;
        check("changing the array keeps the set", true, s.equals(setOf(1, 2, 3)));
        check("new ArrayList<>(set) works", 3, new ArrayList<>(s).size());
    }

    private static void testShortlex() {
        System.out.println("== shortlex ==");
        Comparator<String> shortlex = new ShortlexComparator();
        check("shorter first", true, shortlex.compare("so", "OOP") < 0);
        check("longer last", true, shortlex.compare("course", "OOP") > 0);
        check("same length, ignore case", true, shortlex.compare("ant", "BEE") < 0);
        check("same letters, different case", 0, shortlex.compare("OOP", "oop"));
        check("empty string first", true, shortlex.compare("", "a") < 0);

        List<String> words = new ArrayList<>(List.of("OOP", "course", "so", "EZ"));
        Collections.sort(words, Comparator.naturalOrder());
        check("natural order", "[EZ, OOP, course, so]", words.toString());
        Collections.sort(words, String.CASE_INSENSITIVE_ORDER);
        check("case-insensitive order", "[course, EZ, OOP, so]", words.toString());
        Collections.sort(words, shortlex);
        check("shortlex order", "[EZ, so, OOP, course]", words.toString());
    }

    // เซตชุดเดิม เปลี่ยน comparator ของสมาชิก ลำดับของเซตเปลี่ยนตาม
    private static void testSortSetsOfStrings() {
        System.out.println("== sort sets of strings ==");
        Set<String> a = setOf("course", "so");
        Set<String> b = new HashSet<>(List.of("OOP", "java"));
        Set<String> c = new TreeSet<>(List.of("apple", "zoo"));
        Set<String> d = setOf("zebra");
        List<Set<String>> sets = new ArrayList<>(List.of(a, b, c, d));

        Collections.sort(sets, SetOrder.setComparator(Comparator.<String>naturalOrder()));
        System.out.println("natural:          " + sets);
        check("natural", List.of(d, b, c, a), sets);

        Collections.sort(sets, SetOrder.setComparator(String.CASE_INSENSITIVE_ORDER));
        System.out.println("case-insensitive: " + sets);
        check("case-insensitive", List.of(d, c, a, b), sets);

        Collections.sort(sets, SetOrder.setComparator(new ShortlexComparator()));
        System.out.println("shortlex:         " + sets);
        check("shortlex", List.of(d, a, b, c), sets);
    }

    private static void testSortSetsOfIntegers() {
        System.out.println("== sort sets of integers ==");
        List<Set<Integer>> sets = new ArrayList<>(List.of(
                setOf(2, 3), setOf(1, 2, 3), setOf(9), setOf(1, 9), setOf(), setOf(1, 3)));

        Collections.sort(sets, SetOrder.setComparator(Comparator.<Integer>naturalOrder()));
        check("ascending elements", List.of(setOf(), setOf(9), setOf(1, 3), setOf(1, 9),
                setOf(2, 3), setOf(1, 2, 3)), sets);

        Collections.sort(sets, SetOrder.setComparator(Comparator.<Integer>reverseOrder()));
        check("descending elements", List.of(setOf(), setOf(9), setOf(1, 9), setOf(2, 3),
                setOf(1, 3), setOf(1, 2, 3)), sets);
    }

    // ลองกฎของ total order กับสับเซตทั้ง 16 ตัวของ {0,1,2,3} ทุกคู่ ทุกสามตัว
    private static void testTotalOrderLaws() {
        System.out.println("== total order laws ==");
        List<Set<Integer>> all = new ArrayList<>();
        for (int bits = 0; bits < 16; bits++) {
            Set<Integer> s = new HashMapSet<>();
            for (int i = 0; i < 4; i++) {
                if ((bits >> i & 1) == 1) {
                    s.add(i);
                }
            }
            all.add(s);
        }
        Comparator<Set<Integer>> cmp = SetOrder.setComparator(Comparator.<Integer>naturalOrder());
        boolean opposite = true;
        boolean zeroMeansEqual = true;
        boolean transitive = true;
        for (Set<Integer> x : all) {
            for (Set<Integer> y : all) {
                int xy = Integer.signum(cmp.compare(x, y));
                opposite &= xy == -Integer.signum(cmp.compare(y, x));
                zeroMeansEqual &= (xy == 0) == x.equals(y);
                for (Set<Integer> z : all) {
                    if (xy <= 0 && cmp.compare(y, z) <= 0) {
                        transitive &= cmp.compare(x, z) <= 0;
                    }
                }
            }
        }
        check("swapping arguments flips the sign", true, opposite);
        check("0 if and only if equal", true, zeroMeansEqual);
        check("transitive", true, transitive);
    }

    // สร้าง HashMapSet จากค่าที่ให้
    @SafeVarargs
    private static <T> Set<T> setOf(T... items) {
        Set<T> s = new HashMapSet<>();
        for (T item : items) {
            s.add(item);
        }
        return s;
    }

    // เทียบค่าที่ได้กับค่าที่ควรได้ แล้วนับผล
    private static void check(String name, Object expected, Object actual) {
        if (expected.equals(actual)) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name + ": expected " + expected + " but got " + actual);
        }
    }
}
