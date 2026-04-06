package com.example.authentication

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun SignUpScreen(navController: NavController) {
    var email           by remember { mutableStateOf("") }
    var password        by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading       by remember { mutableStateOf(false) }

    var generatedOtp    by remember { mutableStateOf("") }
    var enteredOtp      by remember { mutableStateOf("") }
    var otpSent         by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val firebaseAuth = FirebaseAuth.getInstance()
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (!otpSent) "Tạo Tài Khoản" else "Xác Thực Email",
                    fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1976D2)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (!otpSent) "Nhập thông tin để đăng ký"
                    else "Nhập mã OTP đã gửi tới\n$email",
                    fontSize = 14.sp, color = Color.Gray, textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))

                if (!otpSent) {
                    OutlinedTextField(value = email, onValueChange = { email = it },
                        label = { Text("Email") }, placeholder = { Text("example@gmail.com") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        shape = RoundedCornerShape(12.dp))

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(value = password, onValueChange = { password = it },
                        label = { Text("Mật khẩu") }, modifier = Modifier.fillMaxWidth(),
                        singleLine = true, shape = RoundedCornerShape(12.dp),
                        visualTransformation = if (passwordVisible) VisualTransformation.None
                        else PasswordVisualTransformation(),
                        trailingIcon = {
                            TextButton(onClick = { passwordVisible = !passwordVisible }) {
                                Text(if (passwordVisible) "Ẩn" else "Hiện", fontSize = 12.sp)
                            }
                        })

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(value = confirmPassword, onValueChange = { confirmPassword = it },
                        label = { Text("Xác nhận mật khẩu") }, modifier = Modifier.fillMaxWidth(),
                        singleLine = true, shape = RoundedCornerShape(12.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        isError = confirmPassword.isNotEmpty() && password != confirmPassword,
                        supportingText = {
                            if (confirmPassword.isNotEmpty() && password != confirmPassword)
                                Text("Mật khẩu không khớp", color = Color.Red)
                        })

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            when {
                                email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() ->
                                    Toast.makeText(context, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show()
                                !email.contains("@") ->
                                    Toast.makeText(context, "Email không hợp lệ!", Toast.LENGTH_SHORT).show()
                                password != confirmPassword ->
                                    Toast.makeText(context, "Mật khẩu xác nhận không khớp!", Toast.LENGTH_SHORT).show()
                                password.length < 6 ->
                                    Toast.makeText(context, "Mật khẩu phải có ít nhất 6 ký tự!", Toast.LENGTH_SHORT).show()
                                else -> {
                                    val otp = Random.nextInt(100000, 999999).toString()
                                    generatedOtp = otp
                                    isLoading = true
                                    scope.launch {
                                        val result = EmailSender.sendVerificationEmail(email, otp)
                                        isLoading = false
                                        if (result.isSuccess) {
                                            otpSent = true
                                            Toast.makeText(context, "Mã OTP đã gửi tới $email", Toast.LENGTH_LONG).show()
                                        } else {
                                            Toast.makeText(context, "Lỗi: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Đang gửi OTP...", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Text("Gửi Mã OTP", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Đã có tài khoản?", fontSize = 14.sp, color = Color.Gray)
                        TextButton(onClick = { navController.popBackStack() }) {
                            Text("Đăng Nhập", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1976D2))
                        }
                    }

                } else {
                    Text(text = "📧", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = enteredOtp,
                        onValueChange = { if (it.length <= 6) enteredOtp = it },
                        label = { Text("Mã OTP (6 số)") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        isError = enteredOtp.length == 6 && enteredOtp != generatedOtp
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = {
                        val otp = Random.nextInt(100000, 999999).toString()
                        generatedOtp = otp
                        isLoading = true
                        scope.launch {
                            val result = EmailSender.sendVerificationEmail(email, otp)
                            isLoading = false
                            if (result.isSuccess) Toast.makeText(context, "Đã gửi lại OTP mới!", Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Text("Gửi lại mã OTP", color = Color(0xFF1976D2), fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            when {
                                enteredOtp.isEmpty() ->
                                    Toast.makeText(context, "Vui lòng nhập mã OTP!", Toast.LENGTH_SHORT).show()
                                enteredOtp != generatedOtp ->
                                    Toast.makeText(context, "Mã OTP không chính xác!", Toast.LENGTH_SHORT).show()
                                else -> {
                                    isLoading = true
                                    firebaseAuth.createUserWithEmailAndPassword(email, password)
                                        .addOnCompleteListener { task ->
                                            isLoading = false
                                            if (task.isSuccessful) {
                                                Toast.makeText(context, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
                                                navController.navigate(Screen.Signin.rout) {
                                                    popUpTo(Screen.Signup.rout) { inclusive = true }
                                                }
                                            } else {
                                                Toast.makeText(context, task.exception?.message ?: "Thất bại", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43A047)),
                        enabled = !isLoading
                    ) {
                        if (isLoading)
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        else
                            Text("Xác Thực & Đăng Ký", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = { otpSent = false; enteredOtp = "" }) {
                        Text("← Quay lại", color = Color.Gray)
                    }
                }
            }
        }
    }
}