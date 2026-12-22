package com.obinot.app.`data`

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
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
public class LabelDao_Impl(
  __db: RoomDatabase,
) : LabelDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfLabelEntity: EntityInsertAdapter<LabelEntity>

  private val __insertAdapterOfLabelEntity_1: EntityInsertAdapter<LabelEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfLabelEntity = object : EntityInsertAdapter<LabelEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR IGNORE INTO `labels` (`name`,`colorHex`,`createdAt`) VALUES (?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: LabelEntity) {
        statement.bindText(1, entity.name)
        statement.bindText(2, entity.colorHex)
        statement.bindLong(3, entity.createdAt)
      }
    }
    this.__insertAdapterOfLabelEntity_1 = object : EntityInsertAdapter<LabelEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `labels` (`name`,`colorHex`,`createdAt`) VALUES (?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: LabelEntity) {
        statement.bindText(1, entity.name)
        statement.bindText(2, entity.colorHex)
        statement.bindLong(3, entity.createdAt)
      }
    }
  }

  public override suspend fun insertIgnore(label: LabelEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfLabelEntity.insert(_connection, label)
  }

  public override suspend fun upsert(label: LabelEntity): Unit = performSuspending(__db, false,
      true) { _connection ->
    __insertAdapterOfLabelEntity_1.insert(_connection, label)
  }

  public override fun getAllLabels(): Flow<List<LabelEntity>> {
    val _sql: String = "SELECT * FROM labels ORDER BY name COLLATE NOCASE ASC"
    return createFlow(__db, false, arrayOf("labels")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<LabelEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: LabelEntity
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpColorHex: String
          _tmpColorHex = _stmt.getText(_columnIndexOfColorHex)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = LabelEntity(_tmpName,_tmpColorHex,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllLabelsSync(): List<LabelEntity> {
    val _sql: String = "SELECT * FROM labels ORDER BY name COLLATE NOCASE ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<LabelEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: LabelEntity
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpColorHex: String
          _tmpColorHex = _stmt.getText(_columnIndexOfColorHex)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = LabelEntity(_tmpName,_tmpColorHex,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getLabel(name: String): LabelEntity? {
    val _sql: String = "SELECT * FROM labels WHERE name = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, name)
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: LabelEntity?
        if (_stmt.step()) {
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpColorHex: String
          _tmpColorHex = _stmt.getText(_columnIndexOfColorHex)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _result = LabelEntity(_tmpName,_tmpColorHex,_tmpCreatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun count(): Int {
    val _sql: String = "SELECT COUNT(*) FROM labels"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateColor(name: String, colorHex: String) {
    val _sql: String = "UPDATE labels SET colorHex = ? WHERE name = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, colorHex)
        _argIndex = 2
        _stmt.bindText(_argIndex, name)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun renameLabel(oldName: String, newName: String) {
    val _sql: String = "UPDATE labels SET name = ? WHERE name = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, newName)
        _argIndex = 2
        _stmt.bindText(_argIndex, oldName)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteLabel(name: String) {
    val _sql: String = "DELETE FROM labels WHERE name = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, name)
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
