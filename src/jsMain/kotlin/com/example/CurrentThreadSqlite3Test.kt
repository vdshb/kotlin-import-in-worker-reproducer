package com.example

import kotlinx.coroutines.await
import kotlin.js.Promise

@JsModule("@sqlite.org/sqlite-wasm")
@JsNonModule
external fun sqlite3InitModule(): Promise<dynamic>

class CurrentThreadSqlite3Test : Sqlite3Test {

    override suspend fun test() {
        val api = sqlite3InitModule().await()
        val sqliteValue = js("api.capi.SQLITE_OK")
        println(sqliteValue)
    }

}
