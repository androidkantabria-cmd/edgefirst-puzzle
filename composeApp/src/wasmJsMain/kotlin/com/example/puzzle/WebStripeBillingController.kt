@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package com.example.puzzle

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.puzzle.data.SimpleJson
import com.example.puzzle.storage.GameSaveRepository
import com.example.puzzle.storage.PlatformStorage
import kotlinx.browser.window
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.await
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.w3c.fetch.Response
import kotlin.js.JsString
import kotlin.js.Promise
import kotlin.js.toJsString
import kotlin.random.Random

private fun webFetchPostJson(url: JsString, body: JsString, timeoutMs: Int): Promise<Response> = js(
    "(() => { const c = typeof AbortController !== 'undefined' ? new AbortController() : null; const t = c ? setTimeout(() => c.abort(), timeoutMs) : 0; return fetch(url, { method: 'POST', headers: { 'Content-Type': 'application/json; charset=utf-8', 'Accept': 'application/json' }, body: body, signal: c ? c.signal : undefined }).finally(() => { if (t) clearTimeout(t); }); })()"
)

private fun jsExtractQueryParam(search: JsString, name: JsString): JsString = js(
    "(() => { try { return new URLSearchParams(search).get(name) || ''; } catch (_) { return ''; } })()"
)

private fun jsCleanStripeParamFromUrl(): Unit = js(
    "(() => { try { const u = new URL(window.location.href); if (u.searchParams.has('stripe_session_id')) { u.searchParams.delete('stripe_session_id'); window.history.replaceState({}, '', u.pathname + (u.search ? u.search : '') + u.hash); } } catch (_) {} })()"
)

private fun jsBrowserPlatformLabel(): JsString = js(
    "(() => { try { const ua = navigator.userAgent || ''; if (/Safari/i.test(ua) && !/Chrome|CriOS|Edg/i.test(ua)) return 'Safari'; if (/Edg/i.test(ua)) return 'Edge'; if (/Firefox/i.test(ua)) return 'Firefox'; if (/Chrome/i.test(ua)) return 'Chrome'; return 'Web'; } catch (_) { return 'Web'; } })()"
)

private fun jsCurrentBasePageUrl(): JsString = js(
    "(() => { try { return window.location.origin + window.location.pathname; } catch (_) { return 'https://edgefirst.es/j9k4p/'; } })()"
)

/**
 * Safari & Web WasmJS Stripe Checkout + License controller (9,90 € one-time, shared across Windows, Mac & Safari).
 * Uses direct same-tab navigation for Stripe Checkout so Safari's popup blocker never blocks checkout.
 */
class WebStripeBillingController(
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

        private const val KEY_DEVICE_ID = "web_stripe_device_id"
        private const val KEY_LICENSE_KEY = "web_stripe_license_key"
        private const val KEY_EMAIL_MASKED = "web_stripe_email_masked"
        private const val KEY_PENDING_SESSION = "web_stripe_pending_session"

        private val DEVICE_ID_REGEX = Regex("^[A-Za-z0-9_-]{8,128}$")
        private val LICENSE_KEY_REGEX = Regex("^PUZ-[A-Z0-9]{4}-[A-Z0-9]{4}-[A-Z0-9]{4}$")

        private fun normalizeLicenseInput(raw: String): String =
            raw.trim()
                .uppercase()
                .replace('–', '-')
                .replace('—', '-')
                .replace('−', '-')
                .replace(Regex("\\s+"), "-")

        private fun isEmailFormat(raw: String): Boolean {
            val s = raw.trim().lowercase()
            return s.length in 5..160 && Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$").matches(s)
        }

        private fun jsonEscape(text: String): String {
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

        private fun randomHex(len: Int): String {
            val chars = "0123456789abcdef"
            return buildString(len) {
                repeat(len) { append(chars[Random.nextInt(chars.length)]) }
            }
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val deviceId: String by lazy {
        val saved = PlatformStorage.loadText(KEY_DEVICE_ID)?.trim().orEmpty()
        if (DEVICE_ID_REGEX.matches(saved)) {
            saved
        } else {
            val fresh = "webd_${randomHex(24)}"
            PlatformStorage.saveText(KEY_DEVICE_ID, fresh)
            fresh
        }
    }

    private val browserLabel: String by lazy {
        runCatching { jsBrowserPlatformLabel().toString() }.getOrDefault("Safari/Web")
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
            val urlSession = runCatching {
                val search = window.location.search
                jsExtractQueryParam(search.toJsString(), "stripe_session_id".toJsString()).toString().trim()
            }.getOrDefault("")

            if (urlSession.startsWith("cs_")) {
                PlatformStorage.saveText(KEY_PENDING_SESSION, urlSession)
                pendingSessionId = urlSession
                runCatching { jsCleanStripeParamFromUrl() }
                checkSessionOnce(urlSession, silent = false)
                return@launch
            }

            verifyDeviceSilently()
            val pending = pendingSessionId
            if (!pending.isNullOrBlank() && activeLicenseKey.isNullOrBlank()) {
                checkSessionOnce(pending, silent = true)
            }
        }
    }

    fun destroy() {
        scope.cancel()
    }

    fun buyPro() {
        if (isBusy) return
        scope.launch {
            isBusy = true
            isError = false
            statusMessage = "Conectando con Stripe Checkout (9,90 €)..."

            val lang = GameSaveRepository.loadLanguageCode()
            val returnUrl = runCatching { jsCurrentBasePageUrl().toString() }.getOrDefault("https://edgefirst.es/j9k4p/")
            val payload = "{" +
                "\"deviceId\":${jsonEscape(deviceId)}," +
                "\"osName\":${jsonEscape("Web · $browserLabel")}," +
                "\"deviceLabel\":${jsonEscape(browserLabel)}," +
                "\"appVersion\":${jsonEscape(APP_VERSION)}," +
                "\"lang\":${jsonEscape(lang)}," +
                "\"returnUrl\":${jsonEscape(returnUrl)}" +
                "}"

            val (statusCode, body) = postJsonWithStatus(CHECKOUT_ENDPOINT, payload)
            if (statusCode == 0 || body.isBlank()) {
                isBusy = false
                isError = true
                statusMessage = "Sin conexión con Stripe. Comprueba tu conexión e inténtalo de nuevo."
                return@launch
            }

            val map = SimpleJson.parseObject(body)
            val ok = map?.get("ok") as? Boolean ?: false
            if (!ok) {
                isBusy = false
                isError = true
                statusMessage = (map?.get("error") as? String) ?: "No se pudo abrir Stripe (HTTP $statusCode)."
                return@launch
            }

            val alreadyPro = map["alreadyPro"] as? Boolean ?: false
            if (alreadyPro) {
                val key = (map["licenseKey"] as? String).orEmpty()
                persistActiveLicense(key, activeEmailMasked.orEmpty())
                isBusy = false
                isError = false
                statusMessage = "¡Ya tienes EdgeFirst Puzzle Pro activo en este navegador!"
                onProUnlocked()
                return@launch
            }

            val checkoutUrl = (map["checkoutUrl"] as? String).orEmpty()
            val sessionId = (map["sessionId"] as? String).orEmpty()
            if (!checkoutUrl.startsWith("https://") || sessionId.isBlank()) {
                isBusy = false
                isError = true
                statusMessage = "Respuesta incompleta de Stripe. Reintenta en unos segundos."
                return@launch
            }

            PlatformStorage.saveText(KEY_PENDING_SESSION, sessionId)
            pendingSessionId = sessionId
            isBusy = false
            isError = false
            statusMessage = "Redirigiendo a Stripe Checkout..."
            // Direct location navigation works reliably in Safari (macOS/iPadOS/iOS) without popup blocking
            runCatching { window.location.href = checkoutUrl }
        }
    }

    fun checkPendingPaymentNow() {
        if (isBusy) return
        scope.launch {
            isBusy = true
            isError = false
            statusMessage = "Verificando pago con Stripe..."
            val sid = pendingSessionId
            if (!sid.isNullOrBlank()) {
                if (checkSessionOnce(sid, silent = false)) return@launch
            }
            verifyDeviceWithFeedback()
        }
    }

    fun restoreOrVerify() {
        if (isBusy) return
        scope.launch {
            isBusy = true
            isError = false
            statusMessage = "Comprobando licencia de este navegador..."
            val sid = pendingSessionId
            if (!sid.isNullOrBlank()) {
                if (checkSessionOnce(sid, silent = true)) return@launch
            }
            verifyDeviceWithFeedback()
        }
    }

    fun activateWithKeyOrEmail(rawInput: String) {
        if (isBusy) return
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) {
            isError = true
            statusMessage = "Introduce tu clave PUZ-XXXX-XXXX-XXXX o el email usado en Stripe."
            return
        }

        val isEmail = trimmed.contains("@")
        if (isEmail && !isEmailFormat(trimmed)) {
            isError = true
            statusMessage = "Ese email no parece válido. Usa el correo con el que pagaste en Stripe."
            return
        }

        val normalizedKey = normalizeLicenseInput(trimmed)
        if (!isEmail && !LICENSE_KEY_REGEX.matches(normalizedKey)) {
            isError = true
            statusMessage = "Formato inválido. Usa PUZ-XXXX-XXXX-XXXX o tu email de Stripe."
            return
        }

        scope.launch {
            isBusy = true
            isError = false
            statusMessage = if (isEmail) "Buscando compra en Stripe..." else "Activando clave en $browserLabel..."

            val payload = if (isEmail) {
                "{" +
                    "\"action\":\"restore_email\"," +
                    "\"deviceId\":${jsonEscape(deviceId)}," +
                    "\"email\":${jsonEscape(trimmed.lowercase())}," +
                    "\"osName\":${jsonEscape("Web · $browserLabel")}," +
                    "\"deviceLabel\":${jsonEscape(browserLabel)}," +
                    "\"appVersion\":${jsonEscape(APP_VERSION)}" +
                    "}"
            } else {
                "{" +
                    "\"action\":\"activate_key\"," +
                    "\"deviceId\":${jsonEscape(deviceId)}," +
                    "\"licenseKey\":${jsonEscape(normalizedKey)}," +
                    "\"osName\":${jsonEscape("Web · $browserLabel")}," +
                    "\"deviceLabel\":${jsonEscape(browserLabel)}," +
                    "\"appVersion\":${jsonEscape(APP_VERSION)}" +
                    "}"
            }

            val (statusCode, body) = postJsonWithStatus(LICENSE_ENDPOINT, payload)
            if (statusCode == 0 || body.isBlank()) {
                isBusy = false
                isError = true
                statusMessage = "Sin conexión con el servidor de licencias."
                return@launch
            }

            val map = SimpleJson.parseObject(body)
            val ok = map?.get("ok") as? Boolean ?: false
            val isPro = map?.get("isPro") as? Boolean ?: false
            if (ok && isPro) {
                val key = (map["licenseKey"] as? String).orEmpty()
                val emailMasked = (map["emailMasked"] as? String).orEmpty()
                persistActiveLicense(key, emailMasked)
                clearPendingSession()
                isBusy = false
                isError = false
                statusMessage = "¡EdgeFirst Puzzle Pro activado! Clave: $key"
                onProUnlocked()
            } else {
                isBusy = false
                isError = true
                statusMessage = (map?.get("error") as? String) ?: "No se pudo activar la licencia (HTTP $statusCode)."
            }
        }
    }

    private suspend fun checkSessionOnce(sessionId: String, silent: Boolean): Boolean {
        val payload = "{" +
            "\"action\":\"check_session\"," +
            "\"deviceId\":${jsonEscape(deviceId)}," +
            "\"sessionId\":${jsonEscape(sessionId)}," +
            "\"osName\":${jsonEscape("Web · $browserLabel")}," +
            "\"deviceLabel\":${jsonEscape(browserLabel)}," +
            "\"appVersion\":${jsonEscape(APP_VERSION)}" +
            "}"

        val (statusCode, body) = postJsonWithStatus(LICENSE_ENDPOINT, payload)
        if (statusCode == 0 || body.isBlank()) {
            if (!silent) {
                isBusy = false
                isError = true
                statusMessage = "Sin conexión al comprobar el pago."
            }
            return false
        }

        val map = SimpleJson.parseObject(body)
        val ok = map?.get("ok") as? Boolean ?: false
        val isPro = map?.get("isPro") as? Boolean ?: false
        val pending = map?.get("pending") as? Boolean ?: false
        val status = (map?.get("status") as? String).orEmpty()

        if (ok && isPro) {
            val key = (map["licenseKey"] as? String).orEmpty()
            val emailMasked = (map["emailMasked"] as? String).orEmpty()
            persistActiveLicense(key, emailMasked)
            clearPendingSession()
            isBusy = false
            isError = false
            statusMessage = "¡EdgeFirst Puzzle Pro activado en $browserLabel! Clave: $key"
            onProUnlocked()
            return true
        }

        if (status == "cancelled" || status == "expired") {
            clearPendingSession()
            isBusy = false
            isError = false
            statusMessage = "Pago cancelado o caducado."
            return true
        }

        if (!silent) {
            isBusy = false
            isError = !pending
            statusMessage = if (pending) {
                "Pago pendiente en Stripe. Espera unos segundos y pulsa Verificar."
            } else {
                (map?.get("error") as? String) ?: "Aún no consta el pago en Stripe."
            }
        }
        return false
    }

    private suspend fun verifyDeviceSilently() {
        val storedKey = activeLicenseKey.orEmpty()
        val payload = "{" +
            "\"action\":\"verify_device\"," +
            "\"deviceId\":${jsonEscape(deviceId)}," +
            "\"licenseKey\":${jsonEscape(storedKey)}," +
            "\"osName\":${jsonEscape("Web · $browserLabel")}," +
            "\"deviceLabel\":${jsonEscape(browserLabel)}," +
            "\"appVersion\":${jsonEscape(APP_VERSION)}" +
            "}"

        val (statusCode, body) = postJsonWithStatus(LICENSE_ENDPOINT, payload)
        if (statusCode == 0 || body.isBlank()) return

        val map = SimpleJson.parseObject(body) ?: return
        if (map["ok"] as? Boolean != true) return
        val isPro = map["isPro"] as? Boolean ?: false
        val revoked = map["revoked"] as? Boolean ?: false
        if (isPro) {
            persistActiveLicense((map["licenseKey"] as? String).orEmpty(), (map["emailMasked"] as? String).orEmpty())
            onProUnlocked()
        } else if (revoked) {
            clearStoredLicense()
            isError = true
            statusMessage = "Licencia reembolsada o revocada."
            onProRevoked()
        }
    }

    private suspend fun verifyDeviceWithFeedback() {
        val storedKey = activeLicenseKey.orEmpty()
        val payload = "{" +
            "\"action\":\"verify_device\"," +
            "\"deviceId\":${jsonEscape(deviceId)}," +
            "\"licenseKey\":${jsonEscape(storedKey)}," +
            "\"osName\":${jsonEscape("Web · $browserLabel")}," +
            "\"deviceLabel\":${jsonEscape(browserLabel)}," +
            "\"appVersion\":${jsonEscape(APP_VERSION)}" +
            "}"

        val (statusCode, body) = postJsonWithStatus(LICENSE_ENDPOINT, payload)
        if (statusCode == 0 || body.isBlank()) {
            isBusy = false
            isError = true
            statusMessage = "No se pudo conectar con el servidor de licencias."
            return
        }

        val map = SimpleJson.parseObject(body)
        val isPro = map?.get("isPro") as? Boolean ?: false
        val revoked = map?.get("revoked") as? Boolean ?: false
        if (isPro) {
            val key = (map["licenseKey"] as? String).orEmpty()
            persistActiveLicense(key, (map["emailMasked"] as? String).orEmpty())
            clearPendingSession()
            isBusy = false
            isError = false
            statusMessage = "¡Licencia Pro restaurada! Clave: $key"
            onProUnlocked()
        } else if (revoked) {
            clearStoredLicense()
            isBusy = false
            isError = true
            statusMessage = "La licencia fue reembolsada o revocada."
            onProRevoked()
        } else {
            isBusy = false
            isError = false
            statusMessage = "Sin licencia activa todavía. Introduce tu clave PUZ-... o el email usado en Stripe."
        }
    }

    private fun persistActiveLicense(key: String, emailMasked: String) {
        if (key.isNotBlank()) {
            PlatformStorage.saveText(KEY_LICENSE_KEY, key)
            activeLicenseKey = key
        }
        if (emailMasked.isNotBlank()) {
            PlatformStorage.saveText(KEY_EMAIL_MASKED, emailMasked)
            activeEmailMasked = emailMasked
        }
    }

    private fun clearStoredLicense() {
        PlatformStorage.remove(KEY_LICENSE_KEY)
        PlatformStorage.remove(KEY_EMAIL_MASKED)
        activeLicenseKey = null
        activeEmailMasked = null
    }

    private fun clearPendingSession() {
        PlatformStorage.remove(KEY_PENDING_SESSION)
        pendingSessionId = null
    }

    private suspend fun postJsonWithStatus(url: String, jsonBody: String): Pair<Int, String> {
        return runCatching {
            val response: Response = webFetchPostJson(url.toJsString(), jsonBody.toJsString(), 18_000).await()
            val text: JsString = response.text().await()
            response.status.toInt() to text.toString()
        }.getOrDefault(0 to "")
    }
}
