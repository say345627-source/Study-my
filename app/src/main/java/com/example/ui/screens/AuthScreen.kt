package com.example.ui.screens

import android.app.Activity
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.*
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.viewmodel.AppViewModel
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun AuthScreen(
    viewModel: AppViewModel,
    onAuthSuccess: () -> Unit
) {
    var selectedGrade by remember { mutableStateOf("9th") } // "9th" or "baccalaureate"
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Realistic Study Desk & Books Image Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_study_desk_1796466197992),
                        contentDescription = "Study Desk",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                                )
                            ),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Text(
                            text = "📚 طاولات الدراسة وكتب المنهاج",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "مرحباً بك في منهاج سوريا",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "اختر حساب جوجل الخاص بك من الجهاز للمتابعة",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "اختر مرحلتك الدراسية:",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    onClick = { selectedGrade = "9th" },
                    modifier = Modifier
                        .weight(1f)
                        .height(85.dp)
                        .testTag("grade_9_card"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedGrade == "9th")
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surface
                    ),
                    border = if (selectedGrade == "9th")
                        androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                    else null
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("🎒", fontSize = 22.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("الصف التاسع", fontWeight = FontWeight.Bold)
                    }
                }

                Card(
                    onClick = { selectedGrade = "baccalaureate" },
                    modifier = Modifier
                        .weight(1f)
                        .height(85.dp)
                        .testTag("grade_bac_card"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedGrade == "baccalaureate")
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surface
                    ),
                    border = if (selectedGrade == "baccalaureate")
                        androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                    else null
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("🎓", fontSize = 22.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("البكالوريا", fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Real Google Sign In Button with signOut() + clearCredentialState() + Account Picker
            Button(
                onClick = {
                    isLoading = true
                    errorMessage = null
                    scope.launch {
                        try {
                            if (FirebaseApp.getApps(context).isEmpty()) {
                                throw IllegalStateException("تسجيل الدخول بجوجل غير مهيأ بعد. التطبيق سيفتح، لكن يلزم إعداد Firebase لتسجيل الدخول.")
                            }
                            // 1. Clear previous state and sign out to force account picker
                            try {
                                credentialManager.clearCredentialState(ClearCredentialStateRequest())
                            } catch (_: Exception) {}
                            Firebase.auth.signOut()

                            val clientIdResourceId = context.resources.getIdentifier(
                                "default_web_client_id",
                                "string",
                                context.packageName
                            )
                            if (clientIdResourceId == 0) {
                                throw IllegalStateException("إعدادات تسجيل الدخول بجوجل غير مكتملة")
                            }
                            val clientId = context.getString(clientIdResourceId)
                            val googleIdOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId)
                                .build()
                            val request = GetCredentialRequest.Builder()
                                .addCredentialOption(googleIdOption)
                                .build()

                            // 2. Launch Google account picker sheet
                            val result = credentialManager.getCredential(context as Activity, request)
                            val credential = result.credential
                            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                                val token = googleIdTokenCredential.idToken
                                val email = googleIdTokenCredential.id
                                val name = googleIdTokenCredential.displayName ?: email.substringBefore("@")

                                // 3. Authenticate with Firebase Auth
                                val authResult = Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                                val firebaseUser = authResult.user

                                val userEmail = firebaseUser?.email ?: email
                                val userName = firebaseUser?.displayName ?: name

                                // 4. Login / sync user in ViewModel & Firestore
                                viewModel.googleLogin(email = userEmail, name = userName, grade = selectedGrade)
                                isLoading = false
                                onAuthSuccess()
                            } else {
                                isLoading = false
                                errorMessage = "نوع الاعتماد غير متوافق"
                            }
                        } catch (e: GetCredentialCancellationException) {
                            isLoading = false
                            Log.w("Auth", "Google Sign-In cancelled: ${e.message}", e)
                        } catch (e: Exception) {
                            isLoading = false
                            Log.e("Auth", "Google Sign-In failed", e)
                            errorMessage = "فشل تسجيل الدخول: ${e.localizedMessage ?: "تأكد من الاتصال بالإنترنت"}"
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("google_signin_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("G", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "تسجيل الدخول بواسطة Google",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
