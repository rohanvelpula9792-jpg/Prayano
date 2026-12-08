
package com.prayano.app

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
                if (phone.isNotBlank()) customerPhone = "+91 $phone"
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
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(modifier = Modifier.height(32.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrayanoYellow)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text("Prayano", fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = PrayanoDark)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = if (!otpSent) "Enter your details to ride" else "Enter 4-digit OTP",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = PrayanoDark
            )
            Text(
                text = if (!otpSent) "Fast, safe & affordable rides in Vijayawada" else "Sent to +91 $phone (Use any 4 digits)",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))

            if (!otpSent) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your Full Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { if (it.length <= 10) phone = it },
                    label = { Text("Mobile Number") },
                    prefix = { Text("+91 ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            } else {
                OutlinedTextField(
                    value = otp,
                    onValueChange = { if (it.length <= 4) otp = it },
                    label = { Text("Enter OTP (e.g. 1234)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }
        }

        Column {
            Button(
                onClick = {
                    if (!otpSent) {
                        otpSent = true
                    } else {
                        onLoginSuccess(name, phone)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrayanoYellow, contentColor = PrayanoDark),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (!otpSent) "Get OTP" else "Verify & Continue",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            TextButton(
                onClick = { onLoginSuccess("Guest Rider", "9876543210") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Skip Login for Demo", color = Color.Gray)
            }
        }
    }
}

@Composable
fun MainDashboard(
    customerName: String,
    customerPhone: String,
    isTelugu: Boolean,
    onToggleLanguage: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Navigation, contentDescription = "Ride") },
                    label = { Text(if (isTelugu) "రైడ్" else "Ride", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = PrayanoYellow.copy(alpha = 0.3f))
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Outlined.Inventory2, contentDescription = "Parcel") },
                    label = { Text(if (isTelugu) "పార్శిల్" else "Parcel", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = PrayanoYellow.copy(alpha = 0.3f))
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Outlined.Luggage, contentDescription = "Travel") },
                    label = { Text(if (isTelugu) "ట్రావెల్" else "Travel", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = PrayanoYellow.copy(alpha = 0.3f))
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text(if (isTelugu) "ప్రొఫైల్" else "Profile", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = PrayanoYellow.copy(alpha = 0.3f))
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> RideHomeTab(isTelugu)
                1 -> ParcelTab(isTelugu)
                2 -> TravelTab(isTelugu)
                3 -> ProfileTab(customerName, customerPhone, isTelugu, onToggleLanguage, onLogout)
            }
        }
    }
}

@Composable
fun RideHomeTab(isTelugu: Boolean) {
    var destination by remember { mutableStateOf("") }
    var selectedVehicle by remember { mutableStateOf("Auto") }
    var rideBooked by remember { mutableStateOf(false) }

    val recentPlaces = listOf(
        Pair("MG Road", "Labbipet, Vijayawada, Andhra Pradesh"),
        Pair("Kanaka Durga Temple", "Indrakeeladri, Vijayawada, AP"),
        Pair("PNBS Bus Station", "Krishnalanka, Vijayawada, AP")
    )

    if (rideBooked) {
        ActiveRideView(
          
