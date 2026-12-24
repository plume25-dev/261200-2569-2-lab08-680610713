package Lab08_Warat;

import java.util.Comparator;

/** shortlex: คำสั้นมาก่อน ถ้ายาวเท่ากันเรียงตามตัวอักษรโดยไม่สนตัวเล็กตัวใหญ่ */
public class ShortlexComparator implements Comparator<String> {

    @Override
    public int compare(String s1, String s2) {
        if (s1.length() != s2.length()) {
            return Integer.compare(s1.length(), s2.length());
        }
        return String.CASE_INSENSITIVE_ORDER.compare(s1, s2);
    }
}
