package com.lumenlabs.notes.ui.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.lumenlabs.notes.MainActivity
import com.lumenlabs.notes.R
import com.lumenlabs.notes.data.AppDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NotesWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        Thread {
            appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
            pendingResult.finish()
        }.start()
    }

    companion object {
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, NotesWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                Thread {
                    ids.forEach { updateWidget(context, manager, it) }
                }.start()
            }
        }

        private fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.notes_widget)
            val dao = AppDatabase.get(context).noteDao()
            val notes = dao.getRecentSync().take(3)

            views.removeAllViews(R.id.widget_notes)
            if (notes.isEmpty()) {
                val empty = RemoteViews(context.packageName, R.layout.notes_widget_item)
                empty.setTextViewText(R.id.widget_item_title, "No notes yet")
                empty.setTextViewText(R.id.widget_item_date, "Tap + in the app")
                views.addView(R.id.widget_notes, empty)
            } else {
                notes.forEach { note ->
                    val item = RemoteViews(context.packageName, R.layout.notes_widget_item)
                    item.setTextViewText(
                        R.id.widget_item_title,
                        note.title.ifBlank { "Untitled" }
                    )
                    item.setTextViewText(
                        R.id.widget_item_date,
                        SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(note.updatedAt))
                    )
                    val fillIn = Intent().apply { putExtra("note_id", note.id) }
                    item.setOnClickFillInIntent(R.id.widget_item_root, fillIn)
                    views.addView(R.id.widget_notes, item)
                }
            }

            val openApp = Intent(context, MainActivity::class.java)
            val template = PendingIntent.getActivity(
                context,
                0,
                openApp,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setPendingIntentTemplate(R.id.widget_notes, template)
            views.setOnClickPendingIntent(
                R.id.widget_header,
                PendingIntent.getActivity(
                    context,
                    1,
                    openApp,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
