package kr.ikhan.api.common;

/** ko/en 두 칸 중 요청 언어에 맞는 값을 고른다. 영어 값이 비어 있으면 한국어로 대체. */
public final class Locales {
    private Locales() {}

    public static boolean isEnglish(String locale) {
        return locale != null && locale.toLowerCase().startsWith("en");
    }

    public static String pick(String locale, String ko, String en) {
        if (isEnglish(locale) && en != null && !en.isBlank()) {
            return en;
        }
        return ko;
    }
}
