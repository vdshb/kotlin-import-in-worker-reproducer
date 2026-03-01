package com.example

import kotlinx.coroutines.delay
import org.w3c.dom.MODULE
import org.w3c.dom.MessageEvent
import org.w3c.dom.Worker
import org.w3c.dom.WorkerOptions
import org.w3c.dom.WorkerType

class WorkerSqlite3Test : Sqlite3Test {

    val worker = Worker("worker.js", js("{ type: 'module' }"))

    var result = ""

    init {
        worker.onmessage = { event: MessageEvent ->
            result = event.data.toString()
        }
    }

    override suspend fun test() {
        while (result.isEmpty()) {
            delay(100)
        }
        println(result)
        worker.terminate()
    }

}
