package org.gozaltech.a11yswitcher.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.annotation.StringRes
import org.gozaltech.a11yswitcher.R

private fun Context.toast(
    @StringRes message: Int,
) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

fun Context.toastUnless(
    succeeded: Boolean,
    @StringRes failure: Int,
) {
    if (!succeeded) toast(failure)
}

fun Context.copyToClipboard(text: String) {
    getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText(text, text))
    toast(R.string.copied)
}
