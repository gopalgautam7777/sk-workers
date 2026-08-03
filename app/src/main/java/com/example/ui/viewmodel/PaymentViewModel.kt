package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.Payment
import com.example.data.repository.PaymentRepository
import com.example.data.repository.WorkRepository
import com.example.util.NepaliFormatter
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PaymentSummaryState(
    val totalWorkAmount: Double = 0.0,
    val totalReceivedAmount: Double = 0.0,
    val remainingDue: Double = 0.0
)

class PaymentViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val paymentRepository = PaymentRepository(db.paymentDao())
    val workRepository = WorkRepository(db.workRecordDao())

    val allPayments: StateFlow<List<Payment>> = paymentRepository.allPayments.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val paymentSummary: StateFlow<PaymentSummaryState> = combine(
        workRepository.totalWorkAmount,
        paymentRepository.totalPaymentReceived
    ) { workAmt, rcvAmt ->
        val w = workAmt ?: 0.0
        val r = rcvAmt ?: 0.0
        PaymentSummaryState(
            totalWorkAmount = w,
            totalReceivedAmount = r,
            remainingDue = w - r
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        PaymentSummaryState()
    )

    fun addPayment(date: String, amount: Double, remarks: String) {
        viewModelScope.launch {
            if (amount > 0) {
                val payment = Payment(
                    date = date.ifBlank { NepaliFormatter.getCurrentDate() },
                    amount = amount,
                    remarks = remarks.trim()
                )
                paymentRepository.insertPayment(payment)
            }
        }
    }

    fun deletePayment(payment: Payment) {
        viewModelScope.launch {
            paymentRepository.deletePayment(payment)
        }
    }

    fun updatePayment(payment: Payment) {
        viewModelScope.launch {
            paymentRepository.updatePayment(payment)
        }
    }
}
