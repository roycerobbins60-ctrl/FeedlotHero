package com.feedlothero.feedlot.util

import com.feedlothero.feedlot.domain.Customer

data class InvoiceData(
    val customer: Customer,
    val dateRange: String,
    val yardageTotal: Double,
    val feedTotal: Double,
    val totalAmount: Double,
    val lineItems: List<InvoiceLineItem>
)

data class InvoiceLineItem(
    val date: String,
    val description: String,
    val quantity: Double,
    val rate: Double,
    val amount: Double
)

expect class PdfGenerator() {
    fun generateInvoicePdf(invoiceData: InvoiceData)
}
