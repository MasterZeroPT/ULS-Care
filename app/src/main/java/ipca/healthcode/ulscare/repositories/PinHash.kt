package ipca.healthcode.ulscare.repositories

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

// PIN de 4 algarismos para desbloquear a app (proposta, secção 3.3).
// O PIN nunca é guardado: guarda-se só «sal:hash» (PBKDF2) no DataStore do telemóvel.
// Um PIN de 4 algarismos tem só 10 000 hipóteses: a proteção a sério é o limite de tentativas
// no ecrã de desbloqueio. O hash serve para o PIN não ficar legível no ficheiro.
object PinHash {
    const val LENGTH = 4
    private const val ITERATIONS = 20_000
    private const val KEY_BITS = 256

    fun isValid(pin : String) : Boolean {
        return pin.length == LENGTH && pin.all { it.isDigit() }
    }

    // «1111», «1234» e «9876» são os primeiros que alguém experimenta.
    fun isWeak(pin : String) : Boolean {
        if (!isValid(pin)) return true
        val steps = pin.zipWithNext { a, b -> b - a }.toSet()
        return steps == setOf(0) || steps == setOf(1) || steps == setOf(-1)
    }

    fun create(pin : String) : String {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        return salt.toHex() + ":" + derive(pin, salt).toHex()
    }

    fun matches(pin : String, stored : String?) : Boolean {
        val parts = stored?.split(":") ?: return false
        if (parts.size != 2 || !isValid(pin)) return false
        val expected = parts[1].fromHex()
        // comparação em tempo constante
        return MessageDigest.isEqual(derive(pin, parts[0].fromHex()), expected)
    }

    // PBKDF2WithHmacSHA1 existe em todas as versões do Android desde a API 10 (a app começa na 24).
    private fun derive(pin : String, salt : ByteArray) : ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, KEY_BITS)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded
    }

    private fun ByteArray.toHex() : String = joinToString("") { "%02x".format(Locale.ROOT, it) }

    private fun String.fromHex() : ByteArray = chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}
