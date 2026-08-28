package com.teilenit.teilenit

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import java.io.File

class RetrieveNotesFragment : Fragment() {

    private lateinit var filesListView: ListView
    private lateinit var filesAdapter: ArrayAdapter<String>
    private lateinit var firestore: FirebaseFirestore
    private val contentMap: MutableMap<String, MutableList<String>> = HashMap()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = inflater.inflate(R.layout.fragment_retrieve_files, container, false)

        initViews(rootView)
        initFirebase()

        contentMap.clear()
        retrieveContentFolders()

        return rootView
    }

    private fun initViews(rootView: View) {
        filesListView = rootView.findViewById(R.id.filesListView)
        val contentList: MutableList<String> = ArrayList()
        filesAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, contentList)
        filesListView.adapter = filesAdapter
        filesListView.setOnItemClickListener { _, _, position, _ ->
            val selectedItem = filesAdapter.getItem(position)
            selectedItem?.let {
                if (contentMap.containsKey(it)) {
                    displayFilesForContent(it)
                } else {
                    downloadFile(it)
                }
            }
        }
    }

    private fun initFirebase() {
        firestore = FirebaseFirestore.getInstance()
    }

    private fun retrieveContentFolders() {
        firestore.collection("upload_files")
            .whereEqualTo("topic", "Notes")
            .get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    handleContentFolderRetrieval(task.result)
                } else {
                    handleContentFolderRetrievalFailure()
                }
            }
    }

    private fun handleContentFolderRetrieval(result: QuerySnapshot?) {
        result?.let {
            filesAdapter.clear()
            contentMap.clear()

            for (document in it) {
                val content = document.getString("content")
                val fileName = document.getString("fileName")

                content?.let { contentValue ->
                    contentMap.getOrPut(contentValue) { ArrayList() }
                    filesAdapter.add(contentValue)

                    fileName?.let { file ->
                        contentMap[contentValue]?.add(file)
                    }
                }
            }
            updateInnerConstraintLayout("Notes", "ic_notes")
            filesAdapter.notifyDataSetChanged()
        }
    }

    private fun handleContentFolderRetrievalFailure() {
        Toast.makeText(requireContext(), "Failed to retrieve content folders", Toast.LENGTH_SHORT).show()
    }

    private fun displayFilesForContent(selectedContent: String) {
        contentMap[selectedContent]?.let { files ->
            if (files.isNotEmpty()) {
                filesAdapter.clear()
                filesAdapter.addAll(files)
                filesAdapter.notifyDataSetChanged()

                updateInnerConstraintLayout(selectedContent, getIconForContent(selectedContent))
            } else {
                handleNoFilesFound()
            }
        } ?: handleNoFilesFound()
    }

    private fun handleNoFilesFound() {
        Toast.makeText(requireContext(), "No files found for the selected content", Toast.LENGTH_SHORT).show()
    }

    private fun getIconForContent(content: String): String {
        return content.lowercase()
    }

    private fun downloadFile(fileName: String) {
        firestore.collection("upload_files")
            .whereEqualTo("fileName", fileName)
            .get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful && !task.result!!.isEmpty) {
                    val downloadUrl = task.result!!.documents[0].getString("downloadUrl")
                    initiateDownload(downloadUrl, fileName)
                } else {
                    handleFileDownloadFailure()
                }
            }
    }

    private fun initiateDownload(downloadUrl: String?, fileName: String) {
        if (!downloadUrl.isNullOrBlank() && !fileName.isNullOrBlank()) {
            val internalFilesDir = requireContext().getExternalFilesDir(null)
            internalFilesDir?.let { dir ->
                val downloadDirectory = File(dir, "Downloads/com.example.teilenit/")
                downloadDirectory.mkdirs()

                val destinationFile = File(downloadDirectory, fileName)

                val request = DownloadManager.Request(Uri.parse(downloadUrl))
                request.setTitle(fileName)
                request.setDescription("Downloading file")
                request.setDestinationUri(Uri.fromFile(destinationFile))
                request.allowScanningByMediaScanner()
                request.setMimeType("*/*")

                val downloadManager = requireContext().getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                downloadManager.enqueue(request)

                Toast.makeText(requireContext(), "Downloading file: $fileName", Toast.LENGTH_SHORT).show()
            } ?: handleInternalStorageUnavailable()
        } else {
            handleInvalidDownloadInformation()
        }
    }

    private fun handleFileDownloadFailure() {
        Toast.makeText(requireContext(), "Failed to retrieve file information", Toast.LENGTH_SHORT).show()
    }

    private fun handleInternalStorageUnavailable() {
        Toast.makeText(requireContext(), "Internal storage not available", Toast.LENGTH_SHORT).show()
    }

    private fun handleInvalidDownloadInformation() {
        Toast.makeText(requireContext(), "Invalid download information", Toast.LENGTH_SHORT).show()
    }

    private fun updateInnerConstraintLayout(topic: String, iconDrawableName: String) {
        val rootView = view
        rootView?.let {
            val innerConstraintLayout = it.findViewById<ConstraintLayout>(R.id.filesLayout)
            val filesText = it.findViewById<TextView>(R.id.filesText)
            val filesIcon = it.findViewById<ImageView>(R.id.filesIcon)

            filesText.text = topic

            val iconResourceId = resources.getIdentifier(iconDrawableName, "drawable", requireContext().packageName)
            if (iconResourceId != 0) {
                filesIcon.setImageResource(iconResourceId)
            } else {
                handleDrawableResourceNotFound(iconDrawableName)
            }
        }
    }

    private fun handleDrawableResourceNotFound(iconDrawableName: String) {
        Log.e("UpdateInnerConstraint", "Drawable resource not found: $iconDrawableName")
        // Handle the error (e.g., show a toast message)
    }
}
