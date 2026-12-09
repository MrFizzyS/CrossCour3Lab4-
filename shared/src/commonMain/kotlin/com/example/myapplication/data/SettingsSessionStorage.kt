package com.example.myapplication.data

import com.example.myapplication.domain.SessionStorage
import com.example.myapplication.domain.model.CurrentUser
import com.russhwolf.settings.Settings

class SettingsSessionStorage(private val settings: Settings) : SessionStorage {

    override fun get(): CurrentUser? {
        val id = settings.getIntOrNull(KEY_ID) ?: return null
        return CurrentUser(id, settings.getString(KEY_ROLE, "user"))
    }

    override fun save(user: CurrentUser) {
        settings.putInt(KEY_ID, user.id)
        settings.putString(KEY_ROLE, user.role)
    }

    override fun clear() {
        settings.remove(KEY_ID)
        settings.remove(KEY_ROLE)
    }

    private companion object {
        const val KEY_ID = "session_user_id"
        const val KEY_ROLE = "session_role"
    }
}