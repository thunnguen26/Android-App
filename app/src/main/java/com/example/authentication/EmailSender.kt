package com.example.authentication

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Properties
import javax.mail.Authenticator
import javax.mail.Message
import javax.mail.PasswordAuthentication
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

object EmailSender {

    private const val SMTP_HOST     = "smtp.gmail.com"
    private const val SMTP_PORT     = "587"
    private const val SENDER_EMAIL  = "nguyenphuocthuan141@gmail.com"
    private const val SENDER_PASS   = "jshorjqvdblinkje"

    suspend fun sendVerificationEmail(
        toEmail: String,
        otpCode: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val props = Properties().apply {
                put("mail.smtp.auth", "true")
                put("mail.smtp.starttls.enable", "true")
                put("mail.smtp.host", SMTP_HOST)
                put("mail.smtp.port", SMTP_PORT)
                put("mail.smtp.ssl.trust", SMTP_HOST)
            }

            val session = Session.getInstance(props, object : Authenticator() {
                override fun getPasswordAuthentication() =
                    PasswordAuthentication(SENDER_EMAIL, SENDER_PASS)
            })

            val message = MimeMessage(session).apply {
                setFrom(InternetAddress(SENDER_EMAIL, "Authentication App"))
                setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail))
                subject = "Mã xác thực OTP của bạn"
                setContent(buildEmailBody(otpCode), "text/html; charset=utf-8")
            }

            Transport.send(message)
            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun buildEmailBody(otp: String): String = """
        <!DOCTYPE html>
        <html>
        <body style="font-family: Arial, sans-serif; background:#f5f5f5; padding:20px;">
          <div style="max-width:500px; margin:auto; background:white;
                      border-radius:12px; padding:32px; box-shadow:0 2px 8px rgba(0,0,0,0.1)">
            <h2 style="color:#1976D2; text-align:center;">Xác Thực Tài Khoản</h2>
            <p style="color:#555; text-align:center;">Mã OTP của bạn là:</p>
            <div style="text-align:center; margin:24px 0;">
              <span style="font-size:36px; font-weight:bold; letter-spacing:12px;
                           color:#1976D2; background:#E3F2FD; padding:16px 24px;
                           border-radius:8px;">$otp</span>
            </div>
            <p style="color:#888; font-size:13px; text-align:center;">
              Mã có hiệu lực trong 5 phút. Không chia sẻ mã này với bất kỳ ai.
            </p>
          </div>
        </body>
        </html>
    """.trimIndent()
}