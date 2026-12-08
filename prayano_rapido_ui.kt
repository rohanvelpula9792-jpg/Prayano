name: Build Prayano App

on:
  push:
    branches: [ main ]
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-latest

    steps:
      - name: Checkout repository
        uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'

      - name: Unpack & Overwrite Exact MainActivity
        run: |
          python3 -c '
          import glob, os, re

          files = glob.glob("prayano-android-kotlin-compos*")
          if files:
              with open(files[0], "r", encoding="utf-8") as f:
                  content = f.read()

              pattern = re.compile(r"=+\s*\nFILE:\s*(.+?)\s*\n=+\s*\n")
              matches = list(pattern.finditer(content))

              for i, m in enumerate(matches):
                  filepath = m.group(1).strip()
                  start = m.end()
                  end = matches[i+1].start() if i+1 < len(matches) else len(content)
                  file_content = content[start:end].strip() + "\n"

                  if filepath.endswith("build.gradle.kts") or filepath.endswith("build.gradle"):
                      file_content = re.sub(r"minSdk\s*=?\s*\d+", "minSdk = 24", file_content)

                  os.makedirs(os.path.dirname(filepath), exist_ok=True)
                  with open(filepath, "w", encoding="utf-8") as out:
                      out.write(file_content)

          rapido_files = glob.glob("*rapido*")
          if not rapido_files:
              raise Exception("prayano_rapido_ui.kt not found!")

          with open(rapido_files[0], "r", encoding="utf-8") as rf:
              new_ui_code = rf.read()

          main_activities = glob.glob("app/src/main/java/**/MainActivity.kt", recursive=True)
          if not main_activities:
              raise Exception("Target MainActivity.kt not found!")

          for target in main_activities:
              with open(target, "r", encoding="utf-8") as tf:
                  old_code = tf.read()
              pkg_match = re.search(r"^(package\s+[^\n]+)", old_code, re.MULTILINE)
              orig_pkg = pkg_match.group(1) if pkg_match else "package com.prayano.app"

              updated_code = re.sub(r"^package\s+[^\n]+", orig_pkg, new_ui_code, count=1, flags=re.MULTILINE)
              with open(target, "w", encoding="utf-8") as out:
                  out.write(updated_code)
              print(f"Successfully overwrote: {target} with {orig_pkg}")
          '

      - name: Generate Gradle Wrapper
        uses: gradle/actions/setup-gradle@v3
        with:
          gradle-version: '8.7'

      - name: Build Debug APK and Release AAB
        run: |
          gradle assembleDebug bundleRelease

      - name: Upload APK and AAB Artifacts
        uses: actions/upload-artifact@v4
        with:
          name: Prayano-App-Files
          path: |
            app/build/outputs/apk/debug/*.apk
            app/build/outputs/bundle/release/*.aab
            
