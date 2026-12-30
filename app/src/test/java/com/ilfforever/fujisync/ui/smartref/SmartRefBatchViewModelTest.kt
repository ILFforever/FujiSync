package com.ilfforever.fujisync.ui.smartref

import android.content.Context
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
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Several photos in, each to its own recipe, with nothing saved until it is confirmed. */
@OptIn(ExperimentalCoroutinesApi::class)
class SmartRefBatchViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val context: Context = mockk(relaxed = true)
    private val store: LocalStore = mockk(relaxed = true)
    private val library: LibraryStateHolder = mockk(relaxed = true)
    private lateinit var vm: SmartRefBatchViewModel

    private val gold = libraryRecipe("gold")
    private val chrome = libraryRecipe("chrome")

    @Before fun setUp() {
        Dispatchers.setMain(dispatcher)
        mockkObject(FujiExifReader)
        coEvery { store.loadSettings() } returns AppSettings(smartRefSimilarityPct = 80)
        coEvery { store.deduplicateReferenceImage(any(), any()) } answers { firstArg() }
        every { library.maxReferenceImages } returns 20
        every { library.referenceUrisFor(any()) } returns emptyList()
        vm = SmartRefBatchViewModel(context, store, library, dispatcher)
    }

    @After fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test fun photosGoToTheirOwnRecipes() {
        vm.read(listOf(photo("a", gold), photo("b", chrome), photo("c", gold)))
        assertEquals(listOf("gold", "chrome"), review().groups.map { it.recipe.id })
        verify(exactly = 0) { library.applyReferenceImages(any(), any()) }

        vm.add()
        verify { library.applyReferenceImages("gold", listOf("copy-a", "copy-c")) }
        verify { library.applyReferenceImages("chrome", listOf("copy-b")) }
        assertEquals(SmartRefBatchReport(added = 3, recipes = 2), report())
    }

    @Test fun usesTheMatchStrictnessFromSettings() {
        vm.read(listOf(photo("a", gold), photo("b", gold)))
        verify(exactly = 2) { library.findDuplicate(any(), 0.8f) }
    }

    @Test fun unmatchedAndUnreadablePhotosAreNeverAdded() {
        vm.read(listOf(photo("a", gold), photo("b", null), unreadable()))
        assertEquals(1, review().unmatched.size)
        assertEquals(1, review().unreadable.size)
        vm.add()
        assertEquals(SmartRefBatchReport(added = 1, recipes = 1), report())
        coVerify(exactly = 1) { store.copyReferenceImage(any()) }
    }

    @Test fun aPhotoTappedOutIsSkipped() {
        vm.read(listOf(photo("a", gold), photo("b", gold)))
        vm.toggle(review().photos.first())
        vm.add()
        verify { library.applyReferenceImages("gold", listOf("copy-b")) }
    }

    @Test fun reportsPhotosPastTheLimitAndDeletesTheirCopies() {
        every { library.maxReferenceImages } returns 3
        every { library.referenceUrisFor("gold") } returns listOf("old-1", "old-2")
        vm.read(listOf(photo("a", gold), photo("b", gold)))
        vm.add()
        assertEquals(SmartRefBatchReport(added = 1, recipes = 1, noRoom = 1, fullRecipes = listOf("gold")), report())
        coVerify { store.deleteReferenceImageFile("copy-b") }
    }

    @Test fun repeatsAndFailedCopiesAreCounted() {
        every { library.referenceUrisFor("gold") } returns listOf("old-1")
        val broken = photo("b", gold)
        coEvery { store.copyReferenceImage(broken) } returns null
        vm.read(listOf(photo("a", gold), broken))
        coEvery { store.deduplicateReferenceImage("copy-a", any()) } returns "old-1"
        vm.add()
        assertEquals(SmartRefBatchReport(added = 0, recipes = 0, alreadyThere = 1, failed = 1), report())
    }

    @Test fun closingDropsTheBatch() {
        vm.read(listOf(photo("a", gold), photo("b", gold)))
        vm.close()
        assertTrue(vm.state.value is SmartRefBatchUiState.Idle)
        coVerify(exactly = 0) { store.copyReferenceImage(any()) }
    }

    private fun review() = vm.state.value as SmartRefBatchUiState.Review
    private fun report() = (vm.state.value as SmartRefBatchUiState.Done).report

    /** Highlight tone carries the target recipe through the real EXIF mapping to the match stub. */
    private fun photo(name: String, target: LibraryRecipeUiModel?): Uri {
        val uri: Uri = mockk(name = name)
        val tone = when (target) { gold -> 1f; chrome -> 2f; else -> 0f }
        every { FujiExifReader.readRecipe(any(), uri) } returns
            RecipeFromExif(mapOf(FujiPropertyCode.FilmSimulation to 1), highlightTone = tone, shadowTone = 0f)
        coEvery { store.copyReferenceImage(uri) } returns "copy-$name"
        every { library.findDuplicate(any(), any()) } answers {
            val highlight = firstArg<RecipeUiModel>().tone["Highlight Tone"].orEmpty()
            when {
                "1" in highlight -> DuplicateMatch(gold, DuplicateMatchKind.ExactSettings)
                "2" in highlight -> DuplicateMatch(chrome, DuplicateMatchKind.Similar)
                else -> null
            }
        }
        return uri
    }

    private fun unreadable(): Uri = mockk<Uri>().also { every { FujiExifReader.readRecipe(any(), it) } returns null }

    private fun libraryRecipe(id: String) = mockk<LibraryRecipeUiModel>(relaxed = true).also {
        every { it.id } returns id
        every { it.name } returns id
    }
}
