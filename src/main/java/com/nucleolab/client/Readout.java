package com.nucleolab.client;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/** Keep numeric precision in the instrument and word order in the language pack. */
final class Readout {
    private Readout() {}

    static Component line(String name, Object... fields) {
        return Component.translatable("reading.nucleolab." + name, fields);
    }
    static String text(String name, Object... fields) {
        return line(name, fields).getString();
    }
    static String number(String pattern, Object value) {
        return String.format(Locale.ROOT, pattern, value);
    }
}
