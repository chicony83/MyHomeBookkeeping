package com.chico.myhomebookkeeping.domain

import com.chico.myhomebookkeeping.db.dao.ParentCategoriesDao
import com.chico.myhomebookkeeping.db.entity.ParentCategories

object ParentCategoriesUseCase {
    suspend fun getAllParentCategoriesSortNameAsc(db: ParentCategoriesDao): List<ParentCategories> {
        return db.getAllParentCategoriesSortNameAsc()
    }

    suspend fun addNewParentCategory(
        db: ParentCategoriesDao,
        newParentCategory: ParentCategories
    ):Long {
        return db.addNewParentCategory(newParentCategory)
    }

    suspend fun getSelectedParentCategory(db: ParentCategoriesDao, id: Int): ParentCategories {
        return db.getSelectedParentCategory(id)
    }

    suspend fun updateParentCategoryOrder(db: ParentCategoriesDao, id: Int, order: Int): Int {
        return db.updateParentCategoryOrder(id, order)
    }

    suspend fun updateParentCategory(
        db: ParentCategoriesDao,
        id: Int,
        name: String,
        iconKey: String
    ): Int {
        return db.updateParentCategory(id, name, iconKey)
    }
}
