package ru.babayka.client;

public final class ClientTimer {
    private static volatile int remainingSeconds = 0;
    public static int getRemainingSeconds() { return remainingSeconds; }
    public static void setRemainingSeconds(int seconds) { remainingSeconds = Math.max(0, seconds); }
    private ClientTimer() {}
}
