package com.rohan.expensetracker.data.repository

import com.rohan.expensetracker.data.local.dao.CategoryDao
import com.rohan.expensetracker.data.local.mapper.toDomain
import com.rohan.expensetracker.data.local.mapper.toEntity
import com.rohan.expensetracker.domain.model.Category
import com.rohan.expensetracker.domain.model.DefaultCategories
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepository @Inject constructor(
    private val categoryDao: CategoryDao
) {
    fun getAllCategories(): Flow<List<Category>> {
        return categoryDao.getAllCategories().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    fun getVisibleCategories(): Flow<List<Category>> {
        return categoryDao.getVisibleCategories().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun getCategoryById(id: Long): Category? {
        return categoryDao.getCategoryById(id)?.toDomain()
    }

    suspend fun insertCategory(category: Category): Long {
        return categoryDao.insertCategory(category.toEntity())
    }

    suspend fun updateCategory(category: Category) {
        categoryDao.updateCategory(category.toEntity())
    }

    suspend fun deleteCategory(category: Category) {
        categoryDao.deleteCategory(category.toEntity())
    }
    
    suspend fun updateCategoryVisibility(id: Long, isVisible: Boolean) {
        categoryDao.updateCategoryVisibility(id, isVisible)
    }
    
    suspend fun updateCategoryOrder(id: Long, order: Int) {
        categoryDao.updateCategoryOrder(id, order)
    }

    suspend fun initializeDefaultCategories() {
        val count = categoryDao.getCategoryCount()
        if (count == 0) {
            val defaultEntities = DefaultCategories.categories.mapIndexed { index, category ->
                category.copy(displayOrder = index).toEntity()
            }
            categoryDao.insertCategories(defaultEntities)
        }
    }
}
