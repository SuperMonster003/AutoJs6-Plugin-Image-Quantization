"use strict";

// Put input.png next to this script, then run it with AutoJs6 >= version code 5239.
// Install and enable the Image Quantization plugin before the first run.
const sourcePath = files.path("./input.png");
const outputPath = files.path("./output.quantized.png");
const sourceFile = files.toFile(sourcePath);

if (!sourceFile.isFile()) {
    throw new Error("Input PNG does not exist: " + sourcePath);
}

const sourceBytes = Number(sourceFile.length());
const options = {
    maxColors: 256,
    speed: 4,
    minQuality: 0,
    maxQuality: 100,
    ditheringLevel: 1.0,
    posterizeBits: 0,
    preserveAlpha: true,
    maxPixels: 16000000,
    maxMemoryBytes: 256 * 1024 * 1024,
};

const result = images.quantizeToFile(sourcePath, outputPath, options);
const outputBytes = Number(result.size);
const savedPercent = sourceBytes === 0
    ? 0
    : (1 - outputBytes / sourceBytes) * 100;

console.log("Input:  " + sourcePath + " (" + formatBytes(sourceBytes) + ")");
console.log("Output: " + result.path + " (" + formatBytes(outputBytes) + ")");
console.log("Saved:  " + savedPercent.toFixed(2) + "%");
console.log("Quality: " + result.quality);
console.log("Quantization error: " + Number(result.quantizationError).toFixed(6));
console.log(
    "Peak additional working memory: " +
    formatBytes(Number(result.peakWorkingMemoryBytes)),
);

function formatBytes(bytes) {
    if (bytes < 1024) {
        return bytes + " B";
    }
    if (bytes < 1024 * 1024) {
        return (bytes / 1024).toFixed(2) + " KiB";
    }
    return (bytes / (1024 * 1024)).toFixed(2) + " MiB";
}
