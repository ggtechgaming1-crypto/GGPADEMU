# GGPADEMU (native Android)
1. Open in Android Studio (it creates the Gradle wrapper), let it sync.
2. Download `fbneo_libretro_android.so` (arm64-v8a) from the libretro buildbot,
   rename to `libfbneo_libretro_android.so`, put it in `app/src/main/jniLibs/arm64-v8a/`.
3. Run. Import neogeo.zip BIOS once, then pick your KOF 2002 ROM zip (do not extract).
