package com.perutravel.app

import com.perutravel.app.core.common.AppError
import com.perutravel.app.core.common.AppResult
import com.perutravel.app.core.common.map
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppResultTest {
    @Test
    fun mapTransformsSuccessValue() {
        val result: AppResult<Int> = AppResult.Success(10)
        val mapped = result.map { it * 2 }
        assertEquals(AppResult.Success(20), mapped)
    }

    @Test
    fun mapPreservesError() {
        val error = AppError.Offline()
        val result: AppResult<Int> = AppResult.Error(error)
        val mapped = result.map { it * 2 }
        assertTrue(mapped is AppResult.Error)
        assertEquals(error, (mapped as AppResult.Error).error)
    }
}
