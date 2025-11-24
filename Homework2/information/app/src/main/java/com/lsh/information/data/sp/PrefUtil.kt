package com.lsh.information.data.sp

import android.content.Context

object PrefUtil {
    private const val NAME = "app_prefs"
    private const val KEY_NAME = "key_name"
    private const val KEY_SIG = "key_sig"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun setName(ctx: Context, name: String) {
        prefs(ctx).edit().putString(KEY_NAME, name).apply()
    }

    fun getName(ctx: Context): String = prefs(ctx).getString(KEY_NAME, "") ?: ""

    fun setSignature(ctx: Context, sig: String) {
        prefs(ctx).edit().putString(KEY_SIG, sig).apply()
    }

    fun getSignature(ctx: Context): String = prefs(ctx).getString(KEY_SIG, "个性签名：暂无") ?: "个性签名：暂无"
}