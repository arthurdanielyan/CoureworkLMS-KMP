package com.coursework.lms.featureMain.impl

import com.coursework.lms.domain.user.model.UserType
import com.coursework.lms.featureMain.api.BottomBarItemViewState
import com.coursework.lms.featureMain.api.BottomBarType
import com.coursework.lms.featureMain.api.MainScreenConfig
import com.coursework.lms.featureMain.impl.mapper.BottomBarItemMapper
import com.coursework.lms.featureMain.impl.mapper.BottomBarTypeMapper
import com.coursework.lms.featureMain.impl.mapper.MainScreenConfigMapper
import kotlin.test.Test
import kotlin.test.assertEquals

class MainMappersTest {

    @Test
    fun everyRoleHasABottomBar() {
        val mapper = BottomBarTypeMapper()
        assertEquals(BottomBarType.Student, mapper.map(UserType.Student))
        assertEquals(BottomBarType.Teacher, mapper.map(UserType.Teacher))
        assertEquals(BottomBarType.Admin, mapper.map(UserType.Admin))
    }

    @Test
    fun everyTabOfEveryBarRoundTrips() {
        val toConfig = MainScreenConfigMapper()
        val toItem = BottomBarItemMapper()
        listOf(BottomBarType.Student, BottomBarType.Teacher, BottomBarType.Admin).forEach { bar ->
            bar.items.forEach { item ->
                assertEquals(item, toItem.map(toConfig.map(item), bar))
            }
        }
    }

    @Test
    fun adminBooksTabUsesTheBooksScreen() {
        assertEquals(MainScreenConfig.MyAddedBooksConfig, MainScreenConfigMapper().map(BottomBarItemViewState.UniversityBooks))
    }
}
