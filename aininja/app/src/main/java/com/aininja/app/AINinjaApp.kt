package com.aininja.app

import android.app.Application
import android.util.Log
import com.aininja.app.data.repository.DocumentRepository
import com.aininja.app.data.repository.ProgressRepository
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader

class AINinjaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ProgressRepository.init(this)
        DocumentRepository.init(this)
        PDFBoxResourceLoader.init(this)
    }
}
