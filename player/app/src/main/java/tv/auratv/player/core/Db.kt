package tv.auratv.player.core

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Tiny SQLite layer: one channels table, one favorites table, one meta table.
 * No ORM, no reflection - just raw SQL.
 */
class Db(context: Context) : SQLiteOpenHelper(context, "auratv.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE channels(
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL, logo TEXT, category TEXT DEFAULT '',
            url TEXT NOT NULL, sortOrder INTEGER DEFAULT 0)"""
        )
        db.execSQL("CREATE INDEX idx_ch_cat ON channels(category, sortOrder, id)")
        db.execSQL(
            """CREATE TABLE favorites(
            url TEXT PRIMARY KEY, name TEXT NOT NULL,
            logo TEXT, category TEXT DEFAULT '')"""
        )
        db.execSQL("CREATE TABLE meta(key TEXT PRIMARY KEY, value TEXT)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS channels")
        db.execSQL("DROP TABLE IF EXISTS favorites")
        db.execSQL("DROP TABLE IF EXISTS meta")
        onCreate(db)
    }

    // ---------- channels ----------

    fun replaceChannels(channels: List<Channel>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.execSQL("DELETE FROM channels")
            val cv = ContentValues()
            for ((i, ch) in channels.withIndex()) {
                cv.clear()
                cv.put("name", ch.name)
                cv.put("logo", ch.logo)
                cv.put("category", ch.category)
                cv.put("url", ch.url)
                cv.put("sortOrder", i)
                db.insert("channels", null, cv)
            }
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }

    fun channels(): List<Channel> =
        readableDatabase.rawQuery(
            "SELECT id,name,logo,category,url FROM channels ORDER BY sortOrder,id", null
        ).use { c ->
            val out = ArrayList<Channel>(c.count)
            while (c.moveToNext()) out.add(Channel(
                c.getLong(0), c.getString(1),
                c.getString(2)?.takeIf { it.isNotBlank() },
                c.getString(3) ?: "", c.getString(4)))
            out
        }

    /** Distinct categories with their channel counts, alphabetical, ungrouped last. */
    fun categories(): List<Pair<String, Int>> =
        readableDatabase.rawQuery(
            "SELECT category, COUNT(*) FROM channels GROUP BY category ORDER BY (category=''), LOWER(category)", null
        ).use { c ->
            val out = ArrayList<Pair<String, Int>>(c.count)
            while (c.moveToNext()) out.add((c.getString(0) ?: "") to c.getInt(1))
            out
        }

    fun channelCount(): Int =
        readableDatabase.rawQuery("SELECT COUNT(*) FROM channels", null).use {
            it.moveToFirst(); it.getInt(0)
        }

    // ---------- favorites ----------

    fun addFavorite(f: Favorite) {
        val cv = ContentValues().apply {
            put("url", f.url); put("name", f.name)
            put("logo", f.logo); put("category", f.category)
        }
        writableDatabase.insertWithOnConflict("favorites", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun removeFavorite(url: String) {
        writableDatabase.delete("favorites", "url=?", arrayOf(url))
    }

    fun favorites(): List<Favorite> =
        readableDatabase.rawQuery(
            "SELECT url,name,logo,category FROM favorites ORDER BY name", null
        ).use { c ->
            val out = ArrayList<Favorite>(c.count)
            while (c.moveToNext()) out.add(Favorite(
                c.getString(0), c.getString(1),
                c.getString(2)?.takeIf { it.isNotBlank() }, c.getString(3) ?: ""))
            out
        }

    fun clearFavorites() {
        writableDatabase.delete("favorites", null, null)
    }

    // ---------- meta ----------

    fun metaGet(key: String): String? =
        readableDatabase.rawQuery("SELECT value FROM meta WHERE key=?", arrayOf(key)).use {
            if (it.moveToFirst()) it.getString(0) else null
        }

    fun metaSet(key: String, value: String) {
        val cv = ContentValues().apply { put("key", key); put("value", value) }
        writableDatabase.insertWithOnConflict("meta", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }
}
