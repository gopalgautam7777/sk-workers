package com.example.data.repository

import com.example.data.dao.PaymentDao
import com.example.data.model.Payment
import kotlinx.coroutines.flow.Flow

class PaymentRepository(private val paymentDao: PaymentDao) {
    val allPayments: Flow<List<Payment>> = paymentDao.getAllPayments()
    val totalPaymentReceived: Flow<Double?> = paymentDao.getTotalPaymentReceived()

    suspend fun insertPayment(payment: Payment): Long = paymentDao.insertPayment(payment)
    suspend fun updatePayment(payment: Payment) = paymentDao.updatePayment(payment)
    suspend fun deletePayment(payment: Payment) = paymentDao.deletePayment(payment)
}
