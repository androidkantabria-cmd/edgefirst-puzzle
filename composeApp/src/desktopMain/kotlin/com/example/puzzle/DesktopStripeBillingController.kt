package com.example.puzzle

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.puzzle.data.SimpleJson
import com.example.puzzle.network.openExternalUrl
import com.example.puzzle.storage.GameSaveRepository
import com.example.puzzle.storage.PlatformStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL
import java.util.UUID

/**
 * Stripe Checkout & license activation controller for EdgeFirst Puzzle Desktop (Windows & macOS).
 * Completely isolated from Android Google Play Billing and NOdP2P.
 */
class DesktopStripeBillingController(
    private val onProUnlocked: () -> Unit,
    private val onProRevoked: () -> Unit
) {
    companion object {
        const val DEFAULT_PRICE_LABEL = "9,90 €"
        const val APP_VERSION = "1.0.6"
        private const val CHECKOUT_ENDPOINT =
            "https://tkvckbcbpdseperbhflp.supabase.co/functions/v1/puzzle-stripe-checkout"
        private const val LICENSE_ENDPOINT =
            "https://tkvckbcbpdseperbhflp.supabase.co/functions/v1/puzzle-desktop-license"
        private const val USER_AGENT = "EdgeFirstPuzzle/$APP_VERSION (Desktop; https://edgefirst.es/)"

        private const val KEY_DEVICE_ID = "desktop_stripe_device_id"
        private const val KEY_LICENSE_KEY = "desktop_stripe_license_key"
        private const val KEY_EMAIL_MASKED = "desktop_stripe_email_masked"
        private const val KEY_PENDING_SESSION = "desktop_stripe_pending_session"
        private const val KEY_LAST_VERIFIED_MS = "desktop_stripe_last_verified_ms"

        private val DEVICE_ID_REGEX = Regex("^[A-Za-z0-9_-]{8,128}$")
        private val LICENSE_KEY_REGEX = Regex("^PUZ-[A-Z0-9]{4}-[A-Z0-9]{4}-[A-Z0-9]{4}$")

        internal fun normalizeLicenseInput(raw: String): String =
            raw.trim()
                .uppercase()
                .replace('–', '-')
                .replace('—', '-')
                .replace('−', '-')
                .replace(Regex("\\s+"), "-")

        internal fun isLicenseKeyFormat(raw: String): Boolean =
            LICENSE_KEY_REGEX.matches(normalizeLicenseInput(raw))

        internal fun isEmailFormat(raw: String): Boolean {
            val s = raw.trim().lowercase()
            return s.length in 5..160 && Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$").matches(s)
        }

        internal fun jsonEscape(text: String): String {
            val sb = StringBuilder("\"")
            for (ch in text) {
                when (ch) {
                    '"' -> sb.append("\\\"")
                    '\\' -> sb.append("\\\\")
                    '\n' -> sb.append("\\n")
                    '\r' -> sb.append("\\r")
                    '\t' -> sb.append("\\t")
                    else -> if (ch.code < 0x20) sb.append(' ') else sb.append(ch)
                }
            }
            sb.append('"')
            return sb.toString()
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val storageMutex = Mutex()
    private var pollJob: Job? = null

    val deviceId: String by lazy {
        val saved = PlatformStorage.loadText(KEY_DEVICE_ID)?.trim().orEmpty()
        if (DEVICE_ID_REGEX.matches(saved)) {
            saved
        } else {
            val fresh = "desk_${UUID.randomUUID().toString().replace("-", "")}"
            PlatformStorage.saveText(KEY_DEVICE_ID, fresh)
            fresh
        }
    }

    private val osName: String by lazy {
        val name = System.getProperty("os.name").orEmpty().trim()
        val ver = System.getProperty("os.version").orEmpty().trim()
        val arch = System.getProperty("os.arch").orEmpty().trim()
        listOf(name, ver, arch).filter { it.isNotBlank() }.joinToString(" ").take(64).ifBlank { "Desktop" }
    }

    private val deviceLabel: String by lazy {
        val envHost = (System.getenv("COMPUTERNAME") ?: System.getenv("HOSTNAME")).orEmpty().trim()
        val host = envHost.ifBlank {
            runCatching { InetAddress.getLocalHost().hostName }.getOrNull().orEmpty().trim()
        }.takeIf { it.isNotBlank() && !it.equals("localhost", ignoreCase = true) }
            ?: osName
        host.take(64)
    }

    var priceLabel by mutableStateOf(DEFAULT_PRICE_LABEL)
        private set
    var isBillingReady by mutableStateOf(true)
        private set
    var isBusy by mutableStateOf(false)
        private set
    var statusMessage by mutableStateOf<String?>(null)
        private set
    var isError by mutableStateOf(false)
        private set
    var activeLicenseKey by mutableStateOf(PlatformStorage.loadText(KEY_LICENSE_KEY)?.trim()?.takeIf { it.isNotBlank() })
        private set
    var activeEmailMasked by mutableStateOf(PlatformStorage.loadText(KEY_EMAIL_MASKED)?.trim()?.takeIf { it.isNotBlank() })
        private set
    var pendingSessionId by mutableStateOf(PlatformStorage.loadText(KEY_PENDING_SESSION)?.trim()?.takeIf { it.isNotBlank() })
        private set

    fun initialize() {
        scope.launch {
            verifyDeviceSilently()
            val pending = pendingSessionId
            if (!pending.isNullOrBlank() && activeLicenseKey.isNullOrBlank()) {
                checkSessionOnce(pending, silent = true)
            }
        }
    }

    fun destroy() {
        pollJob?.cancel()
        scope.cancel()
    }

    fun buyPro() {
        if (isBusy) return
        scope.launch {
            updateUiState(busy = true, error = false, message = "Conectando con Stripe Checkout...")
            val lang = GameSaveRepository.loadLanguageCode()
            val payload = "{" +
                "\"deviceId\":${jsonEscape(deviceId)}," +
                "\"osName\":${jsonEscape(osName)}," +
                "\"deviceLabel\":${jsonEscape(deviceLabel)}," +
                "\"appVersion\":${jsonEscape(APP_VERSION)}," +
                "\"lang\":${jsonEscape(lang)}" +
                "}"

            val resp = postJsonWithStatus(CHECKOUT_ENDPOINT, payload)
            if (resp.statusCode == 0 || resp.body.isBlank()) {
                updateUiState(
                    busy = false,
                    error = true,
                    message = "Sin conexión con el servidor de pagos. Comprueba tu conexión a internet e inténtalo de nuevo."
                )
                return@launch
            }

            val map = SimpleJson.parseObject(resp.body)
            val ok = map?.get("ok") as? Boolean ?: false
            if (!ok) {
                val errMsg = (map?.get("error") as? String)
                    ?: "No se pudo abrir Stripe (HTTP ${resp.statusCode})."
                updateUiState(busy = false, error = true, message = errMsg)
                return@launch
            }

            (map?.get("priceLabel") as? String)?.takeIf { it.isNotBlank() }?.let { freshPrice ->
                withContext(Dispatchers.Main) { priceLabel = freshPrice }
            }

            val alreadyPro = map?.get("alreadyPro") as? Boolean ?: false
            if (alreadyPro) {
                val key = (map?.get("licenseKey") as? String).orEmpty()
                persistActiveLicense(key, activeEmailMasked.orEmpty())
                updateUiState(
                    busy = false,
                    error = false,
                    message = if (key.isNotBlank()) {
                        "¡Este ordenador ya tiene EdgeFirst Puzzle Pro activo! Clave: $key"
                    } else {
                        "¡Este ordenador ya tiene EdgeFirst Puzzle Pro activo!"
                    }
                )
                withContext(Dispatchers.Main) { onProUnlocked() }
                return@launch
            }

            val checkoutUrl = (map?.get("checkoutUrl") as? String).orEmpty()
            val sessionId = (map?.get("sessionId") as? String).orEmpty()
            if (!checkoutUrl.startsWith("https://") || sessionId.isBlank()) {
                updateUiState(
                    busy = false,
                    error = true,
                    message = "Respuesta incompleta de Stripe. Reintenta en unos segundos."
                )
                return@launch
            }

            PlatformStorage.saveText(KEY_PENDING_SESSION, sessionId)
            withContext(Dispatchers.Main) {
                pendingSessionId = sessionId
            }

            val opened = openExternalUrl(checkoutUrl)
            updateUiState(
                busy = false,
                error = !opened,
                message = if (opened) {
                    "Ventana de pago Stripe abierta en tu navegador. Al completar el pago, Pro se activará automáticamente aquí."
                } else {
                    "No se pudo abrir el navegador automáticamente. Reintenta o completa el pago en edgefirst.es."
                }
            )
            if (opened) {
                startSessionPolling(sessionId)
            }
        }
    }

    fun checkPendingPaymentNow() {
        if (isBusy) return
        scope.launch {
            val sid = pendingSessionId
            updateUiState(busy = true, error = false, message = "Verificando pago con Stripe...")
            if (!sid.isNullOrBlank()) {
                val done = checkSessionOnce(sid, silent = false)
                if (done) return@launch
            }
            verifyDeviceWithUserFeedback()
        }
    }

    fun restoreOrVerify() {
        if (isBusy) return
        scope.launch {
            updateUiState(busy = true, error = false, message = "Comprobando licencia de este ordenador...")
            val sid = pendingSessionId
            if (!sid.isNullOrBlank()) {
                val activatedFromSession = checkSessionOnce(sid, silent = true)
                if (activatedFromSession) return@launch
            }
            verifyDeviceWithUserFeedback()
        }
    }

    fun activateWithKeyOrEmail(rawInput: String) {
        if (isBusy) return
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) {
            scope.launch {
                updateUiState(
                    busy = false,
                    error = true,
                    message = "Introduce tu clave PUZ-XXXX-XXXX-XXXX o el email usado en Stripe."
                )
            }
            return
        }

        val isEmail = trimmed.contains("@")
        if (isEmail && !isEmailFormat(trimmed)) {
            scope.launch {
                updateUiState(
                    busy = false,
                    error = true,
                    message = "Ese email no parece válido. Usa el mismo correo con el que pagaste en Stripe."
                )
            }
            return
        }

        val normalizedKey = normalizeLicenseInput(trimmed)
        if (!isEmail && !isLicenseKeyFormat(normalizedKey)) {
            scope.launch {
                updateUiState(
                    busy = false,
                    error = true,
                    message = "Formato inválido. Usa una clave PUZ-XXXX-XXXX-XXXX o tu email de compra de Stripe."
                )
            }
            return
        }

        scope.launch {
            updateUiState(
                busy = true,
                error = false,
                message = if (isEmail) "Buscando compra en Stripe por email..." else "Activando clave en este ordenador..."
            )
            val payload = if (isEmail) {
                "{" +
                    "\"action\":\"restore_email\"," +
                    "\"deviceId\":${jsonEscape(deviceId)}," +
                    "\"email\":${jsonEscape(trimmed.lowercase())}," +
                    "\"osName\":${jsonEscape(osName)}," +
                    "\"deviceLabel\":${jsonEscape(deviceLabel)}," +
                    "\"appVersion\":${jsonEscape(APP_VERSION)}" +
                    "}"
            } else {
                "{" +
                    "\"action\":\"activate_key\"," +
                    "\"deviceId\":${jsonEscape(deviceId)}," +
                    "\"licenseKey\":${jsonEscape(normalizedKey)}," +
                    "\"osName\":${jsonEscape(osName)}," +
                    "\"deviceLabel\":${jsonEscape(deviceLabel)}," +
                    "\"appVersion\":${jsonEscape(APP_VERSION)}" +
                    "}"
            }

            val resp = postJsonWithStatus(LICENSE_ENDPOINT, payload)
            if (resp.statusCode == 0 || resp.body.isBlank()) {
                updateUiState(
                    busy = false,
                    error = true,
                    message = "Sin conexión con el servidor de licencias. Revisa tu conexión e inténtalo de nuevo."
                )
                return@launch
            }

            val map = SimpleJson.parseObject(resp.body)
            val ok = map?.get("ok") as? Boolean ?: false
            val isPro = map?.get("isPro") as? Boolean ?: false
            if (ok && isPro) {
                val key = (map?.get("licenseKey") as? String).orEmpty()
                val emailMasked = (map?.get("emailMasked") as? String).orEmpty()
                val activeDevices = (map?.get("activeDevices") as? Number)?.toInt()
                val maxDevices = (map?.get("maxActivations") as? Number)?.toInt() ?: 3
                persistActiveLicense(key, emailMasked)
                val slotInfo = if (activeDevices != null) " ($activeDevices/$maxDevices equipos)" else ""
                updateUiState(
                    busy = false,
                    error = false,
                    message = "¡Licencia Pro activada$slotInfo! Clave: $key"
                )
                withContext(Dispatchers.Main) { onProUnlocked() }
            } else {
                val errMsg = (map?.get("error") as? String)
                    ?: "No se pudo activar la licencia (HTTP ${resp.statusCode})."
                updateUiState(busy = false, error = true, message = errMsg)
            }
        }
    }

    private fun startSessionPolling(sessionId: String) {
        pollJob?.cancel()
        pollJob = scope.launch {
            // Poll up to ~3.5 minutes (70 x 3s) without blocking UI
            repeat(70) {
                if (!isActive) return@launch
                delay(3_000L)
                val finished = checkSessionOnce(sessionId, silent = true)
                if (finished) return@launch
            }
        }
    }

    /** Returns true if session reached a terminal state (activated, cancelled, or error). */
    private suspend fun checkSessionOnce(sessionId: String, silent: Boolean): Boolean {
        val payload = "{" +
            "\"action\":\"check_session\"," +
            "\"deviceId\":${jsonEscape(deviceId)}," +
            "\"sessionId\":${jsonEscape(sessionId)}," +
            "\"osName\":${jsonEscape(osName)}," +
            "\"deviceLabel\":${jsonEscape(deviceLabel)}," +
            "\"appVersion\":${jsonEscape(APP_VERSION)}" +
            "}"

        val resp = postJsonWithStatus(LICENSE_ENDPOINT, payload)
        if (resp.statusCode == 0 || resp.body.isBlank()) {
            if (!silent) {
                updateUiState(
                    busy = false,
                    error = true,
                    message = "Sin conexión al comprobar el pago. Reintenta en unos segundos."
                )
            }
            return false
        }

        val map = SimpleJson.parseObject(resp.body)
        val ok = map?.get("ok") as? Boolean ?: false
        val isPro = map?.get("isPro") as? Boolean ?: false
        val pending = map?.get("pending") as? Boolean ?: false
        val status = (map?.get("status") as? String).orEmpty()

        if (ok && isPro) {
            val key = (map?.get("licenseKey") as? String).orEmpty()
            val emailMasked = (map?.get("emailMasked") as? String).orEmpty()
            persistActiveLicense(key, emailMasked)
            clearPendingSession()
            updateUiState(
                busy = false,
                error = false,
                message = "¡EdgeFirst Puzzle Pro activado en este equipo! Clave: $key"
            )
            withContext(Dispatchers.Main) { onProUnlocked() }
            return true
        }

        if (status == "cancelled" || status == "expired") {
            clearPendingSession()
            updateUiState(
                busy = false,
                error = false,
                message = "Pago cancelado o caducado. Puedes intentarlo de nuevo cuando quieras."
            )
            return true
        }

        if (pending) {
            if (!silent) {
                updateUiState(
                    busy = false,
                    error = false,
                    message = "Pago aún pendiente en Stripe. Termina el pago en el navegador y vuelve a pulsar Verificar."
                )
            }
            return false
        }

        if (!silent) {
            val errMsg = (map?.get("error") as? String) ?: "Aún no consta el pago en Stripe."
            updateUiState(busy = false, error = true, message = errMsg)
        }
        return false
    }

    private suspend fun verifyDeviceSilently() {
        val storedKey = activeLicenseKey.orEmpty()
        val payload = "{" +
            "\"action\":\"verify_device\"," +
            "\"deviceId\":${jsonEscape(deviceId)}," +
            "\"licenseKey\":${jsonEscape(storedKey)}," +
            "\"osName\":${jsonEscape(osName)}," +
            "\"deviceLabel\":${jsonEscape(deviceLabel)}," +
            "\"appVersion\":${jsonEscape(APP_VERSION)}" +
            "}"

        val resp = postJsonWithStatus(LICENSE_ENDPOINT, payload)
        // Offline / transient network error: keep local offline grace untouched
        if (resp.statusCode == 0 || resp.body.isBlank()) return

        val map = SimpleJson.parseObject(resp.body) ?: return
        val ok = map["ok"] as? Boolean ?: false
        if (!ok) return

        val isPro = map["isPro"] as? Boolean ?: false
        val revoked = map["revoked"] as? Boolean ?: false
        if (isPro) {
            val key = (map["licenseKey"] as? String).orEmpty()
            val emailMasked = (map["emailMasked"] as? String).orEmpty()
            persistActiveLicense(key, emailMasked)
            withContext(Dispatchers.Main) { onProUnlocked() }
        } else if (revoked) {
            clearStoredLicense()
            updateUiState(
                busy = false,
                error = true,
                message = "Esta licencia fue reembolsada o revocada."
            )
            withContext(Dispatchers.Main) { onProRevoked() }
        }
    }

    private suspend fun verifyDeviceWithUserFeedback() {
        val storedKey = activeLicenseKey.orEmpty()
        val payload = "{" +
            "\"action\":\"verify_device\"," +
            "\"deviceId\":${jsonEscape(deviceId)}," +
            "\"licenseKey\":${jsonEscape(storedKey)}," +
            "\"osName\":${jsonEscape(osName)}," +
            "\"deviceLabel\":${jsonEscape(deviceLabel)}," +
            "\"appVersion\":${jsonEscape(APP_VERSION)}" +
            "}"

        val resp = postJsonWithStatus(LICENSE_ENDPOINT, payload)
        if (resp.statusCode == 0 || resp.body.isBlank()) {
            updateUiState(
                busy = false,
                error = true,
                message = "No se pudo conectar con el servidor de licencias. Revisa tu conexión."
            )
            return
        }

        val map = SimpleJson.parseObject(resp.body)
        val isPro = map?.get("isPro") as? Boolean ?: false
        val revoked = map?.get("revoked") as? Boolean ?: false
        if (isPro) {
            val key = (map?.get("licenseKey") as? String).orEmpty()
            val emailMasked = (map?.get("emailMasked") as? String).orEmpty()
            persistActiveLicense(key, emailMasked)
            clearPendingSession()
            updateUiState(
                busy = false,
                error = false,
                message = "¡Licencia Pro restaurada en este equipo! Clave: $key"
            )
            withContext(Dispatchers.Main) { onProUnlocked() }
        } else if (revoked) {
            clearStoredLicense()
            updateUiState(
                busy = false,
                error = true,
                message = "La licencia de este ordenador fue reembolsada o revocada."
            )
            withContext(Dispatchers.Main) { onProRevoked() }
        } else {
            updateUiState(
                busy = false,
                error = false,
                message = "No hay licencia activa vinculada a este ordenador todavía. Introduce tu clave PUZ-... o email de Stripe."
            )
        }
    }

    private suspend fun persistActiveLicense(key: String, emailMasked: String) {
        storageMutex.withLock {
            if (key.isNotBlank()) {
                PlatformStorage.saveText(KEY_LICENSE_KEY, key)
            }
            if (emailMasked.isNotBlank()) {
                PlatformStorage.saveText(KEY_EMAIL_MASKED, emailMasked)
            }
            PlatformStorage.saveText(KEY_LAST_VERIFIED_MS, System.currentTimeMillis().toString())
        }
        withContext(Dispatchers.Main) {
            if (key.isNotBlank()) activeLicenseKey = key
            if (emailMasked.isNotBlank()) activeEmailMasked = emailMasked
        }
    }

    private suspend fun clearStoredLicense() {
        storageMutex.withLock {
            PlatformStorage.remove(KEY_LICENSE_KEY)
            PlatformStorage.remove(KEY_EMAIL_MASKED)
            PlatformStorage.remove(KEY_LAST_VERIFIED_MS)
        }
        withContext(Dispatchers.Main) {
            activeLicenseKey = null
            activeEmailMasked = null
        }
    }

    private suspend fun clearPendingSession() {
        storageMutex.withLock {
            PlatformStorage.remove(KEY_PENDING_SESSION)
        }
        withContext(Dispatchers.Main) {
            pendingSessionId = null
        }
    }

    private suspend fun updateUiState(busy: Boolean, error: Boolean, message: String?) {
        withContext(Dispatchers.Main) {
            isBusy = busy
            isError = error
            statusMessage = message
        }
    }

    private data class HttpJsonResult(val statusCode: Int, val body: String)

    private suspend fun postJsonWithStatus(url: String, jsonBody: String): HttpJsonResult =
        withContext(Dispatchers.IO) {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    setRequestProperty("User-Agent", USER_AGENT)
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    setRequestProperty("Accept", "application/json")
                    connectTimeout = 12_000
                    readTimeout = 18_000
                }
                conn.outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val text = stream?.use { it.readBytes().decodeToString() }.orEmpty()
                HttpJsonResult(code, text)
            } catch (_: Throwable) {
                HttpJsonResult(0, "")
            } finally {
                conn?.disconnect()
            }
        }
}
