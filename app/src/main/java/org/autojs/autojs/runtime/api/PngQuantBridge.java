package org.autojs.autojs.runtime.api;

import android.graphics.Bitmap;

import java.io.FileDescriptor;
import java.io.IOException;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The JNI surface that the AutoJs6 host owns under this name; the native library binds its symbols to it. AutoJs6 loads
 * the library into its own process with its own copy of this class, while this copy lets the plugin use the library in
 * the plugin process: the plugin tool service (MCP Server roadmap P12, D51) and the instrumented tests. Keep it in step
 * with the host class; the release build keeps it unrenamed.
 */
public final class PngQuantBridge {

    public static final class Result {

        public final byte[] bytes;
        public final int quality;
        public final double quantizationError;
        public final long peakWorkingMemoryBytes;

        public Result(byte[] bytes, int quality, double quantizationError) {
            this(bytes, quality, quantizationError, -1L);
        }

        public Result(byte[] bytes, int quality, double quantizationError, long peakWorkingMemoryBytes) {
            this.bytes = bytes;
            this.quality = quality;
            this.quantizationError = quantizationError;
            this.peakWorkingMemoryBytes = peakWorkingMemoryBytes;
        }
    }

    public static final class ResourceLimitException extends RuntimeException {

        public final String reason;
        public final long actualPixels;
        public final long maxPixels;
        public final long requiredMemoryBytes;
        public final long maxMemoryBytes;

        public ResourceLimitException(
                String reason,
                long actualPixels,
                long maxPixels,
                long requiredMemoryBytes,
                long maxMemoryBytes) {
            super(reason);
            this.reason = reason;
            this.actualPixels = actualPixels;
            this.maxPixels = maxPixels;
            this.requiredMemoryBytes = requiredMemoryBytes;
            this.maxMemoryBytes = maxMemoryBytes;
        }
    }

    public static final class QuantizationCancelledException extends CancellationException {

        public QuantizationCancelledException(String message) {
            super(message);
        }
    }

    public static final class CancellationToken {

        private final AtomicBoolean cancelled = new AtomicBoolean();

        public void cancel() {
            cancelled.set(true);
        }

        public boolean isCancellationRequested() {
            return cancelled.get() || Thread.currentThread().isInterrupted();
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
        public final long peakWorkingMemoryBytes;

        public OutputResult(long size, int quality, double quantizationError) {
            this(size, quality, quantizationError, -1L);
        }

        public OutputResult(long size, int quality, double quantizationError, long peakWorkingMemoryBytes) {
            this.size = size;
            this.quality = quality;
            this.quantizationError = quantizationError;
            this.peakWorkingMemoryBytes = peakWorkingMemoryBytes;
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

    public static native Result nativeQuantizeWithResourceControls(
            Bitmap bitmap,
            int maxColors,
            int speed,
            int minQuality,
            int maxQuality,
            float ditheringLevel,
            int posterizeBits,
            boolean preserveAlpha,
            long maxPixels,
            long maxMemoryBytes,
            CancellationToken cancellationToken);

    public static native OutputResult nativeQuantizeToFileDescriptorWithResourceControls(
            Bitmap bitmap,
            FileDescriptor fileDescriptor,
            int maxColors,
            int speed,
            int minQuality,
            int maxQuality,
            float ditheringLevel,
            int posterizeBits,
            boolean preserveAlpha,
            long maxPixels,
            long maxMemoryBytes,
            CancellationToken cancellationToken);

    public static native String nativeRuntimeAbi();

    public static native void nativeValidateBitmapLayoutForDiagnostics(
            long width,
            long height,
            long stride,
            int format);

    public static native String nativeProbe();
}
