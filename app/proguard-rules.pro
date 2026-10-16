-dontwarn kotlinx.parcelize.Parcelize

-keep class org.autojs.plugin.** { *; }

# The native library binds its JNI symbols and result / exception classes to these host names.
-keep class org.autojs.autojs.runtime.api.PngQuantBridge { *; }
-keep class org.autojs.autojs.runtime.api.PngQuantBridge$* { *; }
