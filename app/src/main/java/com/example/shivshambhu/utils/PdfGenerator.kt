package com.example.shivshambhu.utils

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.shivshambhu.data.model.OrderItem
import com.itextpdf.kernel.colors.ColorConstants
import com.itextpdf.kernel.colors.DeviceRgb
import com.itextpdf.kernel.colors.Color
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.borders.SolidBorder
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.layout.properties.UnitValue
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object PdfGenerator {
    
    private val primaryColor = DeviceRgb(219, 48, 34) // #DB3022
    private val grayColor = DeviceRgb(102, 102, 102)
    private val lightGrayColor = DeviceRgb(245, 245, 245)
    
    fun generateInvoicePdf(
        context: Context,
        orderId: String,
        orderDate: String,
        orderItems: List<OrderItem>,
        subtotal: Double,
        discount: Double,
        deliveryCharges: Double,
        total: Double,
        paymentMethod: String
    ): String? {
        return try {
            val filename = "Invoice_$orderId.pdf"
            val outputStream: OutputStream?
            val filePath: String
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS + "/ShivShambhu Invoices")
                }
                val uri = resolver.insert(MediaStore.Files.getContentUri("external"), contentValues)
                outputStream = uri?.let { resolver.openOutputStream(it) }
                filePath = "Documents/ShivShambhu Invoices/$filename"
            } else {
                val documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
                val appDir = File(documentsDir, "ShivShambhu Invoices")
                if (!appDir.exists()) {
                    appDir.mkdirs()
                }
                val file = File(appDir, filename)
                outputStream = FileOutputStream(file)
                filePath = file.absolutePath
            }
            
            outputStream?.use { stream ->
                val pdfWriter = PdfWriter(stream)
                val pdfDocument = PdfDocument(pdfWriter)
                val document = Document(pdfDocument)
                
                // Add content to PDF
                addHeader(document)
                addOrderDetails(document, orderId, orderDate, paymentMethod)
                addItemsTable(document, orderItems)
                addPriceSummary(document, subtotal, discount, deliveryCharges, total)
                addFooter(document)
                
                document.close()
            }
            
            filePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    private fun addHeader(document: Document) {
        val header = Paragraph("INVOICE")
            .setFontSize(28f)
            .setBold()
            .setFontColor(primaryColor)
            .setMarginBottom(5f)
        
        val companyName = Paragraph("ShivShambhu")
            .setFontSize(16f)
            .setFontColor(grayColor)
            .setMarginBottom(20f)
        
        document.add(header)
        document.add(companyName)
        
        // Add horizontal line
        val line = Table(UnitValue.createPercentArray(floatArrayOf(100f)))
            .setWidth(UnitValue.createPercentValue(100f))
            .setBorder(SolidBorder(primaryColor, 2f))
            .setMarginBottom(20f)
        document.add(line)
    }
    
    private fun addOrderDetails(document: Document, orderId: String, orderDate: String, paymentMethod: String) {
        val detailsTable = Table(UnitValue.createPercentArray(floatArrayOf(40f, 60f)))
            .setWidth(UnitValue.createPercentValue(100f))
            .setMarginBottom(20f)
        
        detailsTable.addCell(createDetailCell("Order ID:", false))
        detailsTable.addCell(createDetailCell("#$orderId", true))
        
        detailsTable.addCell(createDetailCell("Order Date:", false))
        detailsTable.addCell(createDetailCell(orderDate, true))
        
        detailsTable.addCell(createDetailCell("Payment Method:", false))
        detailsTable.addCell(createDetailCell(paymentMethod, true))
        
        document.add(detailsTable)
    }
    
    private fun createDetailCell(text: String, isValue: Boolean): Cell {
        val paragraph = Paragraph(text)
            .setFontSize(12f)
            .setFontColor(if (isValue) ColorConstants.BLACK else grayColor)
        
        if (isValue) {
            paragraph.setBold()
        }
        
        return Cell()
            .add(paragraph)
            .setBorder(null)
            .setPadding(5f)
    }
    
    private fun addItemsTable(document: Document, orderItems: List<OrderItem>) {
        val sectionTitle = Paragraph("ITEMS PURCHASED")
            .setFontSize(14f)
            .setBold()
            .setFontColor(grayColor)
            .setMarginTop(10f)
            .setMarginBottom(10f)
        document.add(sectionTitle)
        
        val itemsTable = Table(UnitValue.createPercentArray(floatArrayOf(50f, 15f, 15f, 20f)))
            .setWidth(UnitValue.createPercentValue(100f))
            .setMarginBottom(20f)
        
        // Header row
        itemsTable.addHeaderCell(createTableHeaderCell("Item"))
        itemsTable.addHeaderCell(createTableHeaderCell("Qty"))
        itemsTable.addHeaderCell(createTableHeaderCell("Price"))
        itemsTable.addHeaderCell(createTableHeaderCell("Total"))
        
        // Item rows
        orderItems.forEach { item ->
            itemsTable.addCell(createTableCell(item.title, TextAlignment.LEFT))
            itemsTable.addCell(createTableCell(item.quantity.toString(), TextAlignment.CENTER))
            itemsTable.addCell(createTableCell("₹${String.format("%.2f", item.price)}", TextAlignment.RIGHT))
            itemsTable.addCell(createTableCell("₹${String.format("%.2f", item.price * item.quantity)}", TextAlignment.RIGHT))
        }
        
        document.add(itemsTable)
    }
    
    private fun createTableHeaderCell(text: String): Cell {
        return Cell()
            .add(Paragraph(text).setFontSize(12f).setBold())
            .setBackgroundColor(lightGrayColor)
            .setPadding(8f)
            .setBorder(SolidBorder(ColorConstants.LIGHT_GRAY, 1f))
    }
    
    private fun createTableCell(text: String, alignment: TextAlignment): Cell {
        return Cell()
            .add(Paragraph(text).setFontSize(11f).setTextAlignment(alignment))
            .setPadding(8f)
            .setBorder(SolidBorder(ColorConstants.LIGHT_GRAY, 1f))
    }
    
    private fun addPriceSummary(document: Document, subtotal: Double, discount: Double, deliveryCharges: Double, total: Double) {
        val sectionTitle = Paragraph("PRICE SUMMARY")
            .setFontSize(14f)
            .setBold()
            .setFontColor(grayColor)
            .setMarginTop(10f)
            .setMarginBottom(10f)
        document.add(sectionTitle)
        
        val summaryTable = Table(UnitValue.createPercentArray(floatArrayOf(70f, 30f)))
            .setWidth(UnitValue.createPercentValue(100f))
            .setMarginBottom(20f)
        
        summaryTable.addCell(createSummaryCell("Subtotal", false))
        summaryTable.addCell(createSummaryCell("₹${String.format("%.2f", subtotal)}", false))
        
        if (discount > 0) {
            summaryTable.addCell(createSummaryCell("Discount", false))
            summaryTable.addCell(createSummaryCell("-₹${String.format("%.2f", discount)}", false, DeviceRgb(76, 175, 80)))
        }
        
        summaryTable.addCell(createSummaryCell("Delivery Charges", false))
        summaryTable.addCell(createSummaryCell(
            if (deliveryCharges == 0.0) "FREE" else "₹${String.format("%.2f", deliveryCharges)}",
            false,
            if (deliveryCharges == 0.0) DeviceRgb(76, 175, 80) else ColorConstants.BLACK
        ))
        
        // Total row
        summaryTable.addCell(createSummaryCell("Total Amount", true))
        summaryTable.addCell(createSummaryCell("₹${String.format("%.2f", total)}", true, primaryColor))
        
        document.add(summaryTable)
    }
    
private fun createSummaryCell(text: String, isBold: Boolean, color: Color = ColorConstants.BLACK): Cell {
        val paragraph = Paragraph(text)
            .setFontSize(if (isBold) 16f else 12f)
            .setFontColor(color)
        
        if (isBold) {
            paragraph.setBold()
        }
        
        return Cell()
            .add(paragraph)
            .setBorder(null)
            .setPadding(5f)
            .setTextAlignment(if (text.startsWith("₹") || text == "FREE") TextAlignment.RIGHT else TextAlignment.LEFT)
    }
    
    private fun addFooter(document: Document) {
        val footer = Paragraph("Thank you for shopping with ShivShambhu!")
            .setFontSize(12f)
            .setFontColor(grayColor)
            .setTextAlignment(TextAlignment.CENTER)
            .setMarginTop(30f)
        
        document.add(footer)
    }
}
