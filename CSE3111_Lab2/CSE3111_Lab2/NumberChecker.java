/**
 * NumberChecker.java
 * Number logic used by the server: prime check and palindrome check.
 */
public class NumberChecker {

    /** A prime is greater than 1 and divisible only by 1 and itself. */
    public static boolean isPrime(int number) {
        if (number <= 1) {
            return false;                 // 1, 0 and negative numbers are not prime
        }
        // Only test divisors up to the square root of the number.
        // "i <= number / i" means the same as "i * i <= number" but cannot overflow.
        for (int i = 2; i <= number / i; i++) {
            if (number % i == 0) {
                return false;
            }
        }
        return true;
    }

    /** A palindrome reads the same forward and backward. Negative numbers are not palindromes. */
    public static boolean isPalindrome(int number) {
        if (number < 0) {
            return false;
        }
        long original = number;           // long so reversing a big number cannot overflow
        long reversed = 0;
        while (original > 0) {
            reversed = reversed * 10 + original % 10;   // take the last digit and append it
            original = original / 10;                   // remove the last digit
        }
        return reversed == number;
    }

    private NumberChecker() {
    }
}
