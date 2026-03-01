package com.example

import com.example.generated.sqlite3.SQLITE_OK

class NativeSqlite3Test : Sqlite3Test {

    override suspend fun test() {
        val sqliteValue = SQLITE_OK
        println(sqliteValue)
    }

}