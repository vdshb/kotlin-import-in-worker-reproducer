package com.example

actual fun sqlite3Test(): List<Sqlite3Test> {
    return listOf(NativeSqlite3Test())
}