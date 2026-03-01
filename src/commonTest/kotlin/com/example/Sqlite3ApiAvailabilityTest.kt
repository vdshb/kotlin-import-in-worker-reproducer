package com.example

import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class Sqlite3ApiAvailabilityTest {

    @Test
    fun should_find_sqlite3_api() = runTest {
        val tests = sqlite3Test()
        tests[0].test()               // works fine         (based on target runs NativeSqlite3Test::test or CurrentThreadSqlite3Test::test)
        tests.getOrNull(1)?.test()    // fails on JS target (runs WorkerSqlite3Test::test on JS target and does nothing on Native target)
    }

}