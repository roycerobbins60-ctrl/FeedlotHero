package com.feedlothero.feedlot.ui.billing

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feedlothero.feedlot.data.Customer
import com.feedlothero.feedlot.data.Lot
import com.feedlothero.feedlot.data.Ingredient
import com.feedlothero.feedlot.data.LoadMix
import com.feedlothero.feedlot.data.LoadMixIngredient
import com.feedlothero.feedlot.data.PenFeedingRecord
import com.feedlothero.feedlot.domain.CustomerLotRepository
import com.feedlothero.feedlot.domain.BillingRepository
import com.feedlothero.feedlot.domain.RationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
data class BillingUiState(
    val customers: List<Customer> = emptyList(),
    val selectedCustomerId: Long? = null,
    val startDate: LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date.let { 
        LocalDate(it.year, it.month, 1) 
    },
    val endDate: LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date,
    val invoicePreview: InvoiceDetails? = null,
    val isGenerating: Boolean = false
)

data class InvoiceDetails(
    val customer: Customer,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val lotSummaries: List<LotInvoiceSummary>,
    val yardageTotal: Double,
    val feedTotal: Double,
    val grandTotal: Double
)

data class LotInvoiceSummary(
    val lot: Lot,
    val daysOnFeed: Int,
    val yardageCost: Double,
    val feedLbs: Double,
    val feedCost: Double
)

@OptIn(ExperimentalTime::class)
@HiltViewModel
class BillingViewModel @Inject constructor(
    private val customerRepository: CustomerLotRepository,
    private val billingRepository: BillingRepository,
    private val rationRepository: RationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BillingUiState())
    val uiState: StateFlow<BillingUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            customerRepository.getAllCustomers().collect { customers ->
                _uiState.update { it.copy(customers = customers) }
            }
        }
    }

    fun onCustomerSelected(id: Long) {
        _uiState.update { it.copy(selectedCustomerId = id) }
        calculateInvoicePreview()
    }

    fun onDateRangeSelected(start: LocalDate, end: LocalDate) {
        _uiState.update { it.copy(startDate = start, endDate = end) }
        calculateInvoicePreview()
    }

    private fun calculateInvoicePreview() {
        val state = _uiState.value
        val customerId = state.selectedCustomerId ?: return
        
        viewModelScope.launch {
            val customer = customerRepository.getCustomerById(customerId) ?: return@launch
            val lots = customerRepository.getLotsForCustomer(customerId).first()
            
            val feedingRecords = billingRepository.getFeedingRecordsInRange(state.startDate, state.endDate).first()
            val loadMixes = billingRepository.getLoadMixesInRange(state.startDate, state.endDate).first()
            val loadIngredients = billingRepository.getLoadMixIngredientsInRange(state.startDate, state.endDate).first()
            val allIngredients = rationRepository.getActiveIngredients().first()

            val loadCostPerLb = loadMixes.associate { mix ->
                val ingredients = loadIngredients.filter { it.loadMixId == mix.id }
                val totalCost = ingredients.sumOf { li ->
                    val ingredient = allIngredients.find { it.id == li.ingredientId }
                    val costPerLb = (ingredient?.costPerCwt ?: 0.0) / 100.0
                    li.actualLbs * costPerLb
                }
                val costPerLb = if (mix.totalActualLbs > 0) totalCost / mix.totalActualLbs else 0.0
                mix.id to costPerLb
            }

            val summaries = lots.map { lot ->
                val daysInRange = calculateDaysInRange(lot, state.startDate, state.endDate)
                val yardage = daysInRange * lot.headCount * customer.yardageRate
                
                val lotFeedRecords = feedingRecords.filter { it.penId == lot.penId }
                val totalLbs = lotFeedRecords.sumOf { it.lbsFed }
                val totalFeedCost = lotFeedRecords.sumOf { fr ->
                    val costPerLb = loadCostPerLb[fr.loadMixId] ?: 0.0
                    fr.lbsFed * costPerLb
                }

                LotInvoiceSummary(lot, daysInRange, yardage, totalLbs, totalFeedCost)
            }

            val totalYardage = summaries.sumOf { it.yardageCost }
            val totalFeed = summaries.sumOf { it.feedCost }

            _uiState.update { 
                it.copy(
                    invoicePreview = InvoiceDetails(
                        customer, state.startDate, state.endDate, summaries, 
                        totalYardage, totalFeed, totalYardage + totalFeed
                    )
                )
            }
        }
    }

    private fun calculateDaysInRange(lot: Lot, start: LocalDate, end: LocalDate): Int {
        val actualStart = if (lot.arrivalDate > start) lot.arrivalDate else start
        if (actualStart > end) return 0
        return (end.toEpochDays() - actualStart.toEpochDays() + 1).toInt()
    }

    fun generatePdfInvoice(context: Context) {
        val details = _uiState.value.invoicePreview ?: return
        
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        val paint = Paint()
        
        var y = 50f
        paint.textSize = 24f
        paint.isFakeBoldText = true
        canvas.drawText("FeedlotHero Invoice", 50f, y, paint)
        
        y += 40f
        paint.textSize = 14f
        paint.isFakeBoldText = false
        canvas.drawText("Customer: ${details.customer.name}", 50f, y, paint)
        y += 20f
        canvas.drawText("Period: ${details.startDate} to ${details.endDate}", 50f, y, paint)
        
        y += 40f
        paint.isFakeBoldText = true
        canvas.drawText("Lot Summaries:", 50f, y, paint)
        y += 20f
        paint.isFakeBoldText = false
        paint.textSize = 12f
        
        details.lotSummaries.forEach { summary ->
            canvas.drawText("Lot #${summary.lot.lotNumber}: ${summary.daysOnFeed} days | Yardage: $${"%.2f".format(summary.yardageCost)} | Feed: $${"%.2f".format(summary.feedCost)}", 50f, y, paint)
            y += 15f
        }
        
        y += 30f
        paint.isFakeBoldText = true
        paint.textSize = 14f
        canvas.drawText("Totals:", 50f, y, paint)
        y += 20f
        paint.isFakeBoldText = false
        canvas.drawText("Yardage Total: $${"%.2f".format(details.yardageTotal)}", 50f, y, paint)
        y += 20f
        canvas.drawText("Feed Total: $${"%.2f".format(details.feedTotal)}", 50f, y, paint)
        y += 30f
        paint.textSize = 18f
        paint.isFakeBoldText = true
        canvas.drawText("GRAND TOTAL: $${"%.2f".format(details.grandTotal)}", 50f, y, paint)

        pdfDocument.finishPage(page)

        val file = File(context.getExternalFilesDir(null), "Invoice_${details.customer.name}_${details.endDate}.pdf")
        try {
            pdfDocument.writeTo(FileOutputStream(file))
            
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            
            context.startActivity(Intent.createChooser(intent, "Share Invoice"))

        } catch (e: Exception) {
            Toast.makeText(context, "Error generating PDF", Toast.LENGTH_SHORT).show()
        } finally {
            pdfDocument.close()
        }
    }
}
