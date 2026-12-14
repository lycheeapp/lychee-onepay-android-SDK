package com.lychee.onepay

/**
 * Pays through your own server, which signs the request and calls Lychee. The SDK never sees your
 * API key or secret.
 */
fun interface LycheePaymentHandler {
    /**
     * Called on the main thread, so do the network call in the background. Call [callback] once,
     * from any thread, when you have the answer.
     */
    fun pay(voucherCode: String, callback: LycheePaymentCallback)
}

fun interface LycheePaymentCallback {
    fun onResult(result: LycheePaymentResult)
}

sealed class LycheePaymentResult {
    /** Lychee took the money: your server got status 700. */
    object Paid : LycheePaymentResult()

    /** The payment was refused and no money moved. [message] is shown to the customer. */
    class Refused(val message: String? = null) : LycheePaymentResult()

    /** You do not know whether the money moved: no answer, or a server error. */
    object Unconfirmed : LycheePaymentResult()
}
