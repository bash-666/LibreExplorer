/*
 * Copyright (C) 2014-2026 Arpit Khurana <arpitkh96@gmail.com>, Vishal Nehra <vishalmeham2@gmail.com>,
 * Emmanuel Messulam<emmanuelbendavid@gmail.com>, Raymond Lai <airwave209gt at gmail.com> and Contributors.
 *
 * This file is part of Amaze File Manager.
 *
 * Amaze File Manager is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.amaze.filemanager.adapters.glide.remoteicon

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import com.amaze.filemanager.fileoperations.filesystem.OpenMode
import com.amaze.filemanager.filesystem.HybridFile
import com.amaze.filemanager.utils.OTGUtil
import com.bumptech.glide.Priority
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.data.DataFetcher
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStream

/**
 * Fetches thumbnails for files on remote filesystems (SMB/SFTP) and OTG, where Glide cannot load
 * the path directly.
 */
class RemoteIconDataFetcher(
    private val context: Context,
    private val path: String,
    private val width: Int,
    private val height: Int,
) : DataFetcher<Bitmap> {
    companion object {
        private val TAG = RemoteIconDataFetcher::class.java.simpleName
    }

    private var inputStream: InputStream? = null

    override fun loadData(
        priority: Priority,
        callback: DataFetcher.DataCallback<in Bitmap?>,
    ) {
        inputStream = getThumbnailInputStream(context, path)
        val options =
            BitmapFactory.Options().also {
                it.outWidth = width
                it.outHeight = height
            }
        val drawable = BitmapFactory.decodeStream(inputStream, null, options)
        callback.onDataReady(drawable)
    }

    override fun cleanup() {
        try {
            inputStream?.close()
        } catch (e: IOException) {
            Log.e(TAG, "Error cleaning up remote icon fetch", e)
        }
    }

    override fun cancel() = Unit

    override fun getDataClass(): Class<Bitmap> = Bitmap::class.java

    override fun getDataSource(): DataSource = DataSource.REMOTE

    private fun getThumbnailInputStream(
        context: Context,
        path: String,
    ): InputStream? {
        val hybridFile = HybridFile(OpenMode.UNKNOWN, path)
        hybridFile.generateMode(context)

        return when (hybridFile.mode) {
            OpenMode.SFTP -> hybridFile.getInputStream(context)
            // Until we find a way to properly handle threading issues with thread unsafe
            // FTPClient, we refrain from loading any files via FTP as file thumbnail.
            OpenMode.FTP -> null
            OpenMode.SMB ->
                try {
                    hybridFile.smbFile?.inputStream
                } catch (e: IOException) {
                    Log.w(TAG, "failed to get inputstream for smb file for thumbnail", e)
                    null
                }
            OpenMode.OTG ->
                try {
                    val documentSourceFile = OTGUtil.getDocumentFile(hybridFile.path, context, false)
                    documentSourceFile?.let { context.contentResolver.openInputStream(it.uri) }
                } catch (e: FileNotFoundException) {
                    Log.w(TAG, "failed to get inputstream for otg for thumbnail", e)
                    null
                }
            else ->
                try {
                    FileInputStream(hybridFile.path)
                } catch (e: FileNotFoundException) {
                    Log.w(TAG, "failed to get inputstream for thumbnail", e)
                    null
                }
        }
    }
}
