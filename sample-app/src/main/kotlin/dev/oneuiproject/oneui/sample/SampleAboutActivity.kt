package dev.oneuiproject.oneui.sample

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import dev.oneuiproject.oneui.layout.AppInfoLayout
import dev.oneuiproject.oneui.layout.AppInfoLayout.Status
import dev.oneuiproject.oneui.widget.SemToast

class SampleAboutActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        val appInfoLayout = findViewById<AppInfoLayout>(R.id.appInfoLayout).apply {
            addOptionalText("One UI 9.5 Design · ${BuildConfig.ONEUI_DESIGN_VERSION}")
            setNavigationButtonOnClickListener { finish() }
            setMainButtonClickListener {
                SemToast.makeText(this@SampleAboutActivity, "Update status: $updateStatus", SemToast.LENGTH_SHORT).show()
            }
        }

        findViewById<AppCompatButton>(R.id.btn_cycle_status).setOnClickListener {
            appInfoLayout.updateStatus = when (appInfoLayout.updateStatus) {
                is Status.Failed -> Status.Loading
                Status.Loading -> Status.UnstableConnection
                Status.UnstableConnection -> Status.NoConnection
                Status.NoConnection -> Status.NoUpdate
                Status.NoUpdate -> Status.NotUpdatable
                Status.NotUpdatable -> Status.UpdateAvailable
                Status.UpdateAvailable -> Status.UpdateDownloaded
                Status.UpdateDownloaded -> Status.Unset
                Status.Unset -> Status.Failed("Check failed")
            }
        }
    }
}
