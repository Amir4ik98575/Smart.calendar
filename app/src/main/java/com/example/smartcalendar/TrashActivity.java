package com.example.smartcalendar;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TrashActivity extends BaseActivity {

    private DatabaseHelper db;
    private RecyclerView recyclerView;
    private TextView tvNoDeleted;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trash);
        db = new DatabaseHelper(this);

        recyclerView = findViewById(R.id.recycler_trash);
        tvNoDeleted = findViewById(R.id.tv_no_deleted);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadTrash();

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void loadTrash() {
        List<Event> deleted = db.getDeletedEventsWithin90Days();
        boolean dark = isDarkTheme();

        TrashAdapter adapter = new TrashAdapter(deleted,
                event -> {
                    db.restoreEvent(event.getId());
                    loadTrash();
                    Toast.makeText(TrashActivity.this, "Событие восстановлено", Toast.LENGTH_SHORT).show();
                },
                event -> {
                    new AlertDialog.Builder(TrashActivity.this, getDialogTheme())
                            .setTitle("Удалить окончательно?")
                            .setMessage("Это действие необратимо.")
                            .setPositiveButton("Да", (dialog, which) -> {
                                db.deleteEventPermanently(event.getId());
                                loadTrash();
                                Toast.makeText(TrashActivity.this, "Событие удалено безвозвратно", Toast.LENGTH_SHORT).show();
                            })
                            .setNegativeButton("Отмена", null)
                            .show();
                },
                dark);

        recyclerView.setAdapter(adapter);

        if (deleted.isEmpty()) {
            tvNoDeleted.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvNoDeleted.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private static class TrashAdapter extends RecyclerView.Adapter<TrashAdapter.ViewHolder> {

        private final List<Event> items;
        private final OnRestoreListener restoreListener;
        private final OnDeleteForeverListener deleteListener;
        private final boolean dark;

        interface OnRestoreListener {
            void onRestore(Event event);
        }

        interface OnDeleteForeverListener {
            void onDeleteForever(Event event);
        }

        TrashAdapter(List<Event> items, OnRestoreListener restoreListener,
                     OnDeleteForeverListener deleteListener, boolean dark) {
            this.items = items;
            this.restoreListener = restoreListener;
            this.deleteListener = deleteListener;
            this.dark = dark;
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_trash_event, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            Event e = items.get(position);
            int textColor = dark ? Color.WHITE : Color.BLACK;

            String typeStr;
            switch (e.getType()) {
                case "note": typeStr = "Заметка"; break;
                case "todo": typeStr = "Список дел"; break;
                case "birthday": typeStr = "День рождения"; break;
                default: typeStr = e.getType();
            }

            holder.textView.setText(e.getContent() + " (" + typeStr + ")");
            holder.textView.setTextColor(textColor);

            long deletedAt = e.getDeletedAt();
            Date deleteDate = new Date(deletedAt);
            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
            long daysLeft = 90 - (System.currentTimeMillis() - deletedAt) / (1000 * 60 * 60 * 24);
            if (daysLeft < 0) daysLeft = 0;
            holder.deleteInfo.setText("Удалено: " + sdf.format(deleteDate) + ", осталось дней: " + daysLeft);
            holder.deleteInfo.setTextColor(dark ? Color.LTGRAY : Color.DKGRAY);

            holder.btnRestore.setOnClickListener(v -> restoreListener.onRestore(e));
            holder.btnDeleteForever.setOnClickListener(v -> deleteListener.onDeleteForever(e));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView textView;
            TextView deleteInfo;
            Button btnRestore;
            Button btnDeleteForever;

            ViewHolder(View v) {
                super(v);
                textView = v.findViewById(R.id.tv_trash_text);
                deleteInfo = v.findViewById(R.id.tv_delete_info);
                btnRestore = v.findViewById(R.id.btn_restore);
                btnDeleteForever = v.findViewById(R.id.btn_delete_forever);
            }
        }
    }
}