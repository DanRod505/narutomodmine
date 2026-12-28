package com.projetoshinobi.client;

import java.util.ArrayList;
import java.util.List;

import com.projetoshinobi.village.Names;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.entity.SignText;

/** Placas com nomes da lista: um nome que não cabe em uma linha continua na de baixo, em vez de ser cortado. */
public final class SignNames {
    private static final int LINES = 4;

    private SignNames() {}

    /** As quatro linhas a desenhar, ou {@code vanilla} se a placa tiver qualquer texto que não venha da lista. */
    public static FormattedCharSequence[] layout(SignText text, boolean filtered, Font font, int maxWidth,
                                                 FormattedCharSequence[] vanilla) {
        List<FormattedCharSequence> lines = new ArrayList<>(LINES);
        for (Component message : text.getMessages(filtered)) {
            if (message.getContents() instanceof TranslatableContents name && name.getKey().startsWith(Names.ROOT)) {
                lines.addAll(font.split(message, maxWidth));
            } else if (!message.getString().isEmpty()) {
                return vanilla;
            }
        }
        if (lines.isEmpty()) {
            return vanilla;
        }
        FormattedCharSequence[] result = new FormattedCharSequence[LINES];
        java.util.Arrays.fill(result, FormattedCharSequence.EMPTY);
        int shown = Math.min(lines.size(), LINES);
        // Um ou dois textos ficam onde sempre ficaram: a partir da segunda linha.
        int top = shown <= 2 ? 1 : 0;
        for (int i = 0; i < shown; i++) {
            result[top + i] = lines.get(i);
        }
        return result;
    }
}
