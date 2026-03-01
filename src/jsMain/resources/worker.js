import sqlite3InitModule from "./@sqlite.org/sqlite-wasm/dist/index.mjs"

sqlite3InitModule({ print: console.log, printErr: console.error })
    .then((preparedApi) => {
        postMessage("SUCCESS " + preparedApi.capi.SQLITE_OK);
    })
    .catch((e) => {
        postMessage("FAILURE");
        console.log("Sqlite3 initialization failed. Exception: " + e.toString());
    });
