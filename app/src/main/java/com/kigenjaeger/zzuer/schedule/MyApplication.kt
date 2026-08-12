package com.kigenjaeger.zzuer.schedule

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.kigenjaeger.zzuer.schedule.data.sync.SyncManager
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import javax.inject.Inject

@HiltAndroidApp
class MyApplication : Application(), Configuration.Provider {
    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var syncManager: SyncManager

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()

        // 清理临时文件
        clearShareTempFiles()

        //启动同步管理器（由 Hilt 注入后直接使用）
        syncManager.startAllSynchronizers()

        // 初始化离线仓库
        CoroutineScope(Dispatchers.IO).launch {
            initOfflineRepo()
        }
    }

    private suspend fun initOfflineRepo() = withContext(Dispatchers.IO) {
        val repoDir = File(filesDir, "repo")
        try {
            val hasExistingRepo = repoDir.exists() && !repoDir.list().isNullOrEmpty()
            if (!hasExistingRepo) {
                repoDir.mkdirs()
                copyAssets("offline_repo", repoDir)
            } else {
                copyAssetIfMissing(
                    "offline_repo/schools/resources/ZZU/zzu-course-table.js",
                    File(repoDir, "schools/resources/ZZU/zzu-course-table.js")
                )
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun copyAssetIfMissing(assetPath: String, destination: File) {
        if (destination.exists()) return
        destination.parentFile?.mkdirs()
        assets.open(assetPath).use { input ->
            FileOutputStream(destination).use { output -> input.copyTo(output) }
        }
    }

    private fun copyAssets(assetPath: String, destDir: File) {
        val assetList = assets.list(assetPath) ?: return
        for (item in assetList) {
            val srcItemPath = "$assetPath/$item"
            val destItem = File(destDir, item)
            try {
                assets.open(srcItemPath).use { input ->
                    FileOutputStream(destItem).use { output -> input.copyTo(output) }
                }
            } catch (e: IOException) {
                destItem.mkdirs()
                copyAssets(srcItemPath, destItem)
            }
        }
    }

    private fun clearShareTempFiles() {
        val shareTempDir = File(cacheDir, "share_temp")
        if (shareTempDir.exists() && shareTempDir.isDirectory) {
            shareTempDir.listFiles()?.forEach { it.delete() }
        }
    }
}
