package com.chico.myhomebookkeeping

import com.chico.myhomebookkeeping.domain.DefaultCategoryCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultCategoryCatalogTest {

    @Test
    fun quickSetupUsesRequestedOrderWithoutChangingFullCatalogOrder() {
        assertEquals(
            listOf(
                "Earnings", "Groceries", "Cafes and restaurants", "Public transport",
                "Car", "Home", "Health", "Personal Care", "Entertainment", "Clothing",
                "Subscriptions & Online Services", "Mobile and internet", "Children", "Pets",
                "Work", "Finance", "Gifts", "Documents"
            ),
            DefaultCategoryCatalog.simpleGroups.map { it.parentName }
        )
        assertEquals("Car", DefaultCategoryCatalog.groups[3].parentName)
        assertEquals("Public transport", DefaultCategoryCatalog.groups[4].parentName)
    }

    @Test
    fun subscriptionsComeFromCatalogForBothSetupModes() {
        val fullGroup = DefaultCategoryCatalog.groups.single {
            it.parentName == "Subscriptions & Online Services"
        }
        val simpleGroup = DefaultCategoryCatalog.simpleGroups.single {
            it.parentName == fullGroup.parentName
        }

        assertEquals("Подписки и онлайн-сервисы", fullGroup.parentNameRu)
        assertEquals(
            listOf(
                "Video", "Music", "Cloud Services", "Software & Apps",
                "Games & Gaming Services", "Other"
            ),
            fullGroup.subcategories
        )
        assertEquals(fullGroup, simpleGroup)
    }

    @Test
    fun allGroupsAreSelectedByDefault() {
        assertTrue(DefaultCategoryCatalog.groups.all { it.isSelectedByDefault })
    }

    @Test
    fun incomeAndProductsAreRequired() {
        val requiredByDefault = DefaultCategoryCatalog.groups
            .filter { it.isRequired }

        assertEquals(DefaultCategoryCatalog.groups.take(2), requiredByDefault)
    }

    @Test
    fun onlyIncomeGroupIsIncome() {
        val incomeGroups = DefaultCategoryCatalog.groups
            .filter { it.isIncome }
            .map { it.parentName }

        assertEquals(listOf("Earnings"), incomeGroups)
    }

    @Test
    fun sickLeavePaymentsAreIncomeSubcategory() {
        val incomeGroup = DefaultCategoryCatalog.groups.first { it.parentName == "Earnings" }
        val sickLeaveIndex = incomeGroup.subcategories.indexOf("Sick leave payments")

        assertTrue(sickLeaveIndex >= 0)
        assertEquals("Выплата по больничным листам", incomeGroup.subcategoriesRu[sickLeaveIndex])
        assertEquals("Wypłata za zwolnienie lekarskie", incomeGroup.subcategoriesPl[sickLeaveIndex])
    }

    @Test
    fun otherWithoutCategoryGroupIsNotInCatalog() {
        assertFalse(DefaultCategoryCatalog.groups.any { it.parentName == "Other" })
        assertFalse(
            DefaultCategoryCatalog.groups.any {
                it.parentName == "Other" && "No category" in it.subcategories
            }
        )
        assertTrue(DefaultCategoryCatalog.groups.all { it.subcategories.isNotEmpty() })
    }

    @Test
    fun everyDefaultCategoryHasIcon() {
        DefaultCategoryCatalog.groups.forEach { group ->
            assertEquals(group.subcategories.size, group.subcategoryIcons.size)
        }
    }

    @Test
    fun russianCatalogIsAvailableForRussianLanguage() {
        val groups = DefaultCategoryCatalog.groupsForLanguage("ru")

        assertEquals("Заработок", groups.first().parentName)
        assertTrue(groups.first().subcategories.contains("Другое"))
    }

    @Test
    fun personalCareGroupIsAvailableForFirstLaunch() {
        val group = DefaultCategoryCatalog.groups.first { it.parentName == "Personal Care" }

        assertEquals("Уход за собой", group.parentNameRu)
        assertEquals(
            listOf(
                "Hairdresser",
                "Cosmetics",
                "Body Care",
                "Manicure & Pedicure",
                "Barbershop / Shaving",
                "Perfume & Fragrances",
                "Hygiene Products",
                "Other"
            ),
            group.subcategories
        )
        assertEquals(
            listOf(
                "Парикмахерская",
                "Косметика",
                "Уход за телом",
                "Маникюр и педикюр",
                "Барбершоп / Бритьё",
                "Парфюмерия",
                "Средства гигиены",
                "Другое"
            ),
            group.subcategoriesRu
        )
    }

    @Test
    fun subscriptionsOnlineServicesGroupIsAvailableForFirstLaunch() {
        val group = DefaultCategoryCatalog.groups.first {
            it.parentName == "Subscriptions & Online Services"
        }

        assertEquals("Подписки и онлайн-сервисы", group.parentNameRu)
        assertEquals("Subskrypcje i usługi online", group.parentNamePl)
        assertEquals(
            listOf(
                "Video",
                "Music",
                "Cloud Services",
                "Software & Apps",
                "Games & Gaming Services",
                "Other"
            ),
            group.subcategories
        )
        assertEquals(
            listOf(
                "Видео",
                "Музыка",
                "Облачные сервисы",
                "Программы и приложения",
                "Игры и игровые сервисы",
                "Другие"
            ),
            group.subcategoriesRu
        )
        assertEquals(
            listOf(
                "Wideo",
                "Muzyka",
                "Usługi chmurowe",
                "Programy i aplikacje",
                "Gry i usługi gamingowe",
                "Inne"
            ),
            group.subcategoriesPl
        )
    }
}
