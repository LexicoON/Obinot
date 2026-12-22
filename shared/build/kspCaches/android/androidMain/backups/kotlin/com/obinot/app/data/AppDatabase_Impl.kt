package com.obinot.app.`data`

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.FtsTableInfo
import androidx.room.util.TableInfo
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass
import androidx.room.util.FtsTableInfo.Companion.read as ftsTableInfoRead
import androidx.room.util.TableInfo.Companion.read as tableInfoRead

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AppDatabase_Impl : AppDatabase() {
  private val _noteDao: Lazy<NoteDao> = lazy {
    NoteDao_Impl(this)
  }

  private val _labelDao: Lazy<LabelDao> = lazy {
    LabelDao_Impl(this)
  }

  private val _folderDao: Lazy<FolderDao> = lazy {
    FolderDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(14,
        "fb4a187e65806bdc122dbc582f10ccee", "3530bf26bee015360c8cb22dd9031789") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `notes` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `rawText` TEXT NOT NULL, `summary` TEXT, `timestamp` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `isPinned` INTEGER NOT NULL, `audioPath` TEXT, `label` TEXT, `isTrashed` INTEGER NOT NULL, `originalRawText` TEXT, `highlightsInfo` TEXT, `chatHistory` TEXT, `colorSpans` TEXT, `emoji` TEXT, `space` TEXT NOT NULL, `folderId` INTEGER, `coverJson` TEXT)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_notes_isTrashed_isPinned_timestamp` ON `notes` (`isTrashed`, `isPinned`, `timestamp`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_notes_isTrashed_timestamp` ON `notes` (`isTrashed`, `timestamp`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_notes_title` ON `notes` (`title`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `labels` (`name` TEXT NOT NULL, `colorHex` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`name`))")
        connection.execSQL("CREATE VIRTUAL TABLE IF NOT EXISTS `notes_fts` USING FTS4(`title` TEXT NOT NULL, `rawText` TEXT NOT NULL, `summary` TEXT, content=`notes`)")
        connection.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_notes_fts_BEFORE_UPDATE BEFORE UPDATE ON `notes` BEGIN DELETE FROM `notes_fts` WHERE `docid`=OLD.`rowid`; END")
        connection.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_notes_fts_BEFORE_DELETE BEFORE DELETE ON `notes` BEGIN DELETE FROM `notes_fts` WHERE `docid`=OLD.`rowid`; END")
        connection.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_notes_fts_AFTER_UPDATE AFTER UPDATE ON `notes` BEGIN INSERT INTO `notes_fts`(`docid`, `title`, `rawText`, `summary`) VALUES (NEW.`rowid`, NEW.`title`, NEW.`rawText`, NEW.`summary`); END")
        connection.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_notes_fts_AFTER_INSERT AFTER INSERT ON `notes` BEGIN INSERT INTO `notes_fts`(`docid`, `title`, `rawText`, `summary`) VALUES (NEW.`rowid`, NEW.`title`, NEW.`rawText`, NEW.`summary`); END")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `folders` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'fb4a187e65806bdc122dbc582f10ccee')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `notes`")
        connection.execSQL("DROP TABLE IF EXISTS `labels`")
        connection.execSQL("DROP TABLE IF EXISTS `notes_fts`")
        connection.execSQL("DROP TABLE IF EXISTS `folders`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
        connection.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_notes_fts_BEFORE_UPDATE BEFORE UPDATE ON `notes` BEGIN DELETE FROM `notes_fts` WHERE `docid`=OLD.`rowid`; END")
        connection.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_notes_fts_BEFORE_DELETE BEFORE DELETE ON `notes` BEGIN DELETE FROM `notes_fts` WHERE `docid`=OLD.`rowid`; END")
        connection.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_notes_fts_AFTER_UPDATE AFTER UPDATE ON `notes` BEGIN INSERT INTO `notes_fts`(`docid`, `title`, `rawText`, `summary`) VALUES (NEW.`rowid`, NEW.`title`, NEW.`rawText`, NEW.`summary`); END")
        connection.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_notes_fts_AFTER_INSERT AFTER INSERT ON `notes` BEGIN INSERT INTO `notes_fts`(`docid`, `title`, `rawText`, `summary`) VALUES (NEW.`rowid`, NEW.`title`, NEW.`rawText`, NEW.`summary`); END")
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsNotes: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsNotes.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("rawText", TableInfo.Column("rawText", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("summary", TableInfo.Column("summary", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("isPinned", TableInfo.Column("isPinned", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("audioPath", TableInfo.Column("audioPath", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("label", TableInfo.Column("label", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("isTrashed", TableInfo.Column("isTrashed", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("originalRawText", TableInfo.Column("originalRawText", "TEXT", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("highlightsInfo", TableInfo.Column("highlightsInfo", "TEXT", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("chatHistory", TableInfo.Column("chatHistory", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("colorSpans", TableInfo.Column("colorSpans", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("emoji", TableInfo.Column("emoji", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("space", TableInfo.Column("space", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("folderId", TableInfo.Column("folderId", "INTEGER", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("coverJson", TableInfo.Column("coverJson", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysNotes: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesNotes: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesNotes.add(TableInfo.Index("index_notes_isTrashed_isPinned_timestamp", false,
            listOf("isTrashed", "isPinned", "timestamp"), listOf("ASC", "ASC", "ASC")))
        _indicesNotes.add(TableInfo.Index("index_notes_isTrashed_timestamp", false,
            listOf("isTrashed", "timestamp"), listOf("ASC", "ASC")))
        _indicesNotes.add(TableInfo.Index("index_notes_title", false, listOf("title"),
            listOf("ASC")))
        val _infoNotes: TableInfo = TableInfo("notes", _columnsNotes, _foreignKeysNotes,
            _indicesNotes)
        val _existingNotes: TableInfo = tableInfoRead(connection, "notes")
        if (!_infoNotes.equals(_existingNotes)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |notes(com.obinot.app.data.NoteEntity).
              | Expected:
              |""".trimMargin() + _infoNotes + """
              |
              | Found:
              |""".trimMargin() + _existingNotes)
        }
        val _columnsLabels: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsLabels.put("name", TableInfo.Column("name", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLabels.put("colorHex", TableInfo.Column("colorHex", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLabels.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysLabels: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesLabels: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoLabels: TableInfo = TableInfo("labels", _columnsLabels, _foreignKeysLabels,
            _indicesLabels)
        val _existingLabels: TableInfo = tableInfoRead(connection, "labels")
        if (!_infoLabels.equals(_existingLabels)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |labels(com.obinot.app.data.LabelEntity).
              | Expected:
              |""".trimMargin() + _infoLabels + """
              |
              | Found:
              |""".trimMargin() + _existingLabels)
        }
        val _columnsNotesFts: MutableSet<String> = mutableSetOf()
        _columnsNotesFts.add("title")
        _columnsNotesFts.add("rawText")
        _columnsNotesFts.add("summary")
        val _infoNotesFts: FtsTableInfo = FtsTableInfo("notes_fts", _columnsNotesFts,
            "CREATE VIRTUAL TABLE IF NOT EXISTS `notes_fts` USING FTS4(`title` TEXT NOT NULL, `rawText` TEXT NOT NULL, `summary` TEXT, content=`notes`)")
        val _existingNotesFts: FtsTableInfo = ftsTableInfoRead(connection, "notes_fts")
        if (!_infoNotesFts.equals(_existingNotesFts)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |notes_fts(com.obinot.app.data.NoteFtsEntity).
              | Expected:
              |""".trimMargin() + _infoNotesFts + """
              |
              | Found:
              |""".trimMargin() + _existingNotesFts)
        }
        val _columnsFolders: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsFolders.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsFolders.put("name", TableInfo.Column("name", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsFolders.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysFolders: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesFolders: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoFolders: TableInfo = TableInfo("folders", _columnsFolders, _foreignKeysFolders,
            _indicesFolders)
        val _existingFolders: TableInfo = tableInfoRead(connection, "folders")
        if (!_infoFolders.equals(_existingFolders)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |folders(com.obinot.app.data.FolderEntity).
              | Expected:
              |""".trimMargin() + _infoFolders + """
              |
              | Found:
              |""".trimMargin() + _existingFolders)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    _shadowTablesMap.put("notes_fts", "notes")
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "notes", "labels", "notes_fts",
        "folders")
  }

  public override fun clearAllTables() {
    super.performClear(false, "notes", "labels", "notes_fts", "folders")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(NoteDao::class, NoteDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(LabelDao::class, LabelDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(FolderDao::class, FolderDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun noteDao(): NoteDao = _noteDao.value

  public override fun labelDao(): LabelDao = _labelDao.value

  public override fun folderDao(): FolderDao = _folderDao.value
}
