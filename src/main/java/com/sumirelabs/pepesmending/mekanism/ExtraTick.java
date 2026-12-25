package com.sumirelabs.pepesmending.mekanism;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * One more tick of a machine within the same game tick.
 * <p>
 * Machines hand part of their work to other threads, and leave what has to follow it for the end of the game tick. That
 * is too late if the machine ticks again right away, so an extra tick does all of it at once.
 */
public final class ExtraTick {

    /** Null while there is no extra tick. Other threads ask too, because they still work for other machines. */
    private static volatile Thread thread;

    private static final Queue<Runnable> FOLLOWING = new ArrayDeque<>();

    private ExtraTick() {}

    public static void run(Runnable tick) {
        thread = Thread.currentThread();
        try {
            tick.run();
            Runnable next;
            while ((next = FOLLOWING.poll()) != null) next.run();
        } finally {
            FOLLOWING.clear();
            thread = null;
        }
    }

    /** Whether the calling thread is in an extra tick. */
    public static boolean isRunning() {
        return thread == Thread.currentThread();
    }

    /** Runs a task at the end of the extra tick. */
    public static void follow(Runnable task) {
        FOLLOWING.add(task);
    }

}
