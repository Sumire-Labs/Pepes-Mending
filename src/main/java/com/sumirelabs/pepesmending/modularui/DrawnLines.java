package com.sumirelabs.pepesmending.modularui;

import java.util.ArrayList;
import java.util.List;

import com.cleanroommc.modularui.api.drawable.ITextLine;
import com.cleanroommc.modularui.drawable.text.RichTextCompiler;
import com.cleanroommc.modularui.drawable.text.Spacer;

import it.unimi.dsi.fastutil.ints.IntList;

/** The lines of a tooltip the way they are drawn, with long ones wrapped. */
public final class DrawnLines {

    private DrawnLines() {}

    /** Call right after wrapping the lines. */
    public static List<String> of(List<String> lines, List<ITextLine> drawn) {
        IntList ends = ((LineEnds) RichTextCompiler.INSTANCE).pepesmending$getLineEnds();
        List<String> result = new ArrayList<>(drawn.size());
        int next = 0;
        for (int i = 0; i < lines.size(); i++) {
            int end = i < ends.size() ? ends.getInt(i) : drawn.size();
            int first = result.size();
            for (; next < end; next++) {
                ITextLine line = drawn.get(next);
                if (!(line instanceof Spacer)) result.add(line.toString());
            }
            // Wrapping removes the spaces at the end, but mods look for them to find the lines they left empty.
            if (result.size() == first + 1) result.set(first, lines.get(i));
        }
        return result;
    }

}
