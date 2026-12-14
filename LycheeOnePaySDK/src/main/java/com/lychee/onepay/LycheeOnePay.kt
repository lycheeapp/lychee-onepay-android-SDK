package com.lychee.onepay

import android.graphics.drawable.Drawable

object LycheeOnePay {
    const val VERSION_NAME = "2.0.0"
    private var storeName: String? = null
    private var storeLogo: Drawable? = null
    private var paymentHandler: LycheePaymentHandler? = null

    fun initialize(storeName: String, storeLogo: Drawable? = null, paymentHandler: LycheePaymentHandler) {
        this.storeName = storeName
        this.storeLogo = storeLogo
        this.paymentHandler = paymentHandler
    }

    private fun checkInitialization() {
        if (paymentHandler == null) {
            throw IllegalStateException("LycheeOnePay is not initialized. Call initialize() first.")
        }
    }

    fun getStoreName(): String? {
        checkInitialization()
        return storeName
    }

    fun getStoreLogo(): Drawable? {
        checkInitialization()
        return storeLogo
    }

    internal fun getPaymentHandler(): LycheePaymentHandler {
        checkInitialization()
        return paymentHandler!!
    }
}
