package com.obinot.app.`data`

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class NoteDao_Impl(
  __db: RoomDatabase,
) : NoteDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfNoteEntity: EntityInsertAdapter<NoteEntity>

  private val __updateAdapterOfNoteEntity: EntityDeleteOrUpdateAdapter<NoteEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfNoteEntity = object : EntityInsertAdapter<NoteEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `notes` (`id`,`title`,`rawText`,`summary`,`timestamp`,`createdAt`,`isPinned`,`audioPath`,`label`,`isTrashed`,`originalRawText`,`highlightsInfo`,`chatHistory`,`colorSpans`,`emoji`,`space`,`folderId`,`coverJson`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: NoteEntity) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.rawText)
        val _tmpSummary: String? = entity.summary
        if (_tmpSummary == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpSummary)
        }
        statement.bindLong(5, entity.timestamp)
        statement.bindLong(6, entity.createdAt)
        val _tmp: Int = if (entity.isPinned) 1 else 0
        statement.bindLong(7, _tmp.toLong())
        val _tmpAudioPath: String? = entity.audioPath
        if (_tmpAudioPath == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmpAudioPath)
        }
        val _tmpLabel: String? = entity.label
        if (_tmpLabel == null) {
          statement.bindNull(9)
        } else {
          statement.bindText(9, _tmpLabel)
        }
        val _tmp_1: Int = if (entity.isTrashed) 1 else 0
        statement.bindLong(10, _tmp_1.toLong())
        val _tmpOriginalRawText: String? = entity.originalRawText
        if (_tmpOriginalRawText == null) {
          statement.bindNull(11)
        } else {
          statement.bindText(11, _tmpOriginalRawText)
        }
        val _tmpHighlightsInfo: String? = entity.highlightsInfo
        if (_tmpHighlightsInfo == null) {
          statement.bindNull(12)
        } else {
          statement.bindText(12, _tmpHighlightsInfo)
        }
        val _tmpChatHistory: String? = entity.chatHistory
        if (_tmpChatHistory == null) {
          statement.bindNull(13)
        } else {
          statement.bindText(13, _tmpChatHistory)
        }
        val _tmpColorSpans: String? = entity.colorSpans
        if (_tmpColorSpans == null) {
          statement.bindNull(14)
        } else {
          statement.bindText(14, _tmpColorSpans)
        }
        val _tmpEmoji: String? = entity.emoji
        if (_tmpEmoji == null) {
          statement.bindNull(15)
        } else {
          statement.bindText(15, _tmpEmoji)
        }
        statement.bindText(16, entity.space)
        val _tmpFolderId: Long? = entity.folderId
        if (_tmpFolderId == null) {
          statement.bindNull(17)
        } else {
          statement.bindLong(17, _tmpFolderId)
        }
        val _tmpCoverJson: String? = entity.coverJson
        if (_tmpCoverJson == null) {
          statement.bindNull(18)
        } else {
          statement.bindText(18, _tmpCoverJson)
        }
      }
    }
    this.__updateAdapterOfNoteEntity = object : EntityDeleteOrUpdateAdapter<NoteEntity>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `notes` SET `id` = ?,`title` = ?,`rawText` = ?,`summary` = ?,`timestamp` = ?,`createdAt` = ?,`isPinned` = ?,`audioPath` = ?,`label` = ?,`isTrashed` = ?,`originalRawText` = ?,`highlightsInfo` = ?,`chatHistory` = ?,`colorSpans` = ?,`emoji` = ?,`space` = ?,`folderId` = ?,`coverJson` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: NoteEntity) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.rawText)
        val _tmpSummary: String? = entity.summary
        if (_tmpSummary == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpSummary)
        }
        statement.bindLong(5, entity.timestamp)
        statement.bindLong(6, entity.createdAt)
        val _tmp: Int = if (entity.isPinned) 1 else 0
        statement.bindLong(7, _tmp.toLong())
        val _tmpAudioPath: String? = entity.audioPath
        if (_tmpAudioPath == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmpAudioPath)
        }
        val _tmpLabel: String? = entity.label
        if (_tmpLabel == null) {
          statement.bindNull(9)
        } else {
          statement.bindText(9, _tmpLabel)
        }
        val _tmp_1: Int = if (entity.isTrashed) 1 else 0
        statement.bindLong(10, _tmp_1.toLong())
        val _tmpOriginalRawText: String? = entity.originalRawText
        if (_tmpOriginalRawText == null) {
          statement.bindNull(11)
        } else {
          statement.bindText(11, _tmpOriginalRawText)
        }
        val _tmpHighlightsInfo: String? = entity.highlightsInfo
        if (_tmpHighlightsInfo == null) {
          statement.bindNull(12)
        } else {
          statement.bindText(12, _tmpHighlightsInfo)
        }
        val _tmpChatHistory: String? = entity.chatHistory
        if (_tmpChatHistory == null) {
          statement.bindNull(13)
        } else {
          statement.bindText(13, _tmpChatHistory)
        }
        val _tmpColorSpans: String? = entity.colorSpans
        if (_tmpColorSpans == null) {
          statement.bindNull(14)
        } else {
          statement.bindText(14, _tmpColorSpans)
        }
        val _tmpEmoji: String? = entity.emoji
        if (_tmpEmoji == null) {
          statement.bindNull(15)
        } else {
          statement.bindText(15, _tmpEmoji)
        }
        statement.bindText(16, entity.space)
        val _tmpFolderId: Long? = entity.folderId
        if (_tmpFolderId == null) {
          statement.bindNull(17)
        } else {
          statement.bindLong(17, _tmpFolderId)
        }
        val _tmpCoverJson: String? = entity.coverJson
        if (_tmpCoverJson == null) {
          statement.bindNull(18)
        } else {
          statement.bindText(18, _tmpCoverJson)
        }
        statement.bindLong(19, entity.id.toLong())
      }
    }
  }

  public override suspend fun insertNotes(notes: List<NoteEntity>): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfNoteEntity.insert(_connection, notes)
  }

  public override suspend fun insertNote(note: NoteEntity): Long = performSuspending(__db, false,
      true) { _connection ->
    val _result: Long = __insertAdapterOfNoteEntity.insertAndReturnId(_connection, note)
    _result
  }

  public override suspend fun updateNote(note: NoteEntity): Unit = performSuspending(__db, false,
      true) { _connection ->
    __updateAdapterOfNoteEntity.handle(_connection, note)
  }

  public override fun getAllNotes(): Flow<List<NoteEntity>> {
    val _sql: String =
        "SELECT * FROM notes WHERE isTrashed = 0 ORDER BY isPinned DESC, timestamp DESC"
    return createFlow(__db, false, arrayOf("notes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfRawText: Int = getColumnIndexOrThrow(_stmt, "rawText")
        val _columnIndexOfSummary: Int = getColumnIndexOrThrow(_stmt, "summary")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfIsPinned: Int = getColumnIndexOrThrow(_stmt, "isPinned")
        val _columnIndexOfAudioPath: Int = getColumnIndexOrThrow(_stmt, "audioPath")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfIsTrashed: Int = getColumnIndexOrThrow(_stmt, "isTrashed")
        val _columnIndexOfOriginalRawText: Int = getColumnIndexOrThrow(_stmt, "originalRawText")
        val _columnIndexOfHighlightsInfo: Int = getColumnIndexOrThrow(_stmt, "highlightsInfo")
        val _columnIndexOfChatHistory: Int = getColumnIndexOrThrow(_stmt, "chatHistory")
        val _columnIndexOfColorSpans: Int = getColumnIndexOrThrow(_stmt, "colorSpans")
        val _columnIndexOfEmoji: Int = getColumnIndexOrThrow(_stmt, "emoji")
        val _columnIndexOfSpace: Int = getColumnIndexOrThrow(_stmt, "space")
        val _columnIndexOfFolderId: Int = getColumnIndexOrThrow(_stmt, "folderId")
        val _columnIndexOfCoverJson: Int = getColumnIndexOrThrow(_stmt, "coverJson")
        val _result: MutableList<NoteEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: NoteEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpRawText: String
          _tmpRawText = _stmt.getText(_columnIndexOfRawText)
          val _tmpSummary: String?
          if (_stmt.isNull(_columnIndexOfSummary)) {
            _tmpSummary = null
          } else {
            _tmpSummary = _stmt.getText(_columnIndexOfSummary)
          }
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpIsPinned: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPinned).toInt()
          _tmpIsPinned = _tmp != 0
          val _tmpAudioPath: String?
          if (_stmt.isNull(_columnIndexOfAudioPath)) {
            _tmpAudioPath = null
          } else {
            _tmpAudioPath = _stmt.getText(_columnIndexOfAudioPath)
          }
          val _tmpLabel: String?
          if (_stmt.isNull(_columnIndexOfLabel)) {
            _tmpLabel = null
          } else {
            _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          }
          val _tmpIsTrashed: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsTrashed).toInt()
          _tmpIsTrashed = _tmp_1 != 0
          val _tmpOriginalRawText: String?
          if (_stmt.isNull(_columnIndexOfOriginalRawText)) {
            _tmpOriginalRawText = null
          } else {
            _tmpOriginalRawText = _stmt.getText(_columnIndexOfOriginalRawText)
          }
          val _tmpHighlightsInfo: String?
          if (_stmt.isNull(_columnIndexOfHighlightsInfo)) {
            _tmpHighlightsInfo = null
          } else {
            _tmpHighlightsInfo = _stmt.getText(_columnIndexOfHighlightsInfo)
          }
          val _tmpChatHistory: String?
          if (_stmt.isNull(_columnIndexOfChatHistory)) {
            _tmpChatHistory = null
          } else {
            _tmpChatHistory = _stmt.getText(_columnIndexOfChatHistory)
          }
          val _tmpColorSpans: String?
          if (_stmt.isNull(_columnIndexOfColorSpans)) {
            _tmpColorSpans = null
          } else {
            _tmpColorSpans = _stmt.getText(_columnIndexOfColorSpans)
          }
          val _tmpEmoji: String?
          if (_stmt.isNull(_columnIndexOfEmoji)) {
            _tmpEmoji = null
          } else {
            _tmpEmoji = _stmt.getText(_columnIndexOfEmoji)
          }
          val _tmpSpace: String
          _tmpSpace = _stmt.getText(_columnIndexOfSpace)
          val _tmpFolderId: Long?
          if (_stmt.isNull(_columnIndexOfFolderId)) {
            _tmpFolderId = null
          } else {
            _tmpFolderId = _stmt.getLong(_columnIndexOfFolderId)
          }
          val _tmpCoverJson: String?
          if (_stmt.isNull(_columnIndexOfCoverJson)) {
            _tmpCoverJson = null
          } else {
            _tmpCoverJson = _stmt.getText(_columnIndexOfCoverJson)
          }
          _item =
              NoteEntity(_tmpId,_tmpTitle,_tmpRawText,_tmpSummary,_tmpTimestamp,_tmpCreatedAt,_tmpIsPinned,_tmpAudioPath,_tmpLabel,_tmpIsTrashed,_tmpOriginalRawText,_tmpHighlightsInfo,_tmpChatHistory,_tmpColorSpans,_tmpEmoji,_tmpSpace,_tmpFolderId,_tmpCoverJson)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getTrashedNotes(): Flow<List<NoteEntity>> {
    val _sql: String = "SELECT * FROM notes WHERE isTrashed = 1 ORDER BY timestamp DESC"
    return createFlow(__db, false, arrayOf("notes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfRawText: Int = getColumnIndexOrThrow(_stmt, "rawText")
        val _columnIndexOfSummary: Int = getColumnIndexOrThrow(_stmt, "summary")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfIsPinned: Int = getColumnIndexOrThrow(_stmt, "isPinned")
        val _columnIndexOfAudioPath: Int = getColumnIndexOrThrow(_stmt, "audioPath")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfIsTrashed: Int = getColumnIndexOrThrow(_stmt, "isTrashed")
        val _columnIndexOfOriginalRawText: Int = getColumnIndexOrThrow(_stmt, "originalRawText")
        val _columnIndexOfHighlightsInfo: Int = getColumnIndexOrThrow(_stmt, "highlightsInfo")
        val _columnIndexOfChatHistory: Int = getColumnIndexOrThrow(_stmt, "chatHistory")
        val _columnIndexOfColorSpans: Int = getColumnIndexOrThrow(_stmt, "colorSpans")
        val _columnIndexOfEmoji: Int = getColumnIndexOrThrow(_stmt, "emoji")
        val _columnIndexOfSpace: Int = getColumnIndexOrThrow(_stmt, "space")
        val _columnIndexOfFolderId: Int = getColumnIndexOrThrow(_stmt, "folderId")
        val _columnIndexOfCoverJson: Int = getColumnIndexOrThrow(_stmt, "coverJson")
        val _result: MutableList<NoteEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: NoteEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpRawText: String
          _tmpRawText = _stmt.getText(_columnIndexOfRawText)
          val _tmpSummary: String?
          if (_stmt.isNull(_columnIndexOfSummary)) {
            _tmpSummary = null
          } else {
            _tmpSummary = _stmt.getText(_columnIndexOfSummary)
          }
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpIsPinned: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPinned).toInt()
          _tmpIsPinned = _tmp != 0
          val _tmpAudioPath: String?
          if (_stmt.isNull(_columnIndexOfAudioPath)) {
            _tmpAudioPath = null
          } else {
            _tmpAudioPath = _stmt.getText(_columnIndexOfAudioPath)
          }
          val _tmpLabel: String?
          if (_stmt.isNull(_columnIndexOfLabel)) {
            _tmpLabel = null
          } else {
            _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          }
          val _tmpIsTrashed: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsTrashed).toInt()
          _tmpIsTrashed = _tmp_1 != 0
          val _tmpOriginalRawText: String?
          if (_stmt.isNull(_columnIndexOfOriginalRawText)) {
            _tmpOriginalRawText = null
          } else {
            _tmpOriginalRawText = _stmt.getText(_columnIndexOfOriginalRawText)
          }
          val _tmpHighlightsInfo: String?
          if (_stmt.isNull(_columnIndexOfHighlightsInfo)) {
            _tmpHighlightsInfo = null
          } else {
            _tmpHighlightsInfo = _stmt.getText(_columnIndexOfHighlightsInfo)
          }
          val _tmpChatHistory: String?
          if (_stmt.isNull(_columnIndexOfChatHistory)) {
            _tmpChatHistory = null
          } else {
            _tmpChatHistory = _stmt.getText(_columnIndexOfChatHistory)
          }
          val _tmpColorSpans: String?
          if (_stmt.isNull(_columnIndexOfColorSpans)) {
            _tmpColorSpans = null
          } else {
            _tmpColorSpans = _stmt.getText(_columnIndexOfColorSpans)
          }
          val _tmpEmoji: String?
          if (_stmt.isNull(_columnIndexOfEmoji)) {
            _tmpEmoji = null
          } else {
            _tmpEmoji = _stmt.getText(_columnIndexOfEmoji)
          }
          val _tmpSpace: String
          _tmpSpace = _stmt.getText(_columnIndexOfSpace)
          val _tmpFolderId: Long?
          if (_stmt.isNull(_columnIndexOfFolderId)) {
            _tmpFolderId = null
          } else {
            _tmpFolderId = _stmt.getLong(_columnIndexOfFolderId)
          }
          val _tmpCoverJson: String?
          if (_stmt.isNull(_columnIndexOfCoverJson)) {
            _tmpCoverJson = null
          } else {
            _tmpCoverJson = _stmt.getText(_columnIndexOfCoverJson)
          }
          _item =
              NoteEntity(_tmpId,_tmpTitle,_tmpRawText,_tmpSummary,_tmpTimestamp,_tmpCreatedAt,_tmpIsPinned,_tmpAudioPath,_tmpLabel,_tmpIsTrashed,_tmpOriginalRawText,_tmpHighlightsInfo,_tmpChatHistory,_tmpColorSpans,_tmpEmoji,_tmpSpace,_tmpFolderId,_tmpCoverJson)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun searchNotes(query: String): Flow<List<NoteEntity>> {
    val _sql: String =
        "SELECT notes.* FROM notes INNER JOIN notes_fts ON notes.id = notes_fts.docid WHERE notes.isTrashed = 0 AND notes_fts MATCH ? ORDER BY notes.isPinned DESC, notes.timestamp DESC"
    return createFlow(__db, false, arrayOf("notes", "notes_fts")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, query)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfRawText: Int = getColumnIndexOrThrow(_stmt, "rawText")
        val _columnIndexOfSummary: Int = getColumnIndexOrThrow(_stmt, "summary")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfIsPinned: Int = getColumnIndexOrThrow(_stmt, "isPinned")
        val _columnIndexOfAudioPath: Int = getColumnIndexOrThrow(_stmt, "audioPath")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfIsTrashed: Int = getColumnIndexOrThrow(_stmt, "isTrashed")
        val _columnIndexOfOriginalRawText: Int = getColumnIndexOrThrow(_stmt, "originalRawText")
        val _columnIndexOfHighlightsInfo: Int = getColumnIndexOrThrow(_stmt, "highlightsInfo")
        val _columnIndexOfChatHistory: Int = getColumnIndexOrThrow(_stmt, "chatHistory")
        val _columnIndexOfColorSpans: Int = getColumnIndexOrThrow(_stmt, "colorSpans")
        val _columnIndexOfEmoji: Int = getColumnIndexOrThrow(_stmt, "emoji")
        val _columnIndexOfSpace: Int = getColumnIndexOrThrow(_stmt, "space")
        val _columnIndexOfFolderId: Int = getColumnIndexOrThrow(_stmt, "folderId")
        val _columnIndexOfCoverJson: Int = getColumnIndexOrThrow(_stmt, "coverJson")
        val _result: MutableList<NoteEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: NoteEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpRawText: String
          _tmpRawText = _stmt.getText(_columnIndexOfRawText)
          val _tmpSummary: String?
          if (_stmt.isNull(_columnIndexOfSummary)) {
            _tmpSummary = null
          } else {
            _tmpSummary = _stmt.getText(_columnIndexOfSummary)
          }
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpIsPinned: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPinned).toInt()
          _tmpIsPinned = _tmp != 0
          val _tmpAudioPath: String?
          if (_stmt.isNull(_columnIndexOfAudioPath)) {
            _tmpAudioPath = null
          } else {
            _tmpAudioPath = _stmt.getText(_columnIndexOfAudioPath)
          }
          val _tmpLabel: String?
          if (_stmt.isNull(_columnIndexOfLabel)) {
            _tmpLabel = null
          } else {
            _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          }
          val _tmpIsTrashed: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsTrashed).toInt()
          _tmpIsTrashed = _tmp_1 != 0
          val _tmpOriginalRawText: String?
          if (_stmt.isNull(_columnIndexOfOriginalRawText)) {
            _tmpOriginalRawText = null
          } else {
            _tmpOriginalRawText = _stmt.getText(_columnIndexOfOriginalRawText)
          }
          val _tmpHighlightsInfo: String?
          if (_stmt.isNull(_columnIndexOfHighlightsInfo)) {
            _tmpHighlightsInfo = null
          } else {
            _tmpHighlightsInfo = _stmt.getText(_columnIndexOfHighlightsInfo)
          }
          val _tmpChatHistory: String?
          if (_stmt.isNull(_columnIndexOfChatHistory)) {
            _tmpChatHistory = null
          } else {
            _tmpChatHistory = _stmt.getText(_columnIndexOfChatHistory)
          }
          val _tmpColorSpans: String?
          if (_stmt.isNull(_columnIndexOfColorSpans)) {
            _tmpColorSpans = null
          } else {
            _tmpColorSpans = _stmt.getText(_columnIndexOfColorSpans)
          }
          val _tmpEmoji: String?
          if (_stmt.isNull(_columnIndexOfEmoji)) {
            _tmpEmoji = null
          } else {
            _tmpEmoji = _stmt.getText(_columnIndexOfEmoji)
          }
          val _tmpSpace: String
          _tmpSpace = _stmt.getText(_columnIndexOfSpace)
          val _tmpFolderId: Long?
          if (_stmt.isNull(_columnIndexOfFolderId)) {
            _tmpFolderId = null
          } else {
            _tmpFolderId = _stmt.getLong(_columnIndexOfFolderId)
          }
          val _tmpCoverJson: String?
          if (_stmt.isNull(_columnIndexOfCoverJson)) {
            _tmpCoverJson = null
          } else {
            _tmpCoverJson = _stmt.getText(_columnIndexOfCoverJson)
          }
          _item =
              NoteEntity(_tmpId,_tmpTitle,_tmpRawText,_tmpSummary,_tmpTimestamp,_tmpCreatedAt,_tmpIsPinned,_tmpAudioPath,_tmpLabel,_tmpIsTrashed,_tmpOriginalRawText,_tmpHighlightsInfo,_tmpChatHistory,_tmpColorSpans,_tmpEmoji,_tmpSpace,_tmpFolderId,_tmpCoverJson)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getRecentNotes(limit: Int): Flow<List<NoteEntity>> {
    val _sql: String =
        "SELECT * FROM notes WHERE isTrashed = 0 AND title != '[[BINOT_SYSTEM_LABELS]]' ORDER BY timestamp DESC LIMIT ?"
    return createFlow(__db, false, arrayOf("notes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, limit.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfRawText: Int = getColumnIndexOrThrow(_stmt, "rawText")
        val _columnIndexOfSummary: Int = getColumnIndexOrThrow(_stmt, "summary")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfIsPinned: Int = getColumnIndexOrThrow(_stmt, "isPinned")
        val _columnIndexOfAudioPath: Int = getColumnIndexOrThrow(_stmt, "audioPath")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfIsTrashed: Int = getColumnIndexOrThrow(_stmt, "isTrashed")
        val _columnIndexOfOriginalRawText: Int = getColumnIndexOrThrow(_stmt, "originalRawText")
        val _columnIndexOfHighlightsInfo: Int = getColumnIndexOrThrow(_stmt, "highlightsInfo")
        val _columnIndexOfChatHistory: Int = getColumnIndexOrThrow(_stmt, "chatHistory")
        val _columnIndexOfColorSpans: Int = getColumnIndexOrThrow(_stmt, "colorSpans")
        val _columnIndexOfEmoji: Int = getColumnIndexOrThrow(_stmt, "emoji")
        val _columnIndexOfSpace: Int = getColumnIndexOrThrow(_stmt, "space")
        val _columnIndexOfFolderId: Int = getColumnIndexOrThrow(_stmt, "folderId")
        val _columnIndexOfCoverJson: Int = getColumnIndexOrThrow(_stmt, "coverJson")
        val _result: MutableList<NoteEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: NoteEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpRawText: String
          _tmpRawText = _stmt.getText(_columnIndexOfRawText)
          val _tmpSummary: String?
          if (_stmt.isNull(_columnIndexOfSummary)) {
            _tmpSummary = null
          } else {
            _tmpSummary = _stmt.getText(_columnIndexOfSummary)
          }
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpIsPinned: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPinned).toInt()
          _tmpIsPinned = _tmp != 0
          val _tmpAudioPath: String?
          if (_stmt.isNull(_columnIndexOfAudioPath)) {
            _tmpAudioPath = null
          } else {
            _tmpAudioPath = _stmt.getText(_columnIndexOfAudioPath)
          }
          val _tmpLabel: String?
          if (_stmt.isNull(_columnIndexOfLabel)) {
            _tmpLabel = null
          } else {
            _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          }
          val _tmpIsTrashed: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsTrashed).toInt()
          _tmpIsTrashed = _tmp_1 != 0
          val _tmpOriginalRawText: String?
          if (_stmt.isNull(_columnIndexOfOriginalRawText)) {
            _tmpOriginalRawText = null
          } else {
            _tmpOriginalRawText = _stmt.getText(_columnIndexOfOriginalRawText)
          }
          val _tmpHighlightsInfo: String?
          if (_stmt.isNull(_columnIndexOfHighlightsInfo)) {
            _tmpHighlightsInfo = null
          } else {
            _tmpHighlightsInfo = _stmt.getText(_columnIndexOfHighlightsInfo)
          }
          val _tmpChatHistory: String?
          if (_stmt.isNull(_columnIndexOfChatHistory)) {
            _tmpChatHistory = null
          } else {
            _tmpChatHistory = _stmt.getText(_columnIndexOfChatHistory)
          }
          val _tmpColorSpans: String?
          if (_stmt.isNull(_columnIndexOfColorSpans)) {
            _tmpColorSpans = null
          } else {
            _tmpColorSpans = _stmt.getText(_columnIndexOfColorSpans)
          }
          val _tmpEmoji: String?
          if (_stmt.isNull(_columnIndexOfEmoji)) {
            _tmpEmoji = null
          } else {
            _tmpEmoji = _stmt.getText(_columnIndexOfEmoji)
          }
          val _tmpSpace: String
          _tmpSpace = _stmt.getText(_columnIndexOfSpace)
          val _tmpFolderId: Long?
          if (_stmt.isNull(_columnIndexOfFolderId)) {
            _tmpFolderId = null
          } else {
            _tmpFolderId = _stmt.getLong(_columnIndexOfFolderId)
          }
          val _tmpCoverJson: String?
          if (_stmt.isNull(_columnIndexOfCoverJson)) {
            _tmpCoverJson = null
          } else {
            _tmpCoverJson = _stmt.getText(_columnIndexOfCoverJson)
          }
          _item =
              NoteEntity(_tmpId,_tmpTitle,_tmpRawText,_tmpSummary,_tmpTimestamp,_tmpCreatedAt,_tmpIsPinned,_tmpAudioPath,_tmpLabel,_tmpIsTrashed,_tmpOriginalRawText,_tmpHighlightsInfo,_tmpChatHistory,_tmpColorSpans,_tmpEmoji,_tmpSpace,_tmpFolderId,_tmpCoverJson)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getSystemNote(): Flow<NoteEntity?> {
    val _sql: String = "SELECT * FROM notes WHERE title = '[[BINOT_SYSTEM_LABELS]]' LIMIT 1"
    return createFlow(__db, false, arrayOf("notes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfRawText: Int = getColumnIndexOrThrow(_stmt, "rawText")
        val _columnIndexOfSummary: Int = getColumnIndexOrThrow(_stmt, "summary")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfIsPinned: Int = getColumnIndexOrThrow(_stmt, "isPinned")
        val _columnIndexOfAudioPath: Int = getColumnIndexOrThrow(_stmt, "audioPath")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfIsTrashed: Int = getColumnIndexOrThrow(_stmt, "isTrashed")
        val _columnIndexOfOriginalRawText: Int = getColumnIndexOrThrow(_stmt, "originalRawText")
        val _columnIndexOfHighlightsInfo: Int = getColumnIndexOrThrow(_stmt, "highlightsInfo")
        val _columnIndexOfChatHistory: Int = getColumnIndexOrThrow(_stmt, "chatHistory")
        val _columnIndexOfColorSpans: Int = getColumnIndexOrThrow(_stmt, "colorSpans")
        val _columnIndexOfEmoji: Int = getColumnIndexOrThrow(_stmt, "emoji")
        val _columnIndexOfSpace: Int = getColumnIndexOrThrow(_stmt, "space")
        val _columnIndexOfFolderId: Int = getColumnIndexOrThrow(_stmt, "folderId")
        val _columnIndexOfCoverJson: Int = getColumnIndexOrThrow(_stmt, "coverJson")
        val _result: NoteEntity?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpRawText: String
          _tmpRawText = _stmt.getText(_columnIndexOfRawText)
          val _tmpSummary: String?
          if (_stmt.isNull(_columnIndexOfSummary)) {
            _tmpSummary = null
          } else {
            _tmpSummary = _stmt.getText(_columnIndexOfSummary)
          }
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpIsPinned: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPinned).toInt()
          _tmpIsPinned = _tmp != 0
          val _tmpAudioPath: String?
          if (_stmt.isNull(_columnIndexOfAudioPath)) {
            _tmpAudioPath = null
          } else {
            _tmpAudioPath = _stmt.getText(_columnIndexOfAudioPath)
          }
          val _tmpLabel: String?
          if (_stmt.isNull(_columnIndexOfLabel)) {
            _tmpLabel = null
          } else {
            _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          }
          val _tmpIsTrashed: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsTrashed).toInt()
          _tmpIsTrashed = _tmp_1 != 0
          val _tmpOriginalRawText: String?
          if (_stmt.isNull(_columnIndexOfOriginalRawText)) {
            _tmpOriginalRawText = null
          } else {
            _tmpOriginalRawText = _stmt.getText(_columnIndexOfOriginalRawText)
          }
          val _tmpHighlightsInfo: String?
          if (_stmt.isNull(_columnIndexOfHighlightsInfo)) {
            _tmpHighlightsInfo = null
          } else {
            _tmpHighlightsInfo = _stmt.getText(_columnIndexOfHighlightsInfo)
          }
          val _tmpChatHistory: String?
          if (_stmt.isNull(_columnIndexOfChatHistory)) {
            _tmpChatHistory = null
          } else {
            _tmpChatHistory = _stmt.getText(_columnIndexOfChatHistory)
          }
          val _tmpColorSpans: String?
          if (_stmt.isNull(_columnIndexOfColorSpans)) {
            _tmpColorSpans = null
          } else {
            _tmpColorSpans = _stmt.getText(_columnIndexOfColorSpans)
          }
          val _tmpEmoji: String?
          if (_stmt.isNull(_columnIndexOfEmoji)) {
            _tmpEmoji = null
          } else {
            _tmpEmoji = _stmt.getText(_columnIndexOfEmoji)
          }
          val _tmpSpace: String
          _tmpSpace = _stmt.getText(_columnIndexOfSpace)
          val _tmpFolderId: Long?
          if (_stmt.isNull(_columnIndexOfFolderId)) {
            _tmpFolderId = null
          } else {
            _tmpFolderId = _stmt.getLong(_columnIndexOfFolderId)
          }
          val _tmpCoverJson: String?
          if (_stmt.isNull(_columnIndexOfCoverJson)) {
            _tmpCoverJson = null
          } else {
            _tmpCoverJson = _stmt.getText(_columnIndexOfCoverJson)
          }
          _result =
              NoteEntity(_tmpId,_tmpTitle,_tmpRawText,_tmpSummary,_tmpTimestamp,_tmpCreatedAt,_tmpIsPinned,_tmpAudioPath,_tmpLabel,_tmpIsTrashed,_tmpOriginalRawText,_tmpHighlightsInfo,_tmpChatHistory,_tmpColorSpans,_tmpEmoji,_tmpSpace,_tmpFolderId,_tmpCoverJson)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSystemNoteSync(): NoteEntity? {
    val _sql: String = "SELECT * FROM notes WHERE title = '[[BINOT_SYSTEM_LABELS]]' LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfRawText: Int = getColumnIndexOrThrow(_stmt, "rawText")
        val _columnIndexOfSummary: Int = getColumnIndexOrThrow(_stmt, "summary")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfIsPinned: Int = getColumnIndexOrThrow(_stmt, "isPinned")
        val _columnIndexOfAudioPath: Int = getColumnIndexOrThrow(_stmt, "audioPath")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfIsTrashed: Int = getColumnIndexOrThrow(_stmt, "isTrashed")
        val _columnIndexOfOriginalRawText: Int = getColumnIndexOrThrow(_stmt, "originalRawText")
        val _columnIndexOfHighlightsInfo: Int = getColumnIndexOrThrow(_stmt, "highlightsInfo")
        val _columnIndexOfChatHistory: Int = getColumnIndexOrThrow(_stmt, "chatHistory")
        val _columnIndexOfColorSpans: Int = getColumnIndexOrThrow(_stmt, "colorSpans")
        val _columnIndexOfEmoji: Int = getColumnIndexOrThrow(_stmt, "emoji")
        val _columnIndexOfSpace: Int = getColumnIndexOrThrow(_stmt, "space")
        val _columnIndexOfFolderId: Int = getColumnIndexOrThrow(_stmt, "folderId")
        val _columnIndexOfCoverJson: Int = getColumnIndexOrThrow(_stmt, "coverJson")
        val _result: NoteEntity?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpRawText: String
          _tmpRawText = _stmt.getText(_columnIndexOfRawText)
          val _tmpSummary: String?
          if (_stmt.isNull(_columnIndexOfSummary)) {
            _tmpSummary = null
          } else {
            _tmpSummary = _stmt.getText(_columnIndexOfSummary)
          }
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpIsPinned: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPinned).toInt()
          _tmpIsPinned = _tmp != 0
          val _tmpAudioPath: String?
          if (_stmt.isNull(_columnIndexOfAudioPath)) {
            _tmpAudioPath = null
          } else {
            _tmpAudioPath = _stmt.getText(_columnIndexOfAudioPath)
          }
          val _tmpLabel: String?
          if (_stmt.isNull(_columnIndexOfLabel)) {
            _tmpLabel = null
          } else {
            _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          }
          val _tmpIsTrashed: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsTrashed).toInt()
          _tmpIsTrashed = _tmp_1 != 0
          val _tmpOriginalRawText: String?
          if (_stmt.isNull(_columnIndexOfOriginalRawText)) {
            _tmpOriginalRawText = null
          } else {
            _tmpOriginalRawText = _stmt.getText(_columnIndexOfOriginalRawText)
          }
          val _tmpHighlightsInfo: String?
          if (_stmt.isNull(_columnIndexOfHighlightsInfo)) {
            _tmpHighlightsInfo = null
          } else {
            _tmpHighlightsInfo = _stmt.getText(_columnIndexOfHighlightsInfo)
          }
          val _tmpChatHistory: String?
          if (_stmt.isNull(_columnIndexOfChatHistory)) {
            _tmpChatHistory = null
          } else {
            _tmpChatHistory = _stmt.getText(_columnIndexOfChatHistory)
          }
          val _tmpColorSpans: String?
          if (_stmt.isNull(_columnIndexOfColorSpans)) {
            _tmpColorSpans = null
          } else {
            _tmpColorSpans = _stmt.getText(_columnIndexOfColorSpans)
          }
          val _tmpEmoji: String?
          if (_stmt.isNull(_columnIndexOfEmoji)) {
            _tmpEmoji = null
          } else {
            _tmpEmoji = _stmt.getText(_columnIndexOfEmoji)
          }
          val _tmpSpace: String
          _tmpSpace = _stmt.getText(_columnIndexOfSpace)
          val _tmpFolderId: Long?
          if (_stmt.isNull(_columnIndexOfFolderId)) {
            _tmpFolderId = null
          } else {
            _tmpFolderId = _stmt.getLong(_columnIndexOfFolderId)
          }
          val _tmpCoverJson: String?
          if (_stmt.isNull(_columnIndexOfCoverJson)) {
            _tmpCoverJson = null
          } else {
            _tmpCoverJson = _stmt.getText(_columnIndexOfCoverJson)
          }
          _result =
              NoteEntity(_tmpId,_tmpTitle,_tmpRawText,_tmpSummary,_tmpTimestamp,_tmpCreatedAt,_tmpIsPinned,_tmpAudioPath,_tmpLabel,_tmpIsTrashed,_tmpOriginalRawText,_tmpHighlightsInfo,_tmpChatHistory,_tmpColorSpans,_tmpEmoji,_tmpSpace,_tmpFolderId,_tmpCoverJson)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getAllLabelStrings(): Flow<List<String>> {
    val _sql: String =
        "SELECT label FROM notes WHERE isTrashed = 0 AND label IS NOT NULL AND label != '' AND title != '[[BINOT_SYSTEM_LABELS]]'"
    return createFlow(__db, false, arrayOf("notes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: MutableList<String> = mutableListOf()
        while (_stmt.step()) {
          val _item: String
          _item = _stmt.getText(0)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getNotesWithLabelSync(label: String): List<NoteEntity> {
    val _sql: String =
        "SELECT * FROM notes WHERE isTrashed = 0 AND label LIKE '%' || ? || '%' AND title != '[[BINOT_SYSTEM_LABELS]]'"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, label)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfRawText: Int = getColumnIndexOrThrow(_stmt, "rawText")
        val _columnIndexOfSummary: Int = getColumnIndexOrThrow(_stmt, "summary")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfIsPinned: Int = getColumnIndexOrThrow(_stmt, "isPinned")
        val _columnIndexOfAudioPath: Int = getColumnIndexOrThrow(_stmt, "audioPath")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfIsTrashed: Int = getColumnIndexOrThrow(_stmt, "isTrashed")
        val _columnIndexOfOriginalRawText: Int = getColumnIndexOrThrow(_stmt, "originalRawText")
        val _columnIndexOfHighlightsInfo: Int = getColumnIndexOrThrow(_stmt, "highlightsInfo")
        val _columnIndexOfChatHistory: Int = getColumnIndexOrThrow(_stmt, "chatHistory")
        val _columnIndexOfColorSpans: Int = getColumnIndexOrThrow(_stmt, "colorSpans")
        val _columnIndexOfEmoji: Int = getColumnIndexOrThrow(_stmt, "emoji")
        val _columnIndexOfSpace: Int = getColumnIndexOrThrow(_stmt, "space")
        val _columnIndexOfFolderId: Int = getColumnIndexOrThrow(_stmt, "folderId")
        val _columnIndexOfCoverJson: Int = getColumnIndexOrThrow(_stmt, "coverJson")
        val _result: MutableList<NoteEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: NoteEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpRawText: String
          _tmpRawText = _stmt.getText(_columnIndexOfRawText)
          val _tmpSummary: String?
          if (_stmt.isNull(_columnIndexOfSummary)) {
            _tmpSummary = null
          } else {
            _tmpSummary = _stmt.getText(_columnIndexOfSummary)
          }
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpIsPinned: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPinned).toInt()
          _tmpIsPinned = _tmp != 0
          val _tmpAudioPath: String?
          if (_stmt.isNull(_columnIndexOfAudioPath)) {
            _tmpAudioPath = null
          } else {
            _tmpAudioPath = _stmt.getText(_columnIndexOfAudioPath)
          }
          val _tmpLabel: String?
          if (_stmt.isNull(_columnIndexOfLabel)) {
            _tmpLabel = null
          } else {
            _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          }
          val _tmpIsTrashed: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsTrashed).toInt()
          _tmpIsTrashed = _tmp_1 != 0
          val _tmpOriginalRawText: String?
          if (_stmt.isNull(_columnIndexOfOriginalRawText)) {
            _tmpOriginalRawText = null
          } else {
            _tmpOriginalRawText = _stmt.getText(_columnIndexOfOriginalRawText)
          }
          val _tmpHighlightsInfo: String?
          if (_stmt.isNull(_columnIndexOfHighlightsInfo)) {
            _tmpHighlightsInfo = null
          } else {
            _tmpHighlightsInfo = _stmt.getText(_columnIndexOfHighlightsInfo)
          }
          val _tmpChatHistory: String?
          if (_stmt.isNull(_columnIndexOfChatHistory)) {
            _tmpChatHistory = null
          } else {
            _tmpChatHistory = _stmt.getText(_columnIndexOfChatHistory)
          }
          val _tmpColorSpans: String?
          if (_stmt.isNull(_columnIndexOfColorSpans)) {
            _tmpColorSpans = null
          } else {
            _tmpColorSpans = _stmt.getText(_columnIndexOfColorSpans)
          }
          val _tmpEmoji: String?
          if (_stmt.isNull(_columnIndexOfEmoji)) {
            _tmpEmoji = null
          } else {
            _tmpEmoji = _stmt.getText(_columnIndexOfEmoji)
          }
          val _tmpSpace: String
          _tmpSpace = _stmt.getText(_columnIndexOfSpace)
          val _tmpFolderId: Long?
          if (_stmt.isNull(_columnIndexOfFolderId)) {
            _tmpFolderId = null
          } else {
            _tmpFolderId = _stmt.getLong(_columnIndexOfFolderId)
          }
          val _tmpCoverJson: String?
          if (_stmt.isNull(_columnIndexOfCoverJson)) {
            _tmpCoverJson = null
          } else {
            _tmpCoverJson = _stmt.getText(_columnIndexOfCoverJson)
          }
          _item =
              NoteEntity(_tmpId,_tmpTitle,_tmpRawText,_tmpSummary,_tmpTimestamp,_tmpCreatedAt,_tmpIsPinned,_tmpAudioPath,_tmpLabel,_tmpIsTrashed,_tmpOriginalRawText,_tmpHighlightsInfo,_tmpChatHistory,_tmpColorSpans,_tmpEmoji,_tmpSpace,_tmpFolderId,_tmpCoverJson)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllNotesSync(): List<NoteEntity> {
    val _sql: String = "SELECT * FROM notes WHERE isTrashed = 0"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfRawText: Int = getColumnIndexOrThrow(_stmt, "rawText")
        val _columnIndexOfSummary: Int = getColumnIndexOrThrow(_stmt, "summary")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfIsPinned: Int = getColumnIndexOrThrow(_stmt, "isPinned")
        val _columnIndexOfAudioPath: Int = getColumnIndexOrThrow(_stmt, "audioPath")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfIsTrashed: Int = getColumnIndexOrThrow(_stmt, "isTrashed")
        val _columnIndexOfOriginalRawText: Int = getColumnIndexOrThrow(_stmt, "originalRawText")
        val _columnIndexOfHighlightsInfo: Int = getColumnIndexOrThrow(_stmt, "highlightsInfo")
        val _columnIndexOfChatHistory: Int = getColumnIndexOrThrow(_stmt, "chatHistory")
        val _columnIndexOfColorSpans: Int = getColumnIndexOrThrow(_stmt, "colorSpans")
        val _columnIndexOfEmoji: Int = getColumnIndexOrThrow(_stmt, "emoji")
        val _columnIndexOfSpace: Int = getColumnIndexOrThrow(_stmt, "space")
        val _columnIndexOfFolderId: Int = getColumnIndexOrThrow(_stmt, "folderId")
        val _columnIndexOfCoverJson: Int = getColumnIndexOrThrow(_stmt, "coverJson")
        val _result: MutableList<NoteEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: NoteEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpRawText: String
          _tmpRawText = _stmt.getText(_columnIndexOfRawText)
          val _tmpSummary: String?
          if (_stmt.isNull(_columnIndexOfSummary)) {
            _tmpSummary = null
          } else {
            _tmpSummary = _stmt.getText(_columnIndexOfSummary)
          }
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpIsPinned: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPinned).toInt()
          _tmpIsPinned = _tmp != 0
          val _tmpAudioPath: String?
          if (_stmt.isNull(_columnIndexOfAudioPath)) {
            _tmpAudioPath = null
          } else {
            _tmpAudioPath = _stmt.getText(_columnIndexOfAudioPath)
          }
          val _tmpLabel: String?
          if (_stmt.isNull(_columnIndexOfLabel)) {
            _tmpLabel = null
          } else {
            _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          }
          val _tmpIsTrashed: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsTrashed).toInt()
          _tmpIsTrashed = _tmp_1 != 0
          val _tmpOriginalRawText: String?
          if (_stmt.isNull(_columnIndexOfOriginalRawText)) {
            _tmpOriginalRawText = null
          } else {
            _tmpOriginalRawText = _stmt.getText(_columnIndexOfOriginalRawText)
          }
          val _tmpHighlightsInfo: String?
          if (_stmt.isNull(_columnIndexOfHighlightsInfo)) {
            _tmpHighlightsInfo = null
          } else {
            _tmpHighlightsInfo = _stmt.getText(_columnIndexOfHighlightsInfo)
          }
          val _tmpChatHistory: String?
          if (_stmt.isNull(_columnIndexOfChatHistory)) {
            _tmpChatHistory = null
          } else {
            _tmpChatHistory = _stmt.getText(_columnIndexOfChatHistory)
          }
          val _tmpColorSpans: String?
          if (_stmt.isNull(_columnIndexOfColorSpans)) {
            _tmpColorSpans = null
          } else {
            _tmpColorSpans = _stmt.getText(_columnIndexOfColorSpans)
          }
          val _tmpEmoji: String?
          if (_stmt.isNull(_columnIndexOfEmoji)) {
            _tmpEmoji = null
          } else {
            _tmpEmoji = _stmt.getText(_columnIndexOfEmoji)
          }
          val _tmpSpace: String
          _tmpSpace = _stmt.getText(_columnIndexOfSpace)
          val _tmpFolderId: Long?
          if (_stmt.isNull(_columnIndexOfFolderId)) {
            _tmpFolderId = null
          } else {
            _tmpFolderId = _stmt.getLong(_columnIndexOfFolderId)
          }
          val _tmpCoverJson: String?
          if (_stmt.isNull(_columnIndexOfCoverJson)) {
            _tmpCoverJson = null
          } else {
            _tmpCoverJson = _stmt.getText(_columnIndexOfCoverJson)
          }
          _item =
              NoteEntity(_tmpId,_tmpTitle,_tmpRawText,_tmpSummary,_tmpTimestamp,_tmpCreatedAt,_tmpIsPinned,_tmpAudioPath,_tmpLabel,_tmpIsTrashed,_tmpOriginalRawText,_tmpHighlightsInfo,_tmpChatHistory,_tmpColorSpans,_tmpEmoji,_tmpSpace,_tmpFolderId,_tmpCoverJson)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getNoteById(id: Int): NoteEntity? {
    val _sql: String = "SELECT * FROM notes WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfRawText: Int = getColumnIndexOrThrow(_stmt, "rawText")
        val _columnIndexOfSummary: Int = getColumnIndexOrThrow(_stmt, "summary")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfIsPinned: Int = getColumnIndexOrThrow(_stmt, "isPinned")
        val _columnIndexOfAudioPath: Int = getColumnIndexOrThrow(_stmt, "audioPath")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfIsTrashed: Int = getColumnIndexOrThrow(_stmt, "isTrashed")
        val _columnIndexOfOriginalRawText: Int = getColumnIndexOrThrow(_stmt, "originalRawText")
        val _columnIndexOfHighlightsInfo: Int = getColumnIndexOrThrow(_stmt, "highlightsInfo")
        val _columnIndexOfChatHistory: Int = getColumnIndexOrThrow(_stmt, "chatHistory")
        val _columnIndexOfColorSpans: Int = getColumnIndexOrThrow(_stmt, "colorSpans")
        val _columnIndexOfEmoji: Int = getColumnIndexOrThrow(_stmt, "emoji")
        val _columnIndexOfSpace: Int = getColumnIndexOrThrow(_stmt, "space")
        val _columnIndexOfFolderId: Int = getColumnIndexOrThrow(_stmt, "folderId")
        val _columnIndexOfCoverJson: Int = getColumnIndexOrThrow(_stmt, "coverJson")
        val _result: NoteEntity?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpRawText: String
          _tmpRawText = _stmt.getText(_columnIndexOfRawText)
          val _tmpSummary: String?
          if (_stmt.isNull(_columnIndexOfSummary)) {
            _tmpSummary = null
          } else {
            _tmpSummary = _stmt.getText(_columnIndexOfSummary)
          }
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpIsPinned: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPinned).toInt()
          _tmpIsPinned = _tmp != 0
          val _tmpAudioPath: String?
          if (_stmt.isNull(_columnIndexOfAudioPath)) {
            _tmpAudioPath = null
          } else {
            _tmpAudioPath = _stmt.getText(_columnIndexOfAudioPath)
          }
          val _tmpLabel: String?
          if (_stmt.isNull(_columnIndexOfLabel)) {
            _tmpLabel = null
          } else {
            _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          }
          val _tmpIsTrashed: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsTrashed).toInt()
          _tmpIsTrashed = _tmp_1 != 0
          val _tmpOriginalRawText: String?
          if (_stmt.isNull(_columnIndexOfOriginalRawText)) {
            _tmpOriginalRawText = null
          } else {
            _tmpOriginalRawText = _stmt.getText(_columnIndexOfOriginalRawText)
          }
          val _tmpHighlightsInfo: String?
          if (_stmt.isNull(_columnIndexOfHighlightsInfo)) {
            _tmpHighlightsInfo = null
          } else {
            _tmpHighlightsInfo = _stmt.getText(_columnIndexOfHighlightsInfo)
          }
          val _tmpChatHistory: String?
          if (_stmt.isNull(_columnIndexOfChatHistory)) {
            _tmpChatHistory = null
          } else {
            _tmpChatHistory = _stmt.getText(_columnIndexOfChatHistory)
          }
          val _tmpColorSpans: String?
          if (_stmt.isNull(_columnIndexOfColorSpans)) {
            _tmpColorSpans = null
          } else {
            _tmpColorSpans = _stmt.getText(_columnIndexOfColorSpans)
          }
          val _tmpEmoji: String?
          if (_stmt.isNull(_columnIndexOfEmoji)) {
            _tmpEmoji = null
          } else {
            _tmpEmoji = _stmt.getText(_columnIndexOfEmoji)
          }
          val _tmpSpace: String
          _tmpSpace = _stmt.getText(_columnIndexOfSpace)
          val _tmpFolderId: Long?
          if (_stmt.isNull(_columnIndexOfFolderId)) {
            _tmpFolderId = null
          } else {
            _tmpFolderId = _stmt.getLong(_columnIndexOfFolderId)
          }
          val _tmpCoverJson: String?
          if (_stmt.isNull(_columnIndexOfCoverJson)) {
            _tmpCoverJson = null
          } else {
            _tmpCoverJson = _stmt.getText(_columnIndexOfCoverJson)
          }
          _result =
              NoteEntity(_tmpId,_tmpTitle,_tmpRawText,_tmpSummary,_tmpTimestamp,_tmpCreatedAt,_tmpIsPinned,_tmpAudioPath,_tmpLabel,_tmpIsTrashed,_tmpOriginalRawText,_tmpHighlightsInfo,_tmpChatHistory,_tmpColorSpans,_tmpEmoji,_tmpSpace,_tmpFolderId,_tmpCoverJson)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteAllNotes() {
    val _sql: String = "DELETE FROM notes"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun emptyTrash() {
    val _sql: String = "DELETE FROM notes WHERE isTrashed = 1"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteNoteById(id: Int) {
    val _sql: String = "DELETE FROM notes WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id.toLong())
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun resetAllSummaries() {
    val _sql: String = "UPDATE notes SET summary = null WHERE summary IS NOT NULL"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateNoteEmoji(noteId: Int, emoji: String?) {
    val _sql: String = "UPDATE notes SET emoji = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        if (emoji == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, emoji)
        }
        _argIndex = 2
        _stmt.bindLong(_argIndex, noteId.toLong())
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
