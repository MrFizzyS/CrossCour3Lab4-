package com.example.myapplication.data.local

import androidx.room3.RenameColumn
import androidx.room3.migration.AutoMigrationSpec

@RenameColumn(
    tableName = "users",
    fromColumnName = "name",
    toColumnName = "displayName"
)
class Migration2To3 : AutoMigrationSpec