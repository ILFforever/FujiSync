package com.ilfforever.fujisync.ui.profile

import android.net.Uri
import com.ilfforever.fujisync.data.exif.FujiExifReader
import com.ilfforever.fujisync.data.exif.RecipeFromExif
import com.ilfforever.fujisync.data.local.LocalStore
import com.ilfforever.fujisync.domain.model.FujiPropertyCode
import com.ilfforever.fujisync.ui.library.LibraryStateHolder
import com.ilfforever.fujisync.ui.model.AppSettings
import com.ilfforever.fujisync.ui.model.DuplicateMatch
import com.ilfforever.fujisync.ui.model.DuplicateMatchKind
import com.ilfforever.fujisync.ui.model.LibraryRecipeUiModel
import com.ilfforever.fujisync.ui.model.SmartRefResult
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** A single photo matched to a full recipe is flagged before the user can try to add it. */
@OptIn(ExperimentalCoroutinesApi::class)
class ImportSmartRefLimitTest {
    private val store: LocalStore = mockk(relaxed = true)
    private val library: LibraryStateHolder = mockk(relaxed = true)
    private val photo: Uri = mockk()

    @Before fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        mockkObject(FujiExifReader)
        mockkStatic(Uri::class)
        every { Uri.parse(any()) } returns mockk()
        every { FujiExifReader.readRecipe(any(), photo) } returns
            RecipeFromExif(mapOf(FujiPropertyCode.FilmSimulation to 1), highlightTone = 0f, shadowTone = 0f)
        coEvery { store.loadSettings() } returns AppSettings()
        coEvery { store.copyReferenceImage(photo) } returns "copy"
        coEvery { store.isExistingReferenceImage(any(), any()) } returns false
        val recipe = mockk<LibraryRecipeUiModel>(relaxed = true) { every { id } returns "gold" }
        every { library.findDuplicate(any(), any()) } returns DuplicateMatch(recipe, DuplicateMatchKind.ExactSettings)
        every { library.maxReferenceImages } returns 2
    }

    @After fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test fun aFullRecipeCannotTakeThePhoto() {
        val result = scan(held = listOf("old-1", "old-2"))
        assertEquals(2, result.fullAtLimit)
        assertFalse(result.canAdd)
    }

    @Test fun aRecipeWithRoomCan() {
        val result = scan(held = listOf("old-1"))
        assertNull(result.fullAtLimit)
        assertTrue(result.canAdd)
    }

    private fun scan(held: List<String>): SmartRefResult = runBlocking {
        every { library.referenceUrisFor("gold") } returns held
        val vm = ImportViewModel(mockk(relaxed = true), store, library)
        vm.handleSmartRefResult(photo)
        withTimeout(10_000) { vm.state.first { it.smartRefResult != null }.smartRefResult!! }
    }
}
