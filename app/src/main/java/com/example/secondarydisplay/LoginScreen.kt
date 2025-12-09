@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.secondarydisplay

import android.content.res.Configuration
import android.widget.FrameLayout
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.secondarydisplay.R

@Composable
fun LoginScreen() {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val cardWidth = if (screenWidth < 600.dp) screenWidth * 0.9f else 500.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
//            .background(Color(0xFFEDEDED)),
//        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.application_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 100.dp) // or try 120.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                // Top-left logo
                Image(
                    painter = painterResource(R.drawable.bhabha_atomic_research_centre_logo),
                    contentDescription = null,
                    modifier = Modifier.size(80.dp)
                )

                // Center logo bar
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(R.drawable.final_testing_colour__2_),
                        contentDescription = null,
                        modifier = Modifier
                            .width(536.dp)
                            .height(288.dp)
                            .offset(y = (-10).dp)
                    )
                    Text(
                        text = "", // Optional: hidden by default, can bind to state
                        color = Color(0xFF003366),
                        fontSize = 20.sp,
                        fontFamily = FontFamily.Default,
                        modifier = Modifier
                            .offset(y = (-24).dp)
                            .alpha(0f) // emulate visibility="gone"
                    )
                }

                // Top-right logo and label
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(R.drawable.logo_svg_for_bio_alpha),
                        contentDescription = null,
                        modifier = Modifier
                            .size(80.dp)
                            .fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )

                    Text(
                        text = "General Datum",
                        color = Color(0xFF27AC49),
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.coopbl)),
                        modifier = Modifier.offset(y = (-10).dp)
                    )
                }
            }
        }
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(cardWidth)
            ) {Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(cardWidth)
                    .clip(RoundedCornerShape(16.dp)) // Clip to card shape
            ) {
                // Background drawable
                AndroidView(
                    factory = { context ->
                        FrameLayout(context).apply {
                            setBackgroundResource(R.drawable.login_rounded_bg)
                        }
                    },
                    modifier = Modifier
                        .matchParentSize()
                )
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.loginlogo),
                            contentDescription = null,
                            modifier = Modifier
                                .size(60.dp)
                                .padding(end = 15.dp) // space between image and text
                        )

                        Text(
                            text = "WELCOME!",
                            fontSize = 26.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            color = colorResource(id = R.color.lavendar),
                            fontFamily = FontFamily(Font(R.font.leaguespartan_bold))
                        )
                    }


                    Spacer(Modifier.height(5.dp))

                    var username by remember { mutableStateOf("") }
                    var password by remember { mutableStateOf("") }

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(4.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        modifier = Modifier.fillMaxWidth(),
                        visualTransformation = PasswordVisualTransformation()
                    )

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Login as admin
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = false, onCheckedChange = {})
                            Text("Login as admin")
                        }
                        // LOGIN Button
                        Button(
                            onClick = { },
                            colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.lavendar))
                        ) {
                            Text("LOGIN")
                        }

                        // Forget Password?
                        Text(
                            text = "Forget Password?",
                            fontSize = 14.sp,
                            modifier = Modifier
                                .background(Color.LightGray, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                        )
                    }

                }
            }
            }
        }

        // Bottom buttons
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            FloatingActionButton(onClick = { }) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(color= colorResource(id = R.color.lavendar)) // your color
                        .clickable { /* handle click */ },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.baseline_person_add_alt_24),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            FloatingActionButton(onClick = { }) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(color= colorResource(id = R.color.lavendar)) // your color
                        .clickable { /* handle click */ },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.baseline_brightness_6_24),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                }            }
        }
    }
}

@Preview(
    name = "Login Landscape",
    showBackground = true,
    widthDp = 800,
    heightDp = 480,
    uiMode = Configuration.UI_MODE_TYPE_NORMAL or Configuration.ORIENTATION_LANDSCAPE
)
@Composable
fun PreviewLoginLandscape() {
    LoginScreen()
}
