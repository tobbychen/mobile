package com.company.enterprise.data.storage

import android.content.SharedPreferences
import com.company.enterprise.manager.VPNConfigStorage

/**
 * SharedPreferences-based implementation of VPNConfigStorage.
 * Stores OpenVPN .ovpn configuration file content.
 */
class SharedPreferencesVPNConfigStorage(
    private val prefs: SharedPreferences
) : VPNConfigStorage {

    companion object {
        private const val KEY_OVPN_CONFIG = "ovpn_config"
    }

    override fun saveConfig(config: String) {
        prefs.edit().putString(KEY_OVPN_CONFIG, config).apply()
    }

    override fun getConfig(): String? = prefs.getString(KEY_OVPN_CONFIG, null)

    override fun clear() {
        prefs.edit().remove(KEY_OVPN_CONFIG).apply()
    }
}
