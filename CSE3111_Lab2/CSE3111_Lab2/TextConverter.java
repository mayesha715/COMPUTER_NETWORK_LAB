/**
 * TextConverter.java
 * Text logic used by the server: capital letters -> small letters.
 */
public class TextConverter {

    /** Converts every capital letter to a small letter; digits and symbols stay the same. */
    public static String toLowerCase(String text) {
        return text.toLowerCase();
    }

    private TextConverter() {
    }
}
