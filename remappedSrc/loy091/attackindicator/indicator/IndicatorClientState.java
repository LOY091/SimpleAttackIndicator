package loy091.attackindicator.indicator;


public class IndicatorClientState {
    private static IndicatorState current = IndicatorState.HIDDEN;

    public static IndicatorState get() {
        return current;
    }

    public static void set(IndicatorState state) {
        current = state;
    }
}