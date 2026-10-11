package com.chico.myhomebookkeeping.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.chico.myhomebookkeeping.db.entity.ParentCategories

@Dao
interface ParentCategoriesDao {

    @Insert
    suspend fun addNewParentCategory(parentCategories: ParentCategories):Long

    @Query("SELECT * FROM parent_categories_table ORDER BY parent_category_order ASC, parent_category_name ASC")
    suspend fun getAllParentCategoriesSortNameAsc():List<ParentCategories>

    @Query("SELECT * FROM parent_categories_table WHERE id = :id")
    suspend fun getSelectedParentCategory(id: Int): ParentCategories

    @Query("SELECT * FROM parent_categories_table WHERE parent_category_name = :name OR parent_category_name_ru = :name OR parent_category_name_pl = :name OR parent_category_name_de = :name OR parent_category_name_be = :name OR parent_category_name_be_latn = :name ORDER BY id ASC LIMIT 1")
    suspend fun getParentCategoryByAnyDisplayName(name: String): ParentCategories?

    @Query("UPDATE parent_categories_table SET parent_category_order = :order WHERE id = :id")
    suspend fun updateParentCategoryOrder(id: Int, order: Int): Int

    @Query(
        "UPDATE parent_categories_table SET " +
            "parent_category_name_ru = CASE WHEN parent_category_name != :name THEN NULL ELSE parent_category_name_ru END, " +
            "parent_category_name_pl = CASE WHEN parent_category_name != :name THEN NULL ELSE parent_category_name_pl END, " +
            "parent_category_name_de = CASE WHEN parent_category_name != :name THEN NULL ELSE parent_category_name_de END, " +
            "parent_category_name_be = CASE WHEN parent_category_name != :name THEN NULL ELSE parent_category_name_be END, " +
            "parent_category_name_be_latn = CASE WHEN parent_category_name != :name THEN NULL ELSE parent_category_name_be_latn END, " +
            "parent_category_name = :name, icon_key = :iconKey WHERE id = :id"
    )
    suspend fun updateParentCategory(id: Int, name: String, iconKey: String): Int

    @Query("UPDATE parent_categories_table SET parent_category_name_ru = :localizedName WHERE parent_category_name = :canonicalName AND (parent_category_name_ru IS NULL OR TRIM(parent_category_name_ru) = '')")
    suspend fun fillMissingLocalizedName(canonicalName: String, localizedName: String): Int
}
