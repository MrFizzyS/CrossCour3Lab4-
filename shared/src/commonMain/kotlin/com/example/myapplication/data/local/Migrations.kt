package com.example.myapplication.data.local

import androidx.room3.RenameColumn
import androidx.room3.migration.AutoMigrationSpec
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

@RenameColumn(
    tableName = "users",
    fromColumnName = "name",
    toColumnName = "displayName"
)
class Migration2To3 : AutoMigrationSpec

val MIGRATION_3_4 = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE `todo_meta_backup` AS SELECT * FROM `todo_meta`")

        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `todos_new` (" +
                    "`id` INTEGER NOT NULL, `title` TEXT NOT NULL, " +
                    "`status` TEXT NOT NULL, `userId` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`id`), " +
                    "FOREIGN KEY(`userId`) REFERENCES `users`(`userId`) " +
                    "ON UPDATE NO ACTION ON DELETE CASCADE )"
        )

        connection.execSQL(
            "INSERT INTO `todos_new` (`id`, `title`, `status`, `userId`) " +
                    "SELECT `id`, `title`, " +
                    "CASE WHEN `completed` = 1 THEN 'DONE' ELSE 'OPEN' END, " +
                    "`userId` FROM `todos`"
        )

        connection.execSQL("DROP TABLE `todos`")
        connection.execSQL("ALTER TABLE `todos_new` RENAME TO `todos`")

        connection.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_todos_userId` ON `todos` (`userId`)"
        )

        connection.execSQL("DELETE FROM `todo_meta`")
        connection.execSQL("INSERT INTO `todo_meta` SELECT * FROM `todo_meta_backup`")
        connection.execSQL("DROP TABLE `todo_meta_backup`")
    }
}