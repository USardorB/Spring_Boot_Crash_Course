package dev.usardor.spring_boot_crash_course.database.security

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.stereotype.Service
import java.util.*

@Service
class JWTService {

    private val secretKey =
        Keys.hmacShaKeyFor(Base64.getDecoder().decode("c2JkYXNqbSBkaGFqc2hhc2tqaHNramZiZ2RrYmtqZ2tsc2Fk"))
    private val accessTokenValidityMs = 15L * 60L * 1000L
    val refreshTokenValidityMs = 30L * 24 * 60 * 60 * 1000L

    fun generateToken(userId: String, type: String, expiry: Long): String {
        val now = Date()
        val expiryDate = Date(now.time + expiry * 1000)
        return Jwts.builder().subject(userId).claim("type", type).issuedAt(now).expiration(expiryDate)
            .signWith(secretKey, Jwts.SIG.HS256).compact()
    }

    fun generateRefreshToken(userId: String): String {
        return generateToken(userId, "refresh_token", refreshTokenValidityMs)
    }

    fun generateAccessToken(userId: String): String {
        return generateToken(userId, "access_token", accessTokenValidityMs)
    }

    fun validateRefreshToken(token: String): Boolean {
        val claims = parseAllClaims(token) ?: return false;
        val tokenClaims = claims["type"] as? String ?: return false
        return tokenClaims == "refresh_token"
    }

    fun validateAccessToken(token: String): Boolean {
        val claims = parseAllClaims(token) ?: return false;
        val tokenClaims = claims["type"] as? String ?: return false
        return tokenClaims == "access_token"
    }

    fun getUserIdFromToken(token: String): String {


        val claims = parseAllClaims(token) ?: throw IllegalArgumentException("Invalid JWT token")
        return claims.subject
    }

    private fun parseAllClaims(token: String): Claims? {
        val rawToken = if (token.startsWith("Bearer ")) {
            token.removePrefix("Bearer ")
        } else
            token
        return try {
            Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(rawToken).payload

        } catch (e: Exception) {
            null
        }
    }
}