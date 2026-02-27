package com.rohan.expensetracker.sync

import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.FileContent
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import com.google.api.services.drive.model.File
import com.rohan.expensetracker.data.local.AppDatabase
import com.rohan.expensetracker.data.preferences.UserPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.FileOutputStream
import java.io.FileInputStream
import java.util.*
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton

sealed class SyncResult {
    data class Success(val message: String) : SyncResult()
    data class Error(val message: String) : SyncResult()
    object NotSignedIn : SyncResult()
    object InProgress : SyncResult()
}

data class SyncStatus(
    val isSignedIn: Boolean = false,
    val userEmail: String? = null,
    val lastBackupTime: Long? = null,
    val lastRestoreTime: Long? = null,
    val isSyncing: Boolean = false
)

@Singleton
class CloudSyncManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userPreferences: UserPreferences,
    private val database: AppDatabase
) {
    
    companion object {
        private const val BACKUP_FOLDER_NAME = "ExpenseTrackerBackup"
        private const val BACKUP_ZIP_NAME = "expense_tracker_backup.zip"
        private const val DATABASE_BACKUP_NAME = "expense_tracker_backup.db"
        private const val PREFS_BACKUP_NAME = "user_preferences.preferences_pb"
        private const val MIME_TYPE_FOLDER = "application/vnd.google-apps.folder"
        private const val MIME_TYPE_ZIP = "application/zip"
        // Keep legacy DB mime type for backward compatibility
        private const val MIME_TYPE_DB = "application/octet-stream"
    }
    
    private var driveService: Drive? = null
    
    fun getSignInClient(): GoogleSignInClient {
        val signInOptions = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(Scope(DriveScopes.DRIVE_FILE))
            .build()
        
        return GoogleSignIn.getClient(context, signInOptions)
    }
    
    fun getSignInIntent(): Intent {
        return getSignInClient().signInIntent
    }
    
    fun isSignedIn(): Boolean {
        val account = GoogleSignIn.getLastSignedInAccount(context)
        return account != null && GoogleSignIn.hasPermissions(account, Scope(DriveScopes.DRIVE_FILE))
    }
    
    fun getSignedInAccount(): GoogleSignInAccount? {
        return GoogleSignIn.getLastSignedInAccount(context)
    }
    
    fun signOut(onComplete: () -> Unit) {
        getSignInClient().signOut().addOnCompleteListener {
            driveService = null
            onComplete()
        }
    }
    
    private fun initDriveService(account: GoogleSignInAccount): Drive {
        val credential = GoogleAccountCredential.usingOAuth2(
            context, listOf(DriveScopes.DRIVE_FILE)
        )
        credential.selectedAccount = account.account
        
        return Drive.Builder(
            NetHttpTransport(),
            GsonFactory.getDefaultInstance(),
            credential
        )
            .setApplicationName("ExpenseTracker")
            .build()
    }
    
    /**
     * Creates a ZIP archive containing the database file and the DataStore preferences file.
     */
    private fun createBackupZip(): java.io.File {
        val zipFile = java.io.File(context.cacheDir, BACKUP_ZIP_NAME)
        val dbPath = context.getDatabasePath(AppDatabase.DATABASE_NAME)
        val prefsDir = java.io.File(context.filesDir, "datastore")
        
        ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
            // Add database file
            if (dbPath.exists()) {
                zos.putNextEntry(ZipEntry(DATABASE_BACKUP_NAME))
                FileInputStream(dbPath).use { it.copyTo(zos) }
                zos.closeEntry()
            }
            
            // Add DataStore preferences file(s)
            if (prefsDir.exists()) {
                prefsDir.listFiles()?.forEach { prefsFile ->
                    zos.putNextEntry(ZipEntry("datastore/${prefsFile.name}"))
                    FileInputStream(prefsFile).use { it.copyTo(zos) }
                    zos.closeEntry()
                }
            }
        }
        
        return zipFile
    }
    
    /**
     * Extracts a backup ZIP archive, restoring both the database and preferences files.
     */
    private fun extractBackupZip(zipFile: java.io.File) {
        val dbPath = context.getDatabasePath(AppDatabase.DATABASE_NAME)
        val prefsDir = java.io.File(context.filesDir, "datastore")
        
        ZipInputStream(FileInputStream(zipFile)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                when {
                    entry.name == DATABASE_BACKUP_NAME -> {
                        // Restore database
                        FileOutputStream(dbPath).use { zis.copyTo(it) }
                    }
                    entry.name.startsWith("datastore/") -> {
                        // Restore preferences
                        prefsDir.mkdirs()
                        val prefsFile = java.io.File(prefsDir, entry.name.removePrefix("datastore/"))
                        FileOutputStream(prefsFile).use { zis.copyTo(it) }
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
    }
    
    suspend fun backupToCloud(): SyncResult = withContext(Dispatchers.IO) {
        try {
            val account = getSignedInAccount() ?: return@withContext SyncResult.NotSignedIn
            
            driveService = initDriveService(account)
            val drive = driveService ?: return@withContext SyncResult.Error("Drive service not initialized")
            
            // Get or create backup folder
            val folderId = getOrCreateBackupFolder(drive)
            
            // Create ZIP with database + preferences
            val zipFile = createBackupZip()
            
            // Delete existing backup files (both legacy DB and new ZIP)
            deleteExistingBackup(drive, folderId)
            
            // Upload new ZIP backup
            val fileMetadata = File().apply {
                name = BACKUP_ZIP_NAME
                parents = listOf(folderId)
            }
            
            val mediaContent = FileContent(MIME_TYPE_ZIP, zipFile)
            drive.files().create(fileMetadata, mediaContent)
                .setFields("id")
                .execute()
            
            // Cleanup temp file
            zipFile.delete()
            
            // Update last backup time
            userPreferences.setLastBackupTime(System.currentTimeMillis())
            
            SyncResult.Success("Backup completed successfully!")
            
        } catch (e: Exception) {
            e.printStackTrace()
            SyncResult.Error("Backup failed: ${e.message}")
        }
    }
    
    suspend fun restoreFromCloud(): SyncResult = withContext(Dispatchers.IO) {
        try {
            val account = getSignedInAccount() ?: return@withContext SyncResult.NotSignedIn
            
            driveService = initDriveService(account)
            val drive = driveService ?: return@withContext SyncResult.Error("Drive service not initialized")
            
            // Find backup folder
            val folderId = findBackupFolder(drive)
                ?: return@withContext SyncResult.Error("No backup folder found")
            
            // Try to find ZIP backup first, fall back to legacy DB backup
            val zipBackup = findBackupFile(drive, folderId, BACKUP_ZIP_NAME)
            val legacyBackup = if (zipBackup == null) findBackupFile(drive, folderId, DATABASE_BACKUP_NAME) else null
            
            val backupFile = zipBackup ?: legacyBackup
                ?: return@withContext SyncResult.Error("No backup file found")
            
            val isZipBackup = backupFile.name == BACKUP_ZIP_NAME
            
            // Download to temp file
            val tempFile = java.io.File(context.cacheDir, if (isZipBackup) "temp_restore.zip" else "temp_restore.db")
            
            FileOutputStream(tempFile).use { outputStream ->
                drive.files().get(backupFile.id).executeMediaAndDownloadTo(outputStream)
            }
            
            // Close the Hilt-held database connection before overwriting the file
            database.close()
            
            if (isZipBackup) {
                // Extract ZIP (restores both DB and preferences)
                extractBackupZip(tempFile)
            } else {
                // Legacy restore: DB file only
                val dbPath = context.getDatabasePath(AppDatabase.DATABASE_NAME)
                tempFile.copyTo(dbPath, overwrite = true)
            }
            
            tempFile.delete()
            
            SyncResult.Success("Restore completed! Please restart the app.")
            
        } catch (e: Exception) {
            e.printStackTrace()
            SyncResult.Error("Restore failed: ${e.message}")
        }
    }
    
    private fun getOrCreateBackupFolder(drive: Drive): String {
        val existingFolder = findBackupFolder(drive)
        if (existingFolder != null) return existingFolder
        
        val folderMetadata = File().apply {
            name = BACKUP_FOLDER_NAME
            mimeType = MIME_TYPE_FOLDER
        }
        
        val folder = drive.files().create(folderMetadata)
            .setFields("id")
            .execute()
        
        return folder.id
    }
    
    private fun findBackupFolder(drive: Drive): String? {
        val result = drive.files().list()
            .setQ("name = '$BACKUP_FOLDER_NAME' and mimeType = '$MIME_TYPE_FOLDER' and trashed = false")
            .setSpaces("drive")
            .setFields("files(id)")
            .execute()
        
        return result.files.firstOrNull()?.id
    }
    
    private fun findBackupFile(drive: Drive, folderId: String, fileName: String = BACKUP_ZIP_NAME): File? {
        val result = drive.files().list()
            .setQ("name = '$fileName' and '$folderId' in parents and trashed = false")
            .setSpaces("drive")
            .setFields("files(id, name, modifiedTime)")
            .execute()
        
        return result.files.firstOrNull()
    }
    
    private fun deleteExistingBackup(drive: Drive, folderId: String) {
        // Delete ZIP backup if exists
        findBackupFile(drive, folderId, BACKUP_ZIP_NAME)?.let {
            drive.files().delete(it.id).execute()
        }
        // Also delete legacy DB backup if exists
        findBackupFile(drive, folderId, DATABASE_BACKUP_NAME)?.let {
            drive.files().delete(it.id).execute()
        }
    }
    
    suspend fun getBackupInfo(): Pair<Long?, String?> = withContext(Dispatchers.IO) {
        try {
            val account = getSignedInAccount() ?: return@withContext Pair(null, null)
            
            driveService = initDriveService(account)
            val drive = driveService ?: return@withContext Pair(null, null)
            
            val folderId = findBackupFolder(drive) ?: return@withContext Pair(null, null)
            
            // Try ZIP first, then legacy
            val backupFile = findBackupFile(drive, folderId, BACKUP_ZIP_NAME)
                ?: findBackupFile(drive, folderId, DATABASE_BACKUP_NAME)
                ?: return@withContext Pair(null, null)
            
            val modifiedTime = backupFile.modifiedTime?.value
            Pair(modifiedTime, backupFile.name)
            
        } catch (e: Exception) {
            Pair(null, null)
        }
    }
}
