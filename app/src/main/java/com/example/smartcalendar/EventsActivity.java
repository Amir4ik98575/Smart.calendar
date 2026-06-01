package com.example.smartcalendar;

import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class EventsActivity extends BaseActivity {
    private String date;
    private String action;
    private DatabaseHelper db;
    private RecyclerView recyclerView;
    private TextView tvNoEvents;
    private EventAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_events);
        db = new DatabaseHelper(this);

        date = getIntent().getStringExtra("date");
        action = getIntent().getStringExtra("action");

        TextView tvDate = findViewById(R.id.tv_event_date);
        tvDate.setText("События на " + new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(parseDate(date)));
        // Установка цвета заголовка
        tvDate.setTextColor(isDarkTheme() ? Color.WHITE : Color.BLACK);

        recyclerView = findViewById(R.id.recycler_events);
        tvNoEvents = findViewById(R.id.tv_no_events);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadEvents();

        findViewById(R.id.fab_add_event).setOnClickListener(v -> showAddTypeDialog());

        if (action != null) {
            if (action.equals("note")) openAddNoteDialog();
            else if (action.equals("todo")) openAddTodoDialog();
            else if (action.equals("birthday")) openAddBirthdayDialog();
        }
    }

    private void loadEvents() {
        List<Event> events = db.getEventsByDate(date);
        boolean dark = isDarkTheme();
        adapter = new EventAdapter(events, new EventAdapter.EventActionListener() {
            @Override
            public void onDelete(Event event) {
                db.softDeleteEvent(event.getId());
                loadEvents();
                Toast.makeText(EventsActivity.this, "Событие перемещено в корзину", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onTodoItemToggle(Event event) {
                // не используется напрямую, логика внутри адаптера
            }
        }, db, dark);
        recyclerView.setAdapter(adapter);
        if (events.isEmpty()) {
            tvNoEvents.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvNoEvents.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void showAddTypeDialog() {
        String[] types = {"Заметка", "Список дел", "День рождения"};
        new AlertDialog.Builder(this, getDialogTheme())
                .setTitle("Тип события")
                .setItems(types, (dialog, which) -> {
                    if (which == 0) openAddNoteDialog();
                    else if (which == 1) openAddTodoDialog();
                    else openAddBirthdayDialog();
                })
                .show();
    }

    private void openAddNoteDialog() {
        EditText input = new EditText(this);
        new AlertDialog.Builder(this, getDialogTheme())
                .setTitle("Заметка")
                .setView(input)
                .setPositiveButton("ОК", (dialog, which) -> {
                    String text = input.getText().toString().trim();
                    if (!text.isEmpty()) {
                        Event e = new Event(date, "note", text);
                        db.insertEvent(e);
                        loadEvents();
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void openAddTodoDialog() {
        EditText input = new EditText(this);
        input.setHint("Введите пункт списка");
        new AlertDialog.Builder(this, getDialogTheme())
                .setTitle("Список дел")
                .setView(input)
                .setPositiveButton("Добавить", (dialog, which) -> {
                    String item = input.getText().toString().trim();
                    if (!item.isEmpty()) {
                        String content = item + "|0";
                        Event e = new Event(date, "todo", content);
                        db.insertEvent(e);
                        loadEvents();
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void openAddBirthdayDialog() {
        EditText input = new EditText(this);
        input.setHint("Имя");
        new AlertDialog.Builder(this, getDialogTheme())
                .setTitle("День рождения")
                .setView(input)
                .setPositiveButton("ОК", (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (!name.isEmpty()) {
                        Event e = new Event(date, "birthday", name);
                        db.insertEvent(e);
                        loadEvents();
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private java.util.Date parseDate(String yyyyMMdd) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(yyyyMMdd);
        } catch (Exception e) {
            return new java.util.Date();
        }
    }

    private static class EventAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private List<Event> items;
        private EventActionListener listener;
        private DatabaseHelper db;
        private boolean dark;

        interface EventActionListener {
            void onDelete(Event event);
            void onTodoItemToggle(Event event);
        }

        EventAdapter(List<Event> items, EventActionListener listener, DatabaseHelper db, boolean dark) {
            this.items = items;
            this.listener = listener;
            this.db = db;
            this.dark = dark;
        }

        @Override
        public int getItemViewType(int position) {
            return items.get(position).getType().equals("todo") ? 1 : 0;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
            if (viewType == 1) return new TodoViewHolder(v);
            return new EventViewHolder(v);
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            Event event = items.get(position);
            int textColor = dark ? Color.WHITE : Color.BLACK;

            if (holder instanceof TodoViewHolder) {
                TodoViewHolder th = (TodoViewHolder) holder;
                String[] parts = event.getContent().split("\\|");
                String text = parts.length > 0 ? parts[0] : event.getContent();
                boolean checked = parts.length > 1 && parts[1].equals("1");

                th.textView.setText(text);
                th.textView.setTextColor(textColor);
                th.checkBox.setOnCheckedChangeListener(null);
                th.checkBox.setChecked(checked);
                th.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    String newContent = text + "|" + (isChecked ? "1" : "0");
                    event.setContent(newContent);
                    db.updateEvent(event);
                    if (isChecked) {
                        th.textView.setPaintFlags(th.textView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                    } else {
                        th.textView.setPaintFlags(th.textView.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
                    }
                });
                th.deleteBtn.setOnClickListener(v -> listener.onDelete(event));
            } else {
                EventViewHolder evh = (EventViewHolder) holder;
                if ("birthday".equals(event.getType())) {
                    evh.textView.setText("День рождения у " + event.getContent() + "!");
                    evh.textView.setTypeface(null, Typeface.BOLD);
                } else {
                    evh.textView.setText(event.getContent());
                    evh.textView.setTypeface(null, Typeface.NORMAL);
                }
                evh.textView.setTextColor(textColor);
                evh.deleteBtn.setOnClickListener(v -> listener.onDelete(event));
            }
        }

        @Override
        public int getItemCount() { return items.size(); }

        static class EventViewHolder extends RecyclerView.ViewHolder {
            TextView textView;
            CheckBox checkBox;
            View deleteBtn;
            EventViewHolder(View v) {
                super(v);
                textView = v.findViewById(R.id.tv_event_text);
                checkBox = v.findViewById(R.id.cb_done);
                deleteBtn = v.findViewById(R.id.btn_delete_event);
            }
        }
        static class TodoViewHolder extends RecyclerView.ViewHolder {
            TextView textView;
            CheckBox checkBox;
            View deleteBtn;
            TodoViewHolder(View v) {
                super(v);
                textView = v.findViewById(R.id.tv_event_text);
                checkBox = v.findViewById(R.id.cb_done);
                deleteBtn = v.findViewById(R.id.btn_delete_event);
                checkBox.setVisibility(View.VISIBLE);
            }
        }
    }
}