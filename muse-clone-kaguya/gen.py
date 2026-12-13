#!/usr/bin/env python3
"""Generate AndroidManifest.xml (100 slot activity-aliases, each own process)
and launcher icons for Muse Clone 100 rebuild."""
import os
from PIL import Image, ImageDraw, ImageFont

BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "app/src/main")

aliases = []
for i in range(1, 101):
    aliases.append(f'''        <activity-alias
            android:name=".Slot{i:03d}"
            android:targetActivity=".SlotActivity"
            android:process=":s{i}"
            android:exported="false" />''')

manifest = f'''<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="id.arul.museclone100"
    android:versionCode="5"
    android:versionName="1.3.0">

    <uses-sdk
        android:minSdkVersion="21"
        android:targetSdkVersion="28" />

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

    <application
        android:name=".CloneApp"
        android:label="Muse Clone Kaguya"
        android:icon="@mipmap/ic_launcher"
        android:allowBackup="false"
        android:usesCleartextTraffic="false"
        android:theme="@android:style/Theme.Material.NoActionBar">

        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:configChanges="orientation|screenSize|keyboardHidden">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <activity
            android:name=".SlotActivity"
            android:exported="false"
            android:configChanges="orientation|screenSize|keyboardHidden" />

{chr(10).join(aliases)}
    </application>
</manifest>
'''
with open(os.path.join(BASE, "AndroidManifest.xml"), "w") as f:
    f.write(manifest)


# --- v1.3.0: generated Kaguya images (assets-src) ---
import base64, glob, io
from PIL import ImageEnhance
src_dir = os.path.join(os.path.dirname(os.path.abspath(__file__)), "assets-src")

def load_asset(pattern):
    """Load a theme image from assets-src, decoding *.webp.b64 text copies
    (the repo stores the generated images as base64 text)."""
    webp = sorted(glob.glob(os.path.join(src_dir, pattern + ".webp")))
    if webp:
        return Image.open(webp[-1])
    b64 = sorted(glob.glob(os.path.join(src_dir, pattern + ".webp.b64")))[-1]
    return Image.open(io.BytesIO(base64.b64decode(open(b64).read())))

icon_img = load_asset("*icon-melet*")
bg_img = load_asset("*background*")

# Launcher icon: Kaguya face sticking her tongue out (melet).
face = icon_img.convert("RGB")
w, h = face.size
crop = int(min(w, h) * 0.045)  # trim white rounded corners
face = face.crop((crop, crop, w - crop, h - crop))
for folder, size in [("mipmap-mdpi", 48), ("mipmap-hdpi", 72), ("mipmap-xhdpi", 96),
                     ("mipmap-xxhdpi", 144), ("mipmap-xxxhdpi", 192)]:
    d = os.path.join(BASE, "res", folder)
    os.makedirs(d, exist_ok=True)
    face.resize((size, size), Image.LANCZOS).save(os.path.join(d, "ic_launcher.png"))

# Front-page background: Kaguya portrait, navy-darkened so cards/text stay readable.
bg = bg_img.convert("RGB")
bg = bg.resize((720, int(720 * bg.height / bg.width)), Image.LANCZOS)
bg = ImageEnhance.Brightness(bg).enhance(0.62)
navy = Image.new("RGB", bg.size, (11, 16, 38))
bg = Image.blend(bg, navy, 0.38)
d = os.path.join(BASE, "res", "drawable-nodpi")
os.makedirs(d, exist_ok=True)
bg.save(os.path.join(d, "kaguya_bg.jpg"), quality=82)
print("kaguya icon + background generated")
