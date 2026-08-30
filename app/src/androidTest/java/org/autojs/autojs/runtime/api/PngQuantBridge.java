package org.autojs.autojs.runtime.api;

import android.graphics.Bitmap;

import java.io.FileDescriptor;
import java.io.IOException;

/** Test-only declaration of the JNI surface owned by the AutoJs6 host. */
public final class PngQuantBridge {

    public static final class Result {

        public final byte[] bytes;
        public final int quality;
        public final double quantizationError;

        public Result(byte[] bytes, int quality, double quantizationError) {
            this.bytes = bytes;
            this.quality = quality;
            this.quantizationError = quantizationError;
        }
    }

    public static final class QualityTooLowException extends IOException {

        public QualityTooLowException(String message) {
            super(message);
        }
    }

    public static final class OutputResult {

        public final long size;
        public final int quality;
        public final double quantizationError;

        public OutputResult(long size, int quality, double quantizationError) {
            this.size = size;
            this.quality = quality;
            this.quantizationError = quantizationError;
        }
    }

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

    public static native Result nativeQuantizeWithResult(
            Bitmap bitmap,
            int maxColors,
            int speed,
            int minQuality,
            int maxQuality,
            float ditheringLevel,
            int posterizeBits);

    public static native Result nativeQuantizeWithColorOptions(
            Bitmap bitmap,
            int maxColors,
            int speed,
            int minQuality,
            int maxQuality,
            float ditheringLevel,
            int posterizeBits,
            boolean preserveAlpha);

    public static native OutputResult nativeQuantizeToFileDescriptor(
            Bitmap bitmap,
            FileDescriptor fileDescriptor,
            int maxColors,
            int speed,
            int minQuality,
            int maxQuality,
            float ditheringLevel,
            int posterizeBits,
            boolean preserveAlpha);
}
