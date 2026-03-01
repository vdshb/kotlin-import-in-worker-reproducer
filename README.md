Run test and it fails:

```bash
./gradlew clean jsBrowserTest
```

--------------------------

It actually runs `WorkerSqlite3Test::test` after `CurrentThreadSqlite3Test::test`.

`CurrentThreadSqlite3Test::test` runs smoothly without errors.

`WorkerSqlite3Test::test` tries to start `worker.js` inside and FAILS on first line of `worker.js`:

```js
import sqlite3InitModule from "./@sqlite.org/sqlite-wasm/dist/index.mjs"
//import sqlite3InitModule from "./@sqlite.org/sqlite-wasm"               // Tried as well. No success.
//import sqlite3InitModule from "@sqlite.org/sqlite-wasm/dist/index.mjs"  // Tried as well. No success.
//import sqlite3InitModule from "@sqlite.org/sqlite-wasm"                 // Tried as well. No success.
```

NOTE: To check, that exception is in exact first line of `worker.js` you can change the content of `worker.js` with `postMessage("SUCCESS 0");`. After that `jsBrowserTest` task will succeed.

At the same time import:

```kotlin
@JsModule("@sqlite.org/sqlite-wasm")
@JsNonModule
external fun sqlite3InitModule(): Promise<dynamic>
```

works fine in main thread (`CurrentThreadSqlite3Test::test`).