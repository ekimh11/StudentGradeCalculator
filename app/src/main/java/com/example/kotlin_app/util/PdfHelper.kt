package com.example.kotlin_app.util

import android.content.Context
import android.net.Uri
import com.example.kotlin_app.model.Student
import com.itextpdf.io.font.constants.StandardFonts
import com.itextpdf.kernel.font.PdfFontFactory
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.UnitValue

object PdfHelper {
    fun generatePdf(context: Context, uri: Uri, students: List<Student>) {
        val outputStream = context.contentResolver.openOutputStream(uri)
        outputStream?.use { stream ->
            val writer = PdfWriter(stream)
            val pdf = PdfDocument(writer)
            val document = Document(pdf)

            // Create a bold font for the header
            val boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD)

            document.add(Paragraph("Smart Grade Calculator - Final Report")
                .setFont(boldFont)
                .setFontSize(18f))
            
            document.add(Paragraph("Generated on: ${java.util.Date()}"))
            document.add(Paragraph("\n"))

            val table = Table(UnitValue.createPointArray(floatArrayOf(100f, 80f, 50f, 50f, 50f, 60f, 50f)))
            table.width = UnitValue.createPercentValue(100f)

            table.addHeaderCell(Paragraph("Name").setFont(boldFont))
            table.addHeaderCell(Paragraph("Matricule").setFont(boldFont))
            table.addHeaderCell(Paragraph("CA").setFont(boldFont))
            table.addHeaderCell(Paragraph("Attendance").setFont(boldFont))
            table.addHeaderCell(Paragraph("Final").setFont(boldFont))
            table.addHeaderCell(Paragraph("Total").setFont(boldFont))
            table.addHeaderCell(Paragraph("Grade").setFont(boldFont))

            for (student in students) {
                table.addCell(student.name)
                table.addCell(student.matricule)
                table.addCell(student.caScore.toString())
                table.addCell(student.attendanceScore.toString())
                table.addCell(student.finalExamScore.toString())
                table.addCell(student.totalScore.toString())
                table.addCell(student.grade)
            }

            document.add(table)
            document.close()
        }
    }
}
