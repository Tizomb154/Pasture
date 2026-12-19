package com.farm.cattlemanager.core.drive

import com.farm.cattlemanager.core.database.entity.*
import com.opencsv.CSVWriter
import com.opencsv.CSVReader
import com.opencsv.CSVReaderBuilder
import com.opencsv.bean.CsvToBean
import com.opencsv.bean.CsvToBeanBuilder
import com.opencsv.bean.HeaderColumnNameMappingStrategy
import com.opencsv.bean.StatefulBeanToCsv
import com.opencsv.bean.StatefulBeanToCsvBuilder
import kotlinx.coroutines.tasks.await
import java.io.StringWriter
import java.io.StringReader
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.time.format.DateTimeFormatter
import java.time.Instant
import java.time.ZoneOffset

interface CsvBackupRepository {
    suspend fun exportAnimals(animals: List<AnimalEntity>): String
    suspend fun exportEvents(events: List<EventEntity>): String
    suspend fun exportMilkLogs(milkLogs: List<MilkLogEntity>): String
    suspend fun exportReproCycles(reproCycles: List<ReproCycleEntity>): String
    suspend fun exportIngredients(ingredients: List<IngredientEntity>): String
    suspend fun exportStockLedger(stockLedger: List<StockLedgerEntity>): String
    suspend fun exportRecipes(recipes: List<RecipeEntity>): String
    suspend fun exportAll(animals: List<AnimalEntity>, events: List<EventEntity>, milkLogs: List<MilkLogEntity>,
                          reproCycles: List<ReproCycleEntity>, ingredients: List<IngredientEntity>,
                          stockLedger: List<StockLedgerEntity>, recipes: List<RecipeEntity>): Map<String, String>

    // Restore
    suspend fun importAnimals(csv: String): List<AnimalEntity>
    suspend fun importEvents(csv: String): List<EventEntity>
    suspend fun importMilkLogs(csv: String): List<MilkLogEntity>
    suspend fun importReproCycles(csv: String): List<ReproCycleEntity>
    suspend fun importIngredients(csv: String): List<IngredientEntity>
    suspend fun importStockLedger(csv: String): List<StockLedgerEntity>
    suspend fun importRecipes(csv: String): List<RecipeEntity>
}

class DefaultCsvBackupRepository : CsvBackupRepository {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'").withZone(ZoneOffset.UTC)

    private fun <T> writeCsv(beans: List<T>, clazz: Class<T>): String {
        val stringWriter = StringWriter()
        val csvWriter = CSVWriter(stringWriter)
        if (beans.isEmpty()) {
            // Write headers only for empty list using the provided class
            val strategy = HeaderColumnNameMappingStrategy<T>()
            strategy.type = clazz
            val beanToCsv = StatefulBeanToCsvBuilder<T>(csvWriter)
                .withMappingStrategy(strategy)
                .build()
            beanToCsv.write(emptyList())
            csvWriter.close()
            return stringWriter.toString()
        }
        val strategy = HeaderColumnNameMappingStrategy<T>()
        strategy.type = clazz
        val beanToCsv = StatefulBeanToCsvBuilder<T>(csvWriter)
            .withMappingStrategy(strategy)
            .build()
        beanToCsv.write(beans)
        csvWriter.close()
        return stringWriter.toString()
    }

    private fun <T> readCsv(csv: String, clazz: Class<T>): List<T> {
        val reader = CSVReaderBuilder(StringReader(csv)).withSkipLines(0).build()
        val strategy = HeaderColumnNameMappingStrategy<T>()
        strategy.type = clazz
        val csvToBean = CsvToBeanBuilder<T>(reader)
            .withMappingStrategy(strategy)
            .build()
        return csvToBean.parse()
    }

    override suspend fun exportAnimals(animals: List<AnimalEntity>): String = writeCsv(animals, AnimalEntity::class.java)

    override suspend fun exportEvents(events: List<EventEntity>): String = writeCsv(events, EventEntity::class.java)

    override suspend fun exportMilkLogs(milkLogs: List<MilkLogEntity>): String = writeCsv(milkLogs, MilkLogEntity::class.java)

    override suspend fun exportReproCycles(reproCycles: List<ReproCycleEntity>): String = writeCsv(reproCycles, ReproCycleEntity::class.java)

    override suspend fun exportIngredients(ingredients: List<IngredientEntity>): String = writeCsv(ingredients, IngredientEntity::class.java)

    override suspend fun exportStockLedger(stockLedger: List<StockLedgerEntity>): String = writeCsv(stockLedger, StockLedgerEntity::class.java)

    override suspend fun exportRecipes(recipes: List<RecipeEntity>): String = writeCsv(recipes, RecipeEntity::class.java)

    override suspend fun exportAll(animals: List<AnimalEntity>, events: List<EventEntity>, milkLogs: List<MilkLogEntity>,
                           reproCycles: List<ReproCycleEntity>, ingredients: List<IngredientEntity>,
                           stockLedger: List<StockLedgerEntity>, recipes: List<RecipeEntity>): Map<String, String> {
        return mapOf(
            "animals.csv" to writeCsv(animals, AnimalEntity::class.java),
            "events.csv" to writeCsv(events, EventEntity::class.java),
            "milk_logs.csv" to writeCsv(milkLogs, MilkLogEntity::class.java),
            "repro_cycles.csv" to writeCsv(reproCycles, ReproCycleEntity::class.java),
            "ingredients.csv" to writeCsv(ingredients, IngredientEntity::class.java),
            "stock_ledger.csv" to writeCsv(stockLedger, StockLedgerEntity::class.java),
            "recipes.csv" to writeCsv(recipes, RecipeEntity::class.java)
        )
    }

    override suspend fun importAnimals(csv: String): List<AnimalEntity> = readCsv(csv, AnimalEntity::class.java)

    override suspend fun importEvents(csv: String): List<EventEntity> = readCsv(csv, EventEntity::class.java)

    override suspend fun importMilkLogs(csv: String): List<MilkLogEntity> = readCsv(csv, MilkLogEntity::class.java)

    override suspend fun importReproCycles(csv: String): List<ReproCycleEntity> = readCsv(csv, ReproCycleEntity::class.java)

    override suspend fun importIngredients(csv: String): List<IngredientEntity> = readCsv(csv, IngredientEntity::class.java)

    override suspend fun importStockLedger(csv: String): List<StockLedgerEntity> = readCsv(csv, StockLedgerEntity::class.java)

    override suspend fun importRecipes(csv: String): List<RecipeEntity> = readCsv(csv, RecipeEntity::class.java)
}