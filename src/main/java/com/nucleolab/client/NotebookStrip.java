package com.nucleolab.client;

/** Split spare pixels between tabs after reserving each label's actual advance.
 * On narrow screens shrink text proportionally, leaving the button gutters fixed. */
final class NotebookStrip {
    private NotebookStrip() {}
    static int reserve(int height) { return Math.clamp(height - 240, 0, 32); }

    static int atlasPitch(int body, int rows) {
        return (body - 33) / rows;
    }

    static int[] edges(int width, int[] labels) {
        int[] edges = new int[labels.length + 1];
        int room = width + 3 - 9 * labels.length;
        int total = java.util.Arrays.stream(labels).sum();
        int used = 0;
        for(int i=1;i<=labels.length;i++){
            used += labels[i-1];
            edges[i] = 9*i + (room >= total ? used + (room-total)*i/labels.length : room*used/total);
        }
        return edges;
    }
}
