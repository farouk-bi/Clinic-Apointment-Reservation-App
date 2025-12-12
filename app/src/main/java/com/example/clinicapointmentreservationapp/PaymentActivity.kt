package com.example.clinicapointmentreservationapp

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.stripe.android.PaymentConfiguration
import com.stripe.android.Stripe
import com.stripe.android.model.ConfirmPaymentIntentParams
import com.stripe.android.payments.paymentlauncher.PaymentLauncher
import com.stripe.android.payments.paymentlauncher.PaymentResult
import com.stripe.android.view.CardInputWidget

class PaymentActivity : AppCompatActivity() {

    private lateinit var stripe: Stripe
    private lateinit var paymentLauncher: PaymentLauncher
    private lateinit var toolbar: MaterialToolbar
    private lateinit var cardInputWidget: CardInputWidget
    private lateinit var payButton: Button

    // This would be fetched from your backend
    private val clientSecret = "pi_3J..."

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)

        toolbar = findViewById(R.id.toolbar)
        cardInputWidget = findViewById(R.id.card_input_widget)
        payButton = findViewById(R.id.pay_button)

        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Initialize Stripe
        val stripePublishableKey = "pk_test_..."
        PaymentConfiguration.init(applicationContext, stripePublishableKey)
        stripe = Stripe(applicationContext, stripePublishableKey)
        paymentLauncher = PaymentLauncher.create(
            this,
            PaymentConfiguration.getInstance(applicationContext).publishableKey,
            PaymentConfiguration.getInstance(applicationContext).stripeAccountId,
            ::onPaymentResult
        )

        payButton.setOnClickListener {
            val params = cardInputWidget.paymentMethodCreateParams
            if (params != null) {
                val confirmParams = ConfirmPaymentIntentParams.createWithPaymentMethodCreateParams(params, clientSecret)
                paymentLauncher.confirm(confirmParams)
            } else {
                // Show error
            }
        }
    }

    private fun onPaymentResult(paymentResult: PaymentResult) {
        val message = when (paymentResult) {
            is PaymentResult.Completed -> {
                setResult(Activity.RESULT_OK)
                "Payment completed"
            }
            is PaymentResult.Canceled -> "Payment canceled"
            is PaymentResult.Failed -> "Payment failed: ${paymentResult.throwable.message}"
        }
        AlertDialog.Builder(this)
            .setTitle("Payment Result")
            .setMessage(message)
            .setPositiveButton("OK") { _, _ -> finish() }
            .create()
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}