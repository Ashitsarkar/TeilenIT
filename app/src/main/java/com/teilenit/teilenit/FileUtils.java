package com.teilenit.teilenit;

import android.content.Context;
import android.webkit.MimeTypeMap;
import android.widget.Toast;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

public class FileUtils {

    public String readFileContent(File file) {
        StringBuilder content = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                content.append(line).append("\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
            showToast("Error reading the file");
        }
        return content.toString();
    }

    public String getMimeType(String filePath) {
        String extension = MimeTypeMap.getFileExtensionFromUrl(filePath);

        // Check for non-editable file types (PDF, MOBI, EPUB, etc.)
        if (isNonEditableFile(extension)) {
            return getNonEditableFileMimeType(extension);
        } else {
            // Check for editable document types (DOCX, PPTX, XLSX, etc.)
            return getEditableFileMimeType(extension);
        }
    }

    private static boolean isNonEditableFile(String extension) {
        // Add more non-editable file extensions as needed
        return  extension.equalsIgnoreCase("pdf") || extension.equalsIgnoreCase("mobi") || extension.equalsIgnoreCase("epub") || extension.equalsIgnoreCase("djvu") ||
                extension.equalsIgnoreCase("fb2") || extension.equalsIgnoreCase("azw") || extension.equalsIgnoreCase("azw3") || extension.equalsIgnoreCase("lit") ||
                extension.equalsIgnoreCase("pdb") || extension.equalsIgnoreCase("prc") || extension.equalsIgnoreCase("oxps") || extension.equalsIgnoreCase("cbz") ||
                extension.equalsIgnoreCase("cbr") || extension.equalsIgnoreCase("cb7") || extension.equalsIgnoreCase("chm") ||  extension.equalsIgnoreCase("xps") ||
                extension.equalsIgnoreCase("xml") || extension.equalsIgnoreCase("rtf") || extension.equalsIgnoreCase("ps") ||   extension.equalsIgnoreCase("dvi") ||
                extension.equalsIgnoreCase("csv") || extension.equalsIgnoreCase("ics") || extension.equalsIgnoreCase("md") || extension.equalsIgnoreCase("json") ||
                extension.equalsIgnoreCase("odt") || extension.equalsIgnoreCase("ott") || extension.equalsIgnoreCase("ods") || extension.equalsIgnoreCase("ots");
    }
    private static String getNonEditableFileMimeType(String extension) {
        // Map non-editable file extensions to MIME types
        switch (extension.toLowerCase()) {
            case "pdf":
                return "application/pdf";
            case "mobi":
            case "pdb":
            case "prc":
                return "application/x-mobipocket-ebook";
            case "epub":
                return "application/epub+zip";
            case "djvu":
                return "image/vnd.djvu";
            case "fb2":
                return "application/x-fictionbook+xml";
            case "azw":
            case "azw3":
                return "application/vnd.amazon.ebook";
            case "lit":
                return "application/x-ms-reader";
            case "oxps":
                return "application/oxps";
            case "cbz":
            case "cbr":
            case "cb7":
                return "application/x-cbr";
            case "chm":
                return "application/vnd.ms-htmlhelp";
            case "xps":
                return "application/vnd.ms-xpsdocument";
            case "rtf":
                return "application/rtf";
            case "dvi":
                return "application/x-dvi";
            // Add more non-editable file extensions as needed
            default:
                return "application/octet-stream"; // Default MIME type for unknown extensions
        }
    }

    private static String getEditableFileMimeType(String extension) {
        // Map editable document extensions to MIME types
        switch (extension.toLowerCase()) {
            case "docx":
                return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case "pptx":
                return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
            case "xlsx":
                return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case "odt":
                return "application/vnd.oasis.opendocument.text";
            case "odp":
                return "application/vnd.oasis.opendocument.presentation";
            case "ods":
                return "application/vnd.oasis.opendocument.spreadsheet";
            case "ott":
                return "application/vnd.oasis.opendocument.text-template";
            case "ots":
                return "application/vnd.oasis.opendocument.spreadsheet-template";
            case "rtf":
                return "application/rtf";
            case "tex":
                return "application/x-tex";
            case "epub":
                return "application/epub+zip";
            case "key":
                return "application/vnd.apple.keynote";
            case "mpp":
                return "application/vnd.ms-project";
            case "svg":
                return "image/svg+xml";
            // Add more cases for other editable document types as needed
            default:
                return "application/octet-stream";
        }
    }

    private void showToast(String message) {
        // Implement showToast method based on your application's Toast handling
        Context context = null;
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }
}