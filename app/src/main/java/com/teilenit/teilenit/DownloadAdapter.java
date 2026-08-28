package com.teilenit.teilenit;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.content.FileProvider;
import java.io.File;
import java.util.List;

public class DownloadAdapter extends ArrayAdapter<File> {

    private Context context;
    private List<File> fileList;

    public DownloadAdapter(Context context, List<File> fileList) {
        super(context, 0, fileList);
        this.context = context;
        this.fileList = fileList;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        ViewHolder viewHolder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_download, parent, false);
            viewHolder = new ViewHolder();
            viewHolder.fileNameTextView = convertView.findViewById(R.id.fileNameTextView);
            viewHolder.dateHeaderTextView = convertView.findViewById(R.id.dateHeaderTextView);
            viewHolder.optionsButton = convertView.findViewById(R.id.optionsButton);
            viewHolder.dateSeparator = convertView.findViewById(R.id.dateSeparator); // Add this line
            convertView.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }

        final File file = getItem(position);

        // Check if the current file is a date header (directory)
        if (file.isDirectory()) {
            // Set date as header text
            viewHolder.dateHeaderTextView.setText(file.getName());
            viewHolder.dateHeaderTextView.setVisibility(View.VISIBLE); // Show date header
            viewHolder.fileNameTextView.setVisibility(View.GONE); // Hide file name
            viewHolder.optionsButton.setVisibility(View.GONE); // Hide options button for date headers
            viewHolder.dateSeparator.setVisibility(View.GONE); // Hide date separator
        } else {
            // Check if the previous item is a date header (separator)
            if (position > 0 && getItem(position - 1).isDirectory()) {
                viewHolder.dateSeparator.setVisibility(View.VISIBLE); // Show date separator
                viewHolder.dateSeparator.setText(file.getName()); // Set separator text to date
            } else {
                viewHolder.dateSeparator.setVisibility(View.GONE); // Hide date separator
            }

            // Set file name
            viewHolder.fileNameTextView.setText(file.getName());
            viewHolder.fileNameTextView.setVisibility(View.VISIBLE); // Show file name
            viewHolder.dateHeaderTextView.setVisibility(View.GONE); // Hide date header
            viewHolder.optionsButton.setVisibility(View.VISIBLE); // Show options button for files

            viewHolder.optionsButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showPopupMenu(v, file);
                }
            });
        }

        return convertView;
    }

    private void showPopupMenu(View v, final File file) {
        PopupMenu popupMenu = new PopupMenu(context, v);
        popupMenu.getMenuInflater().inflate(R.menu.file_options_menu, popupMenu.getMenu());

        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (item.getItemId() == R.id.menu_open) {
                    openFile(file);
                    return true;
                } else if (item.getItemId() == R.id.menu_delete) {
                    deleteFile(file);
                    return true;
                } else if (item.getItemId() == R.id.menu_share) {
                    shareFile(file);
                    return true;
                } else {
                    return false;
                }
            }
        });

        popupMenu.show();
    }

    @Override
    public int getCount() {
        return fileList.size();
    }

    @Override
    public File getItem(int position) {
        return fileList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    static class ViewHolder {
        TextView fileNameTextView;
        TextView dateHeaderTextView;
        ImageButton optionsButton;
        TextView dateSeparator; // Modify this line to TextView for date separator
    }

    private void openFile(File file) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        Uri uri = FileProvider.getUriForFile(context, context.getApplicationContext().getPackageName() + ".provider", file);
        intent.setDataAndType(uri, context.getContentResolver().getType(uri));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(context, "Unable to open file", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteFile(File file) {
        if (file.exists()) {
            if (file.delete()) {
                fileList.remove(file);
                notifyDataSetChanged();
                Toast.makeText(context, "File deleted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Failed to delete file", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(context, "File does not exist", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareFile(File file) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        Uri fileUri = FileProvider.getUriForFile(context, context.getApplicationContext().getPackageName() + ".provider", file);
        shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
        shareIntent.setType(context.getContentResolver().getType(fileUri));
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        context.startActivity(Intent.createChooser(shareIntent, "Share File"));
    }
}
