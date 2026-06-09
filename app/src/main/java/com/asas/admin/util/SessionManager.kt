// app/src/main/java/com/asas/admin/util/SessionManager.kt
package com.asas.admin.util

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("AsasSession", Context.MODE_PRIVATE)

    companion object {
        const val KEY_TOKEN    = "token"
        const val KEY_USER_ID  = "user_id"
        const val KEY_NAME     = "name"
        const val KEY_EMAIL    = "email"
        const val KEY_ROLE     = "role"
        const val KEY_PHONE    = "phone"
    }

    fun saveSession(token: String, id: Int, name: String, email: String, role: String, phone: String?) {
        prefs.edit().apply {
            putString(KEY_TOKEN,   token)
            putInt   (KEY_USER_ID, id)
            putString(KEY_NAME,    name)
            putString(KEY_EMAIL,   email)
            putString(KEY_ROLE,    role)
            putString(KEY_PHONE,   phone ?: "")
            apply()
        }
    }

    fun isLoggedIn(): Boolean = prefs.getString(KEY_TOKEN, null) != null

    fun getToken()  : String  = prefs.getString(KEY_TOKEN,  "") ?: ""
    fun getUserId() : Int     = prefs.getInt(KEY_USER_ID, 0)
    fun getName()   : String  = prefs.getString(KEY_NAME,  "") ?: ""
    fun getEmail()  : String  = prefs.getString(KEY_EMAIL, "") ?: ""
    fun getRole()   : String  = prefs.getString(KEY_ROLE,  "") ?: ""
    fun isAdmin()   : Boolean = getRole() == "admin"

    fun clearSession() = prefs.edit().clear().apply()
}
