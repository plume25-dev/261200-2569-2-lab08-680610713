package Lab08_Warat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/** ลำดับของเซต */
public class SetOrder {

    /**
     * เซตเล็กมาก่อน ถ้าขนาดเท่ากัน เรียงสมาชิกด้วย cmp แล้วเทียบทีละคู่
     * คู่แรกที่ต่างเป็นตัวตัดสิน ถ้าเท่ากันทุกคู่คืน 0
     */
    public static <E> Comparator<Set<E>> setComparator(Comparator<E> cmp) {
        return (s1, s2) -> {
            if (s1.size() != s2.size()) {
                return Integer.compare(s1.size(), s2.size());
            }
            List<E> l1 = sorted(s1, cmp);
            List<E> l2 = sorted(s2, cmp);
            for (int i = 0; i < l1.size(); i++) {
                int c = cmp.compare(l1.get(i), l2.get(i));
                if (c != 0) {
                    return c;
                }
            }
            return 0;
        };
    }

    // list ใหม่ที่เรียงแล้ว ไม่แก้เซตเดิม
    private static <E> List<E> sorted(Set<E> s, Comparator<E> cmp) {
        List<E> list = new ArrayList<>(s);
        list.sort(cmp);
        return list;
    }
}
