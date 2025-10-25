package com.myapplication.app.features.dollar.data.database

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppRoomDatabaseMigrationTest {

    private val TEST_DB = "migration-test"

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppRoomDatabase::class.java.canonicalName,
        FrameworkSQLiteOpenHelperFactory()
    )

    /**
     * Prueba la migración de la base de datos de la versión 1 → 2.
     * Verifica que la columna 'popularity' se haya agregado correctamente.
     */
    @Test
    fun migrate1To2() = runTest {
        // 1️⃣ Crear base de datos versión 1 con la estructura previa
        var db = helper.createDatabase(TEST_DB, 1).apply {
            execSQL(
                """
                CREATE TABLE IF NOT EXISTS movies (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    title TEXT,
                    description TEXT
                )
                """.trimIndent()
            )
            execSQL("INSERT INTO movies (title, description) VALUES ('Matrix', 'Classic movie')")
            close()
        }

        // 2️⃣ Ejecutar la migración real
        db = helper.runMigrationsAndValidate(
            TEST_DB,
            2,
            true,
            MIGRATION_1_2
        )

        // 3️⃣ Validar existencia de la nueva columna
        val cursor = db.query("SELECT * FROM movies")
        val hasPopularity = cursor.columnNames.contains("popularity")

        assert(hasPopularity) {
            "❌ La columna 'popularity' no fue creada correctamente durante la migración"
        }

        cursor.close()
    }
}
