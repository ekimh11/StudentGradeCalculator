package com.example.kotlin_app.util

import android.content.Context
import android.net.Uri
import com.example.kotlin_app.model.Student
import org.apache.poi.ss.usermodel.WorkbookFactory
import java.io.InputStream

object ExcelHelper {
    fun readExcelFile(context: Context, uri: Uri): List<Student> {
        val students = mutableListOf<Student>()
        val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
        
        inputStream?.use { stream ->
            val workbook = WorkbookFactory.create(stream)
            val sheet = workbook.getSheetAt(0)
            
            // Skip header row
            for (i in 1..sheet.lastRowNum) {
                val row = sheet.getRow(i) ?: continue
                
                try {
                    val name = row.getCell(0).stringCellValue
                    val matricule = try {
                        row.getCell(1).stringCellValue
                    } catch (e: Exception) {
                        row.getCell(1).numericCellValue.toLong().toString()
                    }
                    val ca = row.getCell(2).numericCellValue
                    val attendance = row.getCell(3).numericCellValue
                    val finalExam = row.getCell(4).numericCellValue
                    
                    students.add(Student(name, matricule, ca, attendance, finalExam))
                } catch (e: Exception) {
                    e.printStackTrace()
                    // Skip invalid rows
                }
            }
            workbook.close()
        }
        return students
    }
}
