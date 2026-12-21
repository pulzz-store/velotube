package com.velotube.app

import android.app.Application
import com.velotube.app.data.OkHttpDownloader
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.localization.ContentCountry
import org.schabi.newpipe.extractor.localization.Localization

class VeloTubeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Inisialisasi NewPipeExtractor dengan region Indonesia
        NewPipe.init(
            OkHttpDownloader.getInstance(),
            Localization("id", "ID"),
            ContentCountry("ID")
        )
    }
}
