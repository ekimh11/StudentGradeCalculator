package com.example.kotlin_app.util

import android.content.Context
import android.net.Uri
import com.example.kotlin_app.model.Student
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

            document.add(Paragraph("Smart Grade Calculator - Final Report").setBold().setFontSize(18f))
            document.add(Paragraph("Generated on: ${java.util.Date()}"))
            document.add(Paragraph("\n"))

            val table = Table(UnitValue.createPointArray(floatArrayOf(100f, 80f, 50f, 50f, 50f, 60f, 50f)))
            table.width = UnitValue.createPercentValue(100f)

            table.addHeaderCell("Name")
            table.addHeaderCell("Matricule")
            table.addHeaderCell("CA")
            table.addHeaderCell("Attendance")
            table.addHeaderCell("Final")
            table.addHeaderCell("Total")
            table.addHeaderCell("Grade")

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
