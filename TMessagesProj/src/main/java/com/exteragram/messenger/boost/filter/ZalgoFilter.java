/*
 * XakaGramm text normalization utility.
 *
 * Limits excessive combining marks while preserving normal diacritics,
 * emoji variation selectors, keycap marks, and zero-width joiners.
 */
package com.exteragram.messenger.boost.filter;

import android.text.SpannableStringBuilder;

public final class ZalgoFilter {
    private static final int MAX_COMBINING_MARKS = 3;

    private ZalgoFilter() {
    }

    public static CharSequence filterMessage(CharSequence source) {
        if (source == null || source.length() == 0) {
            return source;
        }

        SpannableStringBuilder filtered = null;
        int combiningMarks = 0;
        int offset = 0;

        while (offset < source.length()) {
            int codePoint = Character.codePointAt(source, offset);
            int width = Character.charCount(codePoint);
            int type = Character.getType(codePoint);
            boolean variationSelector =
                    (codePoint >= 0xFE00 && codePoint <= 0xFE0F)
                    || (codePoint >= 0xE0100 && codePoint <= 0xE01EF);
            boolean keycapMark = codePoint == 0x20E3;
            boolean joiner = codePoint == 0x200D;
            boolean combining = type == Character.NON_SPACING_MARK
                    || type == Character.COMBINING_SPACING_MARK
                    || type == Character.ENCLOSING_MARK;

            boolean discard = combining && !variationSelector && !keycapMark
                    && !joiner && combiningMarks >= MAX_COMBINING_MARKS;

            if (discard && filtered == null) {
                filtered = new SpannableStringBuilder();
                filtered.append(source, 0, offset);
            }

            if (!discard && filtered != null) {
                filtered.append(source, offset, offset + width);
            }

            if (combining && !variationSelector && !keycapMark && !joiner) {
                if (!discard) {
                    combiningMarks++;
                }
            } else if (!joiner && !variationSelector) {
                combiningMarks = 0;
            }

            offset += width;
        }

        return filtered == null ? source : filtered;
    }
}
