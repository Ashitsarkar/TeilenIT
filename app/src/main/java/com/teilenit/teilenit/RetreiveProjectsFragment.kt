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
import java.io.File
import java.util.Locale

class RetrieveProjectsFragment : Fragment() {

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

        firestore = FirebaseFirestore.getInstance()

        filesListView = rootView.findViewById(R.id.filesListView)

        val contentList: MutableList<String> = ArrayList()
        filesAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, contentList)
        filesListView.adapter = filesAdapter

        contentMap.clear()

        retrieveContentFolders()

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

        return rootView
    }

    private fun retrieveContentFolders() {
        firestore.collection("upload_files")
            .whereEqualTo("topic", "Projects")
            .get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    filesAdapter.clear()
                    contentMap.clear()

                    for (document in task.result!!) {
                        val content = document.getString("content")
                        val fileName = document.getString("fileName")

                        content?.let { contentValue ->
                            if (!contentMap.containsKey(contentValue)) {
                                contentMap[contentValue] = ArrayList()
                                filesAdapter.add(contentValue)
                            }

                            val files = contentMap[contentValue]
                            fileName?.let { file ->
                                files?.add(file)
                            }
                        }
                    }
                    updateInnerConstraintLayout("Projects", "ic_projects")
                    filesAdapter.notifyDataSetChanged()
                } else {
                    Toast.makeText(requireContext(), "Failed to retrieve content folders", Toast.LENGTH_SHORT).show()
                }
            }
    }



    private fun displayFilesForContent(selectedContent: String) {
        val files = contentMap[selectedContent]
        if (!files.isNullOrEmpty()) {
            filesAdapter.clear()
            filesAdapter.addAll(files)
            filesAdapter.notifyDataSetChanged()
            updateInnerConstraintLayout(selectedContent, getIconForContent(selectedContent))
        } else {
            Toast.makeText(requireContext(), "No files found for the selected content", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getIconForContent(content: String): String {
        return content.lowercase(Locale.ROOT)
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
                    Toast.makeText(requireContext(), "Failed to retrieve file information", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun initiateDownload(downloadUrl: String?, fileName: String) {
        if (!downloadUrl.isNullOrBlank() && !fileName.isNullOrBlank()) {
            val externalFilesDir = requireContext().getExternalFilesDir(null)

            if (externalFilesDir != null) {
                val downloadDirectory = File(externalFilesDir, "Downloads/com.example.teilenit/")
                if (!downloadDirectory.exists()) {
                    downloadDirectory.mkdirs()
                }

                val destinationFile = File(downloadDirectory, fileName)

                val request = DownloadManager.Request(Uri.parse(downloadUrl))
                request.setTitle(fileName)
                request.setDescription("Downloading file")
                request.setDestinationUri(Uri.fromFile(destinationFile))
                request.allowScanningByMediaScanner()
                request.setMimeType("*/*")

                val downloadManager =
                    requireContext().getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                val downloadId = downloadManager.enqueue(request)

                Toast.makeText(requireContext(), "Downloading file: $fileName", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "External storage not available", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(requireContext(), "Invalid download information", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateInnerConstraintLayout(topic: String, iconDrawableName: String) {
        val rootView = view
        if (rootView != null) {
            val innerConstraintLayout = rootView.findViewById<ConstraintLayout>(R.id.filesLayout)
            val filesText = rootView.findViewById<TextView>(R.id.filesText)
            val filesIcon = rootView.findViewById<ImageView>(R.id.filesIcon)

            filesText.text = topic

            val iconResourceId = resources.getIdentifier(iconDrawableName, "drawable", requireContext().packageName)

            if (iconResourceId != 0) {
                filesIcon.setImageResource(iconResourceId)
            } else {
                Log.e("UpdateInnerConstraint", "Drawable resource not found: $iconDrawableName")
            }
        }
    }
}
