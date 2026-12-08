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

      - name: Unpack & Force New Rapido UI
        run: |
          python3 -c '
          import glob, os, re, shutil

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

          for old_file in glob.glob("app/src/main/java/**/*.kt", recursive=True):
              os.remove(old_file)

          os.makedirs("app/src/main/java/com/prayano/app", exist_ok=True)
          shutil.copy("prayano_rapido_ui.kt", "app/src/main/java/com/prayano/app/MainActivity.kt")
          print("Replaced with new Rapido UI!")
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
            
