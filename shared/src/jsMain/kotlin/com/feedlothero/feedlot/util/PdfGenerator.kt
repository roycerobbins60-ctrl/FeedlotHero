package com.feedlothero.feedlot.util

import kotlinx.browser.window

actual class PdfGenerator actual constructor() {
    actual fun generateInvoicePdf(invoiceData: InvoiceData) {
        // In a real WASM app, we would use a library like jsPDF via JS interop
        // For now, we'll trigger a print or a simplified JS call
        val printContent = """
            <html>
                <body>
                    <h1>FEEDLOT HERO INVOICE</h1>
                    <p><b>Customer:</b> ${invoiceData.customer.name}</p>
                    <p><b>Date Range:</b> ${invoiceData.dateRange}</p>
                    <hr/>
                    <table style="width:100%">
                        <tr>
                            <th align="left">Description</th>
                            <th align="right">Qty</th>
                            <th align="right">Rate</th>
                            <th align="right">Amount</th>
                        </tr>
                        ${invoiceData.lineItems.joinToString("") { item ->
                            "<tr><td>${item.description}</td><td align='right'>${item.quantity}</td><td align='right'>${item.rate}</td><td align='right'>${item.amount}</td></tr>"
                        }}
                    </table>
                    <hr/>
                    <h2 align="right">TOTAL DUE: $${invoiceData.totalAmount}</h2>
                </body>
            </html>
        """.trimIndent()
        
        val printWindow = window.open("", "_blank")
        printWindow?.let {
            it.document.write(printContent)
            it.document.close()
            it.print()
        }
    }
}
