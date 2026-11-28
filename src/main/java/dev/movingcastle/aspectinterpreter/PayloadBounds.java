package dev.movingcastle.aspectinterpreter;

/** Pure bound check for received payload counts (no Minecraft classes, so it is unit-testable). */
final class PayloadBounds {
    private PayloadBounds() {}

    /** True when a received count is possible: not negative and not above what the client's registry could hold. */
    static boolean within(int n, int max) {
        return n >= 0 && n <= max;
    }
}
