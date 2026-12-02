/*
 * This is the source code of AyuGram for Android.
 * Copyright @Radolyn, 2023
 * Licensed under the GNU General Public License version 2 or later.
 */
package com.radolyn.ayugram.utils;

import org.telegram.tgnet.TLRPC;

/** File location backed by a local filesystem path for AyuGram cached media. */
// Used by ImageLocation when displaying cached high-quality thumbnails.
public class AyuFileLocation extends TLRPC.FileLocation {
    public String path;

    public AyuFileLocation(String path) {
        this.path = path;
    }
}