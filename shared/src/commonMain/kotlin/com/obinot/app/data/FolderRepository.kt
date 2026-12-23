package com.obinot.app.data

class FolderRepository(private val folderDao: FolderDao) {
    val allFolders = folderDao.allFolders()

    suspend fun create(name: String): Long =
        folderDao.insert(FolderEntity(name = name.trim()))

    suspend fun rename(folder: FolderEntity, newName: String) =
        folderDao.update(folder.copy(name = newName.trim()))

    suspend fun delete(id: Long) {
        folderDao.clearFolderFromNotes(id)
        folderDao.deleteById(id)
    }
}
