package com.sumirelabs.pepesmending.cleanroom;

import org.apache.logging.log4j.LogManager;

import com.sumirelabs.pepesmending.Reference;

import net.minecraftforge.fml.common.eventhandler.IEventListener;
import net.minecraftforge.fml.common.eventhandler.ListenerList;

/** The {@link EventDispatcher}s of one event bus, one for each event that happens often. Several threads may use it. */
public final class EventDispatchers {

    private static final int OFTEN = 2000;

    /** Found by the identity of the list, which Forge never replaces. Always has empty places. */
    private volatile Entry[] table = new Entry[64];
    private int size;

    /** Null as long as the event is rare, or when its listeners have just changed. */
    public EventDispatcher get(ListenerList list, IEventListener[] listeners) {
        Entry entry = find(table, list);
        if (entry == null) {
            if (listeners.length == 0) return null;
            entry = add(list);
        }
        EventDispatcher dispatcher = entry.dispatcher;
        if (dispatcher != null) {
            if (dispatcher.listeners == listeners) return dispatcher;
            entry.dispatcher = null; // Lets go of the old listeners.
        }
        if (listeners.length == 0 || ++entry.count < entry.needed) return null;
        return entry.create(listeners);
    }

    private static Entry find(Entry[] table, ListenerList list) {
        int mask = table.length - 1;
        for (int i = System.identityHashCode(list) & mask;; i = i + 1 & mask) {
            Entry entry = table[i];
            if (entry == null || entry.list == list) return entry;
        }
    }

    private synchronized Entry add(ListenerList list) {
        Entry entry = find(table, list);
        if (entry != null) return entry;
        Entry[] old = table;
        Entry[] table = new Entry[++size * 2 > old.length ? old.length * 2 : old.length];
        for (Entry other : old) if (other != null) put(table, other);
        entry = new Entry(list);
        put(table, entry);
        this.table = table;
        return entry;
    }

    private static void put(Entry[] table, Entry entry) {
        int mask = table.length - 1;
        int i = System.identityHashCode(entry.list) & mask;
        while (table[i] != null) i = i + 1 & mask;
        table[i] = entry;
    }

    private static final class Entry {

        private final ListenerList list;
        private EventDispatcher dispatcher;
        private int count;
        /** Doubles each time, in case a mod keeps adding and removing listeners. */
        private int needed = OFTEN;

        private Entry(ListenerList list) {
            this.list = list;
        }

        private synchronized EventDispatcher create(IEventListener[] listeners) {
            if (dispatcher != null && dispatcher.listeners == listeners) return dispatcher;
            count = 0;
            try {
                dispatcher = EventDispatcher.create(listeners);
                needed = Math.min(needed * 2, 1 << 30);
                return dispatcher;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
                needed = Integer.MAX_VALUE; // Forge's own way still works.
                LogManager.getLogger(Reference.MOD_NAME).warn("Couldn't speed up sending an event", e);
                return null;
            }
        }

    }

}
