package com.example.puzzle

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import java.security.MessageDigest

/**
 * Runtime anti-cloning & repackaging guard.
 * - Skipped on debuggable builds so local development and testing work normally.
 * - In release builds, checks that:
 *   1) packageName matches the official EdgeFirst Puzzle package ID.
 *   2) The APK is either signed by our official release certificate SHA-256
 *      OR installed via an official store installer (e.g. Google Play Store
 *      with Play App Signing).
 */
internal object AppIntegrityGuard {
    // Encoded "com.edgefirst.puzzle" to avoid trivial plaintext replacement in smali
    private val expectedPkgCodes = intArrayOf(
        99, 111, 109, 46, 101, 100, 103, 101, 102, 105,
        114, 115, 116, 46, 112, 117, 122, 122, 108, 101
    )
    // Encoded ".pro" suffix for the giftPro flavor
    private val proSuffixCodes = intArrayOf(46, 112, 114, 111)

    // Official upload / direct release certificate SHA-256 (lowercase hex, no colons)
    private val trustedCertSha256 = setOf(
        "21c9f48dcf4fcad6f0bc93099366d5ca119c7dbb74bad83a4b47ae2a533721dd"
    )

    private val officialStoreInstallers = setOf(
        "com.android.vending",
        "com.google.android.feedback"
    )

    fun isAuthentic(context: Context): Boolean {
        val isDebuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (isDebuggable) return true

        val expectedPkg = buildString(expectedPkgCodes.size + proSuffixCodes.size) {
            for (c in expectedPkgCodes) append(c.toChar())
            if (BuildConfig.FORCE_PRO_EDITION) {
                for (c in proSuffixCodes) append(c.toChar())
            }
        }
        if (context.packageName != expectedPkg) {
            return false
        }

        val installer = resolveInstallerPackage(context)
        if (installer != null && installer in officialStoreInstallers) {
            return true
        }

        val certHashes = signingCertSha256(context)
        return certHashes.any { it in trustedCertSha256 }
    }

    private fun resolveInstallerPackage(context: Context): String? = runCatching {
        val pm = context.packageManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            pm.getInstallSourceInfo(context.packageName).installingPackageName
        } else {
            @Suppress("DEPRECATION")
            pm.getInstallerPackageName(context.packageName)
        }
    }.getOrNull()

    private fun signingCertSha256(context: Context): List<String> = runCatching {
        val pm = context.packageManager
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            val signingInfo = info.signingInfo ?: return@runCatching emptyList()
            if (signingInfo.hasMultipleSigners()) {
                signingInfo.apkContentsSigners
            } else {
                signingInfo.signingCertificateHistory
            }
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES).signatures
        } ?: return@runCatching emptyList()

        val md = MessageDigest.getInstance("SHA-256")
        signatures.map { sig ->
            md.digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
        }
    }.getOrDefault(emptyList())
}
