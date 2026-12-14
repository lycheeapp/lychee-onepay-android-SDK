# Lychee OnePay Android SDK

A payment screen where your customer types a OnePay voucher code. **Your server** does the payment.

## How it works

```
This screen                   Your server                      Lychee
    |  pay(code, callback)          |                               |
    |------------------------------>|  sign, POST /public/one-pay/pay
    |                               |------------------------------>|
    |                               |<------------------------------|
    |   Paid / Refused              |                               |
    |<------------------------------|                               |
```

The SDK never sees your API key or secret. Keep both on your server: anything inside an app can be read by
whoever has the app. Ask Lychee for the OnePay merchant API guide (server to server) to write the server part.

## Installation

1. Put `LycheeOnePaySDK-release.aar` in your project's `libs/` folder.
2. Add it, with AppCompat, to your app's `build.gradle`:

```groovy
implementation(files("libs/LycheeOnePaySDK-release.aar"))
implementation 'androidx.appcompat:appcompat:<version>'
```

3. Use `minSdk` 26 or higher.

## Usage

Initialize the SDK with your store details and how to pay:

```kotlin
LycheeOnePay.initialize(storeName = "Your Store Name", storeLogo = null) { voucherCode, callback ->
    // Your own API call to your own server, in the background.
    myApi.payWithLychee(orderId, voucherCode) { answer ->
        callback.onResult(
            when {
                answer == null -> LycheePaymentResult.Unconfirmed   // no answer, or a server error
                answer.paid -> LycheePaymentResult.Paid
                else -> LycheePaymentResult.Refused(answer.message)
            }
        )
    }
}
```

Then open the payment screen with the amount as a `Double` extra named `"AMOUNT"`:

```kotlin
val paymentLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
    if (result.resultCode == Activity.RESULT_OK) {
        // paid
    }
}

val intent = Intent(this, LycheePaymentActivity::class.java)
intent.putExtra("AMOUNT", amount)
paymentLauncher.launch(intent)
```

It works the same from Jetpack Compose: launch the same intent from your button.

| What you answer | The customer sees |
|---|---|
| `Paid` | The success screen |
| `Refused(message)` | Your message under the code |
| `Unconfirmed` | The payment could not be confirmed, check with the store |

Always call the callback: the screen waits for it. `pay` is called on the main thread, and you can answer from
any thread. Do not keep a reference to your activity in the handler longer than the payment screen is open.

## On your server

- **Take the amount from your own order**, never from what the app sends.
- Answer "paid" only when Lychee answers status `700`.
- Use one `Idempotency-Key` per order. When you got no answer, or an HTTP 500, send the payment again with the
  same key, amount and code; it is not charged twice.

## Upgrading from version 1

`initialize` no longer takes `apiKey`, `secretKey` or `baseUrl`. Remove them, pass a payment handler, and **ask
Lychee for a new API key**: a secret that shipped inside an app is no longer secret. Lychee stops accepting the
old signature after 30 June 2027.

The SDK no longer adds the `INTERNET` permission to your app; declare it yourself if you have not.
