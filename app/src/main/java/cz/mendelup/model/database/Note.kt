package cz.mendelup.model.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) 
    val id: Long = 0,
    
    @ColumnInfo(name = "note_text")
    val text: String,
    
    @ColumnInfo(name = "creation_date")
    val creationDate: Date = Date()
)
