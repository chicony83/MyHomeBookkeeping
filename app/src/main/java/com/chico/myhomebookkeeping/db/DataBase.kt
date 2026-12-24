package com.chico.myhomebookkeeping.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.chico.myhomebookkeeping.db.dao.*
import com.chico.myhomebookkeeping.db.entity.*
import com.chico.myhomebookkeeping.domain.DefaultBelarusianLatinNames
import com.chico.myhomebookkeeping.domain.DefaultBelarusianNames
import com.chico.myhomebookkeeping.domain.DefaultGermanNames
import com.chico.myhomebookkeeping.domain.DefaultPolishNames

const val DATABASE_SCHEMA_VERSION = 18

@Database(
    entities = [
        CashAccount::class,
        Categories::class,
        Currencies::class,
        MoneyMovement::class,
        FastPayments::class,
//        Icons::class,
        ParentCategories::class,
        IconsResource::class,
        IconCategory::class,
        PaymentType::class,
        Event::class,
        PaymentEvent::class,
        PaymentDraft::class
    ],
    version = DATABASE_SCHEMA_VERSION,
    exportSchema = true,
)
abstract class RoomDataBase : RoomDatabase() {
    abstract fun cashAccountDao(): CashAccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun currenciesDao(): CurrenciesDao
    abstract fun moneyMovementDao(): MoneyMovementDao
    abstract fun paymentDraftDao(): PaymentDraftDao
    abstract fun fastPaymentsDao(): FastPaymentsDao
    abstract fun eventDao(): EventDao

    //    abstract fun iconsDao(): IconsDao
    abstract fun parentCategoriesDao(): ParentCategoriesDao
    abstract fun iconResourcesDao(): IconResourcesDao
    abstract fun iconCategoryDao(): IconCategoryDao
}

object dataBase {
    fun getDataBase(ctx: Context) =
        Room.databaseBuilder(
            ctx,
            RoomDataBase::class.java,
            "DataBase"
        )
            .addMigrations(migration_1_to_2)
            .addMigrations(migration_2_to_3)
            .addMigrations(migration_3_to_4)
            .addMigrations(migration_4_to_5)
            .addMigrations(migration_5_to_6)
            .addMigrations(migration_6_to_7)
            .addMigrations(migration_7_to_8)
            .addMigrations(migration_8_to_9)
            .addMigrations(migration_9_to_10)
            .addMigrations(migration_10_to_11)
            .addMigrations(migration_11_to_12)
            .addMigrations(migration_12_to_13)
            .addMigrations(migration_13_to_14)
            .addMigrations(migration_14_to_15)
            .addMigrations(migration_15_to_16)
            .addMigrations(migration_16_to_17)
            .addMigrations(migration_17_to_18)
            .addCallback(seedPaymentTypesOnCreate)
            .build()
}

private object migration_17_to_18 : Migration(17, 18) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE `cash_account_table` ADD COLUMN `icon_key` TEXT")
    }
}

private object migration_16_to_17 : Migration(16, 17) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            "CREATE TABLE IF NOT EXISTS `payment_draft_table` (" +
                "`time_stamp` INTEGER, " +
                "`cash_account` INTEGER, " +
                "`currency` INTEGER, " +
                "`category` INTEGER, " +
                "`payment_type_id` INTEGER, " +
                "`amount` REAL, " +
                "`description` TEXT, " +
                "`transfer_group_id` INTEGER, " +
                "`transfer_direction` INTEGER, " +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT" +
                ")"
        )
    }
}

private object migration_15_to_16 : Migration(15, 16) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("CREATE TABLE IF NOT EXISTS `event_table` (`event_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `icon_key` TEXT NOT NULL, `start_time` INTEGER, `end_time` INTEGER, `auto_assign` INTEGER NOT NULL, `comment` TEXT NOT NULL, `coordinates` TEXT)")
        database.execSQL("CREATE TABLE IF NOT EXISTS `payment_event_table` (`payment_id` INTEGER NOT NULL, `event_id` INTEGER NOT NULL, PRIMARY KEY(`payment_id`, `event_id`), FOREIGN KEY(`payment_id`) REFERENCES `money_moving_table`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(`event_id`) REFERENCES `event_table`(`event_id`) ON UPDATE NO ACTION ON DELETE CASCADE)")
        database.execSQL("CREATE INDEX IF NOT EXISTS `index_payment_event_table_payment_id` ON `payment_event_table` (`payment_id`)")
        database.execSQL("CREATE INDEX IF NOT EXISTS `index_payment_event_table_event_id` ON `payment_event_table` (`event_id`)")
    }
}

private object migration_1_to_2 : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("CREATE TABLE IF NOT EXISTS 'fast_payments_table' ('id' INTEGER , 'icon' INTEGER, 'name_fast_payment' TEXT NOT NULL,'rating' INTEGER NOT NULL, 'cash_account' INTEGER NOT NULL, 'currency' INTEGER NOT NULL, 'category' INTEGER NOT NULL, 'amount' REAL,'description' TEXT, PRIMARY KEY('id'))")
        database.execSQL("CREATE TABLE IF NOT EXISTS 'icons_table' ( 'id' INTEGER , 'name' TEXT NOT NULL, 'icon_value' TEXT NOT NULL, PRIMARY KEY ('id'))")
    }
}

private object migration_2_to_3 : Migration(2, 3) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("CREATE TABLE IF NOT EXISTS 'icon_category_table' ('id' INTEGER, 'name' TEXT NOT NULL, PRIMARY KEY('id'))")
        database.execSQL("CREATE TABLE IF NOT EXISTS 'parent_categories_table' ('id' INTEGER, 'name' TEXT NOT NULL, 'icon_parent_category' INTEGER, PRIMARY KEY ('id'))")
        database.execSQL("CREATE TABLE IF NOT EXISTS 'icon_resource_table' ('id' INTEGER, 'icon_name'TEXT NOT NULL, 'icon_category' INTEGER, 'icon_resource' INTEGER NOT NULL, PRIMARY KEY ('id') ) ")
        database.execSQL("ALTER TABLE 'currency_table' ADD COLUMN 'icon_currency' INTEGER ")
        database.execSQL("ALTER TABLE 'category_table' ADD COLUMN 'icon_category' INTEGER ")
        database.execSQL("ALTER TABLE 'cash_account_table' ADD COLUMN 'icon_cash_account' INTEGER ")
        database.execSQL("DROP TABLE 'icons_table'")
    }
}

private object migration_3_to_4 : Migration(3, 4) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE 'currency_table' ADD COLUMN 'is_currency_default' INTEGER ")
        database.execSQL("ALTER TABLE 'cash_account_table' ADD COLUMN 'is_cash_account_default' INTEGER ")
    }
}

private object migration_4_to_5 : Migration(4, 5) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE 'currency_table' ADD COLUMN 'currency_name_short' TEXT")
        database.execSQL("ALTER TABLE 'currency_table' ADD COLUMN 'iso_4217' TEXT")
    }
}
private object migration_5_to_6:Migration(5,6){
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("DROP TABLE 'parent_categories_table'")
        database.execSQL("CREATE TABLE IF NOT EXISTS 'parent_categories_table' ('id' INTEGER, 'name' TEXT NOT NULL, 'name_icon_parent_category' INTEGER, PRIMARY KEY ('id'))")
        database.execSQL("ALTER TABLE 'category_table' ADD COLUMN 'parent_category_id' INTEGER")
    }
}

private object migration_6_to_7 : Migration(6, 7) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE 'category_table' ADD COLUMN 'category_order' INTEGER NOT NULL DEFAULT 0")
        database.execSQL("UPDATE category_table SET category_order = categoriesId")
        database.execSQL("ALTER TABLE 'parent_categories_table' ADD COLUMN 'parent_category_order' INTEGER NOT NULL DEFAULT 0")
        database.execSQL("UPDATE parent_categories_table SET parent_category_order = id")
    }
}

private object migration_7_to_8 : Migration(7, 8) {
    override fun migrate(database: SupportSQLiteDatabase) {
        createPaymentTypeTable(database)
        seedPaymentTypes(database)

        database.execSQL(
            "CREATE TABLE IF NOT EXISTS `money_moving_table_new` (" +
                    "`time_stamp` INTEGER NOT NULL, " +
                    "`cash_account` INTEGER NOT NULL, " +
                    "`currency` INTEGER NOT NULL, " +
                    "`category` INTEGER, " +
                    "`payment_type_id` INTEGER NOT NULL, " +
                    "`amount` REAL NOT NULL, " +
                    "`description` TEXT NOT NULL, " +
                    "`transfer_group_id` INTEGER, " +
                    "`transfer_direction` INTEGER, " +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "CHECK ((" +
                    "`payment_type_id` IN (0, 1) " +
                    "AND `category` IS NOT NULL " +
                    "AND `transfer_group_id` IS NULL " +
                    "AND `transfer_direction` IS NULL" +
                    ") OR (" +
                    "`payment_type_id` = 2 " +
                    "AND `category` IS NULL " +
                    "AND `transfer_group_id` IS NOT NULL " +
                    "AND `transfer_direction` IN (0, 1)" +
                    ")))"
        )
        database.execSQL(
            "INSERT INTO `money_moving_table_new` (" +
                    "`time_stamp`, `cash_account`, `currency`, `category`, " +
                    "`payment_type_id`, `amount`, `description`, `id`" +
                    ") " +
                    "SELECT money_moving_table.`time_stamp`, " +
                    "money_moving_table.`cash_account`, " +
                    "money_moving_table.`currency`, " +
                    "money_moving_table.`category`, " +
                    "CASE WHEN category_table.`is_income` = 1 THEN 0 ELSE 1 END, " +
                    "money_moving_table.`amount`, " +
                    "money_moving_table.`description`, " +
                    "money_moving_table.`id` " +
                    "FROM `money_moving_table` " +
                    "LEFT JOIN `category_table` " +
                    "ON money_moving_table.`category` = category_table.`categoriesId`"
        )
        database.execSQL("DROP TABLE `money_moving_table`")
        database.execSQL("ALTER TABLE `money_moving_table_new` RENAME TO `money_moving_table`")
        createMoneyMovingValidationTriggers(database)
    }
}

private object migration_8_to_9 : Migration(8, 9) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // Keep existing English names as canonical values and add optional Russian display names.
        database.execSQL("ALTER TABLE `cash_account_table` ADD COLUMN `cash_account_name_ru` TEXT")
        database.execSQL("ALTER TABLE `category_table` ADD COLUMN `category_name_ru` TEXT")
        database.execSQL("ALTER TABLE `parent_categories_table` ADD COLUMN `parent_category_name_ru` TEXT")
        database.execSQL("ALTER TABLE `fast_payments_table` ADD COLUMN `name_fast_payment_ru` TEXT")
        fillMissingLocalizedNames(database)
    }
}

private object migration_9_to_10 : Migration(9, 10) {
    override fun migrate(database: SupportSQLiteDatabase) {
        addTransferFeeCategory(database)
    }
}

private object migration_10_to_11 : Migration(10, 11) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE `cash_account_table` ADD COLUMN `cash_account_name_pl` TEXT")
        database.execSQL("ALTER TABLE `category_table` ADD COLUMN `category_name_pl` TEXT")
        database.execSQL("ALTER TABLE `parent_categories_table` ADD COLUMN `parent_category_name_pl` TEXT")
        database.execSQL("ALTER TABLE `fast_payments_table` ADD COLUMN `name_fast_payment_pl` TEXT")
        fillMissingPolishNames(database)
    }
}

private object migration_11_to_12 : Migration(11, 12) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE `category_table` ADD COLUMN `is_favorite` INTEGER NOT NULL DEFAULT 0")
        database.execSQL("ALTER TABLE `category_table` ADD COLUMN `usage_count` INTEGER NOT NULL DEFAULT 0")
        database.execSQL("ALTER TABLE `category_table` ADD COLUMN `is_hidden` INTEGER NOT NULL DEFAULT 0")
        database.execSQL("ALTER TABLE `category_table` ADD COLUMN `hidden_at` INTEGER")
    }
}

private object migration_12_to_13 : Migration(12, 13) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE `category_table` ADD COLUMN `icon_key` TEXT")
        database.execSQL("ALTER TABLE `parent_categories_table` ADD COLUMN `icon_key` TEXT")
    }
}

private object migration_13_to_14 : Migration(13, 14) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE `cash_account_table` ADD COLUMN `cash_account_name_de` TEXT")
        database.execSQL("ALTER TABLE `cash_account_table` ADD COLUMN `cash_account_name_be` TEXT")
        database.execSQL("ALTER TABLE `category_table` ADD COLUMN `category_name_de` TEXT")
        database.execSQL("ALTER TABLE `category_table` ADD COLUMN `category_name_be` TEXT")
        database.execSQL("ALTER TABLE `parent_categories_table` ADD COLUMN `parent_category_name_de` TEXT")
        database.execSQL("ALTER TABLE `parent_categories_table` ADD COLUMN `parent_category_name_be` TEXT")
        database.execSQL("ALTER TABLE `fast_payments_table` ADD COLUMN `name_fast_payment_de` TEXT")
        database.execSQL("ALTER TABLE `fast_payments_table` ADD COLUMN `name_fast_payment_be` TEXT")
        fillMissingGermanAndBelarusianNames(database)
    }
}

private object migration_14_to_15 : Migration(14, 15) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE `cash_account_table` ADD COLUMN `cash_account_name_be_latn` TEXT")
        database.execSQL("ALTER TABLE `category_table` ADD COLUMN `category_name_be_latn` TEXT")
        database.execSQL("ALTER TABLE `parent_categories_table` ADD COLUMN `parent_category_name_be_latn` TEXT")
        database.execSQL("ALTER TABLE `fast_payments_table` ADD COLUMN `name_fast_payment_be_latn` TEXT")
        fillMissingBelarusianLatinNames(database)
    }
}

private object seedPaymentTypesOnCreate : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        seedPaymentTypes(db)
        createMoneyMovingValidationTriggers(db)
    }
}

private fun createPaymentTypeTable(database: SupportSQLiteDatabase) {
    database.execSQL(
        "CREATE TABLE IF NOT EXISTS `payment_type_table` (" +
                "`id` INTEGER NOT NULL, " +
                "`payment_type_code` TEXT NOT NULL, " +
                "`payment_type_name` TEXT NOT NULL, " +
                "`affects_reports` INTEGER NOT NULL, " +
                "`requires_category` INTEGER NOT NULL, " +
                "`requires_second_account` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`)" +
                ")"
    )
}

private fun seedPaymentTypes(database: SupportSQLiteDatabase) {
    database.execSQL(
        "INSERT OR IGNORE INTO `payment_type_table` " +
                "(`id`, `payment_type_code`, `payment_type_name`, `affects_reports`, `requires_category`, `requires_second_account`) " +
                "VALUES (0, 'income', 'Income', 1, 1, 0)"
    )
    database.execSQL(
        "INSERT OR IGNORE INTO `payment_type_table` " +
                "(`id`, `payment_type_code`, `payment_type_name`, `affects_reports`, `requires_category`, `requires_second_account`) " +
                "VALUES (1, 'spending', 'Spending', 1, 1, 0)"
    )
    database.execSQL(
        "INSERT OR IGNORE INTO `payment_type_table` " +
                "(`id`, `payment_type_code`, `payment_type_name`, `affects_reports`, `requires_category`, `requires_second_account`) " +
                "VALUES (2, 'transfer', 'Transfer', 0, 0, 1)"
    )
}

private fun fillMissingLocalizedNames(database: SupportSQLiteDatabase) {
    database.execSQL(
        "UPDATE `cash_account_table` " +
                "SET `cash_account_name_ru` = 'Карточка' " +
                "WHERE `cash_account_name` = 'Card' " +
                "AND (`cash_account_name_ru` IS NULL OR TRIM(`cash_account_name_ru`) = '')"
    )
    database.execSQL(
        "UPDATE `cash_account_table` " +
                "SET `cash_account_name_ru` = 'Наличные' " +
                "WHERE `cash_account_name` = 'Cash' " +
                "AND (`cash_account_name_ru` IS NULL OR TRIM(`cash_account_name_ru`) = '')"
    )
}

private fun fillMissingPolishNames(database: SupportSQLiteDatabase) {
    fillMissingLocalizedValues(
        database = database,
        tableName = "cash_account_table",
        canonicalColumn = "cash_account_name",
        localizedColumn = "cash_account_name_pl",
        names = DefaultPolishNames.cashAccounts
    )
    fillMissingLocalizedValues(
        database = database,
        tableName = "parent_categories_table",
        canonicalColumn = "parent_category_name",
        localizedColumn = "parent_category_name_pl",
        names = DefaultPolishNames.parentCategories
    )
    fillMissingLocalizedValues(
        database = database,
        tableName = "category_table",
        canonicalColumn = "category_name",
        localizedColumn = "category_name_pl",
        names = DefaultPolishNames.categories
    )
    fillMissingLocalizedValues(
        database = database,
        tableName = "fast_payments_table",
        canonicalColumn = "name_fast_payment",
        localizedColumn = "name_fast_payment_pl",
        names = DefaultPolishNames.categories
    )
}

private fun fillMissingGermanAndBelarusianNames(database: SupportSQLiteDatabase) {
    val targets = listOf(
        Triple("cash_account_table", "cash_account_name", "cash_account_name") to
                (DefaultGermanNames.cashAccounts to DefaultBelarusianNames.cashAccounts),
        Triple("parent_categories_table", "parent_category_name", "parent_category_name") to
                (DefaultGermanNames.parentCategories to DefaultBelarusianNames.parentCategories),
        Triple("category_table", "category_name", "category_name") to
                (DefaultGermanNames.categories to DefaultBelarusianNames.categories),
        Triple("fast_payments_table", "name_fast_payment", "name_fast_payment") to
                (DefaultGermanNames.categories to DefaultBelarusianNames.categories)
    )
    targets.forEach { (columns, names) ->
        fillMissingLocalizedValues(database, columns.first, columns.second, "${columns.third}_de", names.first)
        fillMissingLocalizedValues(database, columns.first, columns.second, "${columns.third}_be", names.second)
    }
}

private fun fillMissingBelarusianLatinNames(database: SupportSQLiteDatabase) {
    val targets = listOf(
        Triple("cash_account_table", "cash_account_name", "cash_account_name_be_latn") to
                DefaultBelarusianLatinNames.cashAccounts,
        Triple("parent_categories_table", "parent_category_name", "parent_category_name_be_latn") to
                DefaultBelarusianLatinNames.parentCategories,
        Triple("category_table", "category_name", "category_name_be_latn") to
                DefaultBelarusianLatinNames.categories,
        Triple("fast_payments_table", "name_fast_payment", "name_fast_payment_be_latn") to
                DefaultBelarusianLatinNames.categories
    )
    targets.forEach { (columns, names) ->
        fillMissingLocalizedValues(database, columns.first, columns.second, columns.third, names)
    }
}

private fun fillMissingLocalizedValues(
    database: SupportSQLiteDatabase,
    tableName: String,
    canonicalColumn: String,
    localizedColumn: String,
    names: Map<String, String>
) {
    names.forEach { (canonicalName, localizedName) ->
        database.execSQL(
            "UPDATE `$tableName` " +
                    "SET `$localizedColumn` = ? " +
                    "WHERE `$canonicalColumn` = ? " +
                    "AND (`$localizedColumn` IS NULL OR TRIM(`$localizedColumn`) = '')",
            arrayOf(localizedName, canonicalName)
        )
    }
}

private fun addTransferFeeCategory(database: SupportSQLiteDatabase) {
    database.execSQL(
        "INSERT INTO `category_table` " +
                "(`category_name`, `is_income`, `icon_category`, `parent_category_id`, `category_order`, `category_name_ru`) " +
                "SELECT 'Transfer fee', 0, NULL, " +
                "(SELECT `id` FROM `parent_categories_table` WHERE `parent_category_name` = 'Finance' LIMIT 1), " +
                "COALESCE((SELECT MAX(`category_order`) + 1 FROM `category_table`), 0), " +
                "'Комиссия за перевод' " +
                "WHERE NOT EXISTS (" +
                "SELECT 1 FROM `category_table` WHERE `category_name` = 'Transfer fee'" +
                ")"
    )
}

private fun createMoneyMovingValidationTriggers(database: SupportSQLiteDatabase) {
    database.execSQL(
        "CREATE TRIGGER IF NOT EXISTS `validate_money_moving_insert` " +
                "BEFORE INSERT ON `money_moving_table` " +
                "WHEN NOT (" + moneyMovingPaymentTypeRule("NEW") + ") " +
                "BEGIN SELECT RAISE(ABORT, 'invalid money movement payment type'); END"
    )
    database.execSQL(
        "CREATE TRIGGER IF NOT EXISTS `validate_money_moving_update` " +
                "BEFORE UPDATE ON `money_moving_table` " +
                "WHEN NOT (" + moneyMovingPaymentTypeRule("NEW") + ") " +
                "BEGIN SELECT RAISE(ABORT, 'invalid money movement payment type'); END"
    )
}

private fun moneyMovingPaymentTypeRule(alias: String): String {
    return "((" +
            "$alias.payment_type_id IN (0, 1) " +
            "AND $alias.category IS NOT NULL " +
            "AND $alias.transfer_group_id IS NULL " +
            "AND $alias.transfer_direction IS NULL" +
            ") OR (" +
            "$alias.payment_type_id = 2 " +
            "AND $alias.category IS NULL " +
            "AND $alias.transfer_group_id IS NOT NULL " +
            "AND $alias.transfer_direction IN (0, 1)" +
            "))"
}
