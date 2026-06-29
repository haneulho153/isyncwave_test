# Begin: Debug ProGuard rules

-dontobfuscate
-keepattributes SoureFile,LineNumberTable
-keepattributes SourceFile,LineNumberTable        # Keep file names and line numbers.
-keep public class * extends java.lang.Exception  # Optional: Keep custom exceptions.

# End: Debug ProGuard rules
