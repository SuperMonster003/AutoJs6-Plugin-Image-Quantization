# Image Quantization corresponding source

This APK contains a modified Image Quantization JNI bridge, libimagequant 2.17.0,
and libpng 1.6.49. The complete corresponding source, including the build scripts
and local modifications used for this binary, is distributed with the source form
of the AutoJs6 Image Quantization plugin:

https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization

Every binary release must publish a same-version source archive and Git tag next
to its APKs. If those sources become unavailable, request a copy through the
independent AutoJs6 issue tracker:

https://github.com/SuperMonster003/AutoJs6/issues

This written offer remains valid for at least three years after the last binary
distribution of the corresponding plugin version. Reasonable media and delivery
costs may apply where permitted by GPLv3.

The relevant source tree is `app/src/main/cpp/`. It contains the JNI bridge and
the vendored, unminified libimagequant and libpng source trees.
