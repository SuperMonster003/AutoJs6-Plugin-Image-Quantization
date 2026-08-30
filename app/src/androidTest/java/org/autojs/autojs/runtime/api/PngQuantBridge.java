package org.autojs.autojs.runtime.api;

import android.graphics.Bitmap;

/** Test-only declaration of the JNI surface owned by the AutoJs6 host. */
public final class PngQuantBridge {

    static {
        System.loadLibrary("pngquant_bridge");
    }

    private PngQuantBridge() {
    }

    public static native byte[] nativeQuantize(Bitmap bitmap, int quality);

    public static native byte[] nativeQuantizeWithOptions(
            Bitmap bitmap,
            int maxColors,
            int speed,
            int minQuality,
            int maxQuality,
            float ditheringLevel,
            int posterizeBits);
}
