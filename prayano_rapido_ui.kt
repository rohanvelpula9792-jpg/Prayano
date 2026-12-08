name: Build Prayano App
on:
  push:
    branches: [ main ]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
      - name: Build New UI
        run: |
          python3 -c '
          import glob, os, re, shutil
          f = glob.glob("prayano-android-kotlin-compos*")[0]
          c = open(f).read()
          ms = list(re.finditer(r"=+\s*\nFILE:\s*(.+?)\s*\n=+\s*\n", c))
          for i, m in enumerate(ms):
              p = m.group(1).strip()
              t = c[m.end():(ms[i+1].start() if i+1<len(ms) else len(c))].strip()+"\n"
              if "build.gradle" in p: t = re.sub(r"minSdk\s*=?\s*\d+", "minSdk = 24", t)
              os.makedirs(os.path.dirname(p), exist_ok=True)
              open(p, "w").write(t)
          ma = glob.glob("app/src/main/java/**/MainActivity.kt", recursive=True)[0]
          pkg = re.search(r"^(package\s+[^\n]+)", open(ma).read(), re.M).group(1)
          for k in glob.glob("app/src/main/java/**/*.kt", recursive=True): os.remove(k)
          new_c = re.sub(r"^package\s+[^\n]+", pkg, open("prayano_rapido_ui.kt").read(), 1, re.M)
          open(ma, "w").write(new_c)
          '
      - uses: gradle/actions/setup-gradle@v3
        with:
          gradle-version: '8.7'
      - run: gradle assembleDebug
      - uses: actions/upload-artifact@v4
        with:
          name: Prayano-New-APK
          path: app/build/outputs/apk/debug/*.apk
          
