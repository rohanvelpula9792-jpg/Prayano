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

      - name: Unpack Base Project & Inject Rapido UI
        run: |
          cat << 'EOF' > inject.py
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

          main_activities = glob.glob("app/src/main/java/**/MainActivity.kt", recursive=True)
          target = main_activities[0] if main_activities else "app/src/main/java/com/prayano/app/MainActivity.kt"

          orig_pkg = "package com.prayano.app"
          if os.path.exists(target):
              with open(target, "r", encoding="utf-8") as tf:
                  pkg_match = re.search(r"^(package\s+[^\n]+)", tf.read(), re.MULTILINE)
                  if pkg_match:
                      orig_pkg = pkg_match.group(1)

          for old_kt in glob.glob("app/src/main/java/**/*.kt", recursive=True):
              os.remove(old_kt)

          os.makedirs(os.path.dirname(target), exist_ok=True)
          rapido_code = orig_pkg + """

          import android.os.Bundle
          import androidx.activity.ComponentActivity
          import androidx.activity.compose.setContent
          import androidx.compose.foundation.BorderStroke
          import androidx.compose.foundation.background
          import androidx.compose.foundation.clickable
          import androidx.compose.foundation.layout.*
          import androidx.compose.foundation.lazy.LazyColumn
          import androidx.compose.foundation.lazy.items
          import androidx.compose.foundation.shape.CircleShape
          import androidx.compose.foundation.shape.RoundedCornerShape
          import androidx.compose.foundation.text.KeyboardOptions
          import androidx.compose.material.icons.Icons
          import androidx.compose.material.icons.automirrored.filled.ArrowBack
          import androidx.compose.material.icons.automirrored.filled.HelpOutline
          import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
          import androidx.compose.material.icons.filled.*
          import androidx.compose.material.icons.outlined.*
          import androidx.compose.material3.*
          import androidx.compose.runtime.*
          import androidx.compose.ui.Alignment
          import androidx.compose.ui.Modifier
          import androidx.compose.ui.draw.clip
          import androidx.compose.ui.graphics.Color
          import androidx.compose.ui.text.font.FontWeight
          import androidx.compose.ui.text.input.KeyboardType
          import androidx.compose.ui.unit.dp
          import androidx.compose.ui.unit.sp

          val PrayanoYellow = Color(0xFFFFCA28)
          val PrayanoDark = Color(0xFF1A1A1A)
          val PrayanoGreen = Color(0xFF16A34A)
          val PrayanoBg = Color(0xFFF8F9FA)

          class MainActivity : ComponentActivity() {
              override fun onCreate(savedInstanceState: Bundle?) {
                  super.onCreate(savedInstanceState)
                  setContent {
                      MaterialTheme(
                          colorScheme = lightColorScheme(
                              primary = PrayanoYellow,
                              onPrimary = PrayanoDark,
                              background = Color.White,
                              surface = Color.White
                          )
                      ) {
                          PrayanoCustomerApp()
                      }
                  }
              }
          }

          @Composable
          fun PrayanoCustomerApp() {
              var isLoggedIn by remember { mutableStateOf(false) }
              var customerName by remember { mutableStateOf("Rohan Velpula") }
              var customerPhone by remember { mutableStateOf("+91 98765 43210") }
              var isTelugu by remember { mutableStateOf(false) }

              if (!isLoggedIn) {
                  LoginScreen(
                      onLoginSuccess = { name, phone ->
                          if (name.isNotBlank()) customerName = name
                          if (phone.isNotBlank()) customerPhone = "+91 " + phone
                          isLoggedIn = true
                      }
                  )
              } else {
                  MainDashboard(
                      customerName = customerName,
                      customerPhone = customerPhone,
                      isTelugu = isTelugu,
                      onToggleLanguage = { isTelugu = !isTelugu },
                      onLogout = { isLoggedIn = false }
                  )
              }
          }

          @Composable
          fun LoginScreen(onLoginSuccess: (String, String) -> Unit) {
              var name by remember { mutableStateOf("") }
              var phone by remember { mutableStateOf("") }
              var otpSent by remember { mutableStateOf(false) }
              var otp by remember { mutableStateOf("") }

              Column(
                  modifier = Modifier.fillMaxSize().background(Color.White).padding(24.dp),
                  verticalArrangement = Arrangement.SpaceBetween
              ) {
                  Column {
                      Spacer(modifier = Modifier.height(32.dp))
                      Box(
                          modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(PrayanoYellow).padding(horizontal = 16.dp, vertical = 8.dp)
                      ) {
                          Text("Prayano", fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = PrayanoDark)
                      }
                      Spacer(modifier = Modifier.height(24.dp))
                      Text(
                          text = if (!otpSent) "Enter your details to ride" else "Enter 4-digit OTP",
                          fontSize = 22.sp, fontWeight = FontWeight.Bold, color = PrayanoDark
                      )
                      Text(
                          text = if (!otpSent) "Fast, safe & affordable rides in Vijayawada" else "Sent to +91 " + phone + " (Use any 4 digits)",
                          fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp)
                      )
                      Spacer(modifier = Modifier.height(24.dp))

                      if (!otpSent) {
                          OutlinedTextField(
                              value = name, onValueChange = { name = it },
                              label = { Text("Your Full Name") },
                              modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true
                          )
                          Spacer(modifier = Modifier.height(12.dp))
                          OutlinedTextField(
                              value = phone, onValueChange = { if (it.length <= 10) phone = it },
                              label = { Text("Mobile Number") }, prefix = { Text("+91 ") },
                              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                              modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true
                          )
                      } else {
                          OutlinedTextField(
                              value = otp, onValueChange = { if (it.length <= 4) otp = it },
                              label = { Text("Enter OTP (e.g. 1234)") },
                              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                              modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true
                          )
                      }
                  }

                  Column {
                      Button(
                          onClick = { if (!otpSent) otpSent = true else onLoginSuccess(name, phone) },
                          modifier = Modifier.fillMaxWidth().height(52.dp),
                          colors = ButtonDefaults.buttonColors(containerColor = PrayanoYellow, contentColor = PrayanoDark),
                          shape = RoundedCornerShape(12.dp)
                      ) {
                          Text(if (!otpSent) "Get OTP" else "Verify & Continue", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                      }
                      TextButton(onClick = { onLoginSuccess("Guest Rider", "9876543210") }, modifier = Modifier.fillMaxWidth()) {
                          Text("Skip Login for Demo", color = Color.Gray)
                      }
                  }
              }
          }

          @Composable
          fun MainDashboard(customerName: String, customerPhone: String, isTelugu: Boolean, onToggleLanguage: () -> Unit, onLogout: () -> Unit) {
              var selectedTab by remember { mutableIntStateOf(0) }

              Scaffold(
              
