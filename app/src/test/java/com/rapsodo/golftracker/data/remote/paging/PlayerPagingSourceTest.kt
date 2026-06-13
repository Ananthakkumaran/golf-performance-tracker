package com.rapsodo.golftracker.data.remote.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.rapsodo.golftracker.data.local.dao.PlayerDao
import com.rapsodo.golftracker.data.local.entity.PlayerEntity
import com.rapsodo.golftracker.data.remote.api.GolfApiService
import com.rapsodo.golftracker.data.remote.dto.PlayerDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlayerPagingSourceTest {

    private lateinit var api: GolfApiService
    private lateinit var playerDao: PlayerDao // ← add
    private lateinit var pagingSource: PlayerPagingSource

    private val mockPlayerDtos = listOf(
        PlayerDto(
            id = "1", name = "Jordane_Johnson78",
            avatarUrl = "", country = "Tunisia",
            handicap = 71.0, clubType = "Driver",
            avgBallSpeed = 145.0, avgLaunchAngle = 12.0,
            avgCarryDistance = 280.0, avgSpinRate = 2800.0
        ),
        PlayerDto(
            id = "2", name = "Harvey86",
            avatarUrl = "", country = "Thailand",
            handicap = 71.0, clubType = "Iron",
            avgBallSpeed = 130.0, avgLaunchAngle = 16.0,
            avgCarryDistance = 210.0, avgSpinRate = 3200.0
        ),
        PlayerDto(
            id = "3", name = "Teagan22",
            avatarUrl = "", country = "Turkmenistan",
            handicap = 44.0, clubType = "Wedge",
            avgBallSpeed = 43.0, avgLaunchAngle = 96.0,
            avgCarryDistance = 45.0, avgSpinRate = 12.0
        )
    )

    // Mock Room entity list for offline fallback
    private val mockPlayerEntities = listOf(
        PlayerEntity(
            id = "1", name = "Jordane_Johnson78",
            avatarUrl = "", country = "Tunisia",
            handicap = 71.0, clubType = "Driver",
            avgBallSpeed = 145.0, avgLaunchAngle = 12.0,
            avgCarryDistance = 280.0, avgSpinRate = 2800.0
        ),
        PlayerEntity(
            id = "2", name = "Harvey86",
            avatarUrl = "", country = "Thailand",
            handicap = 71.0, clubType = "Iron",
            avgBallSpeed = 130.0, avgLaunchAngle = 16.0,
            avgCarryDistance = 210.0, avgSpinRate = 3200.0
        )
    )

    @Before
    fun setup() {
        api = mockk()
        playerDao = mockk() // ← mock dao
        pagingSource = PlayerPagingSource(
            api = api,
            playerDao = playerDao // ← pass dao
        )

        // Default dao stub — return empty list
        coEvery { playerDao.upsertPlayers(any()) } returns Unit
        coEvery { playerDao.getAllPlayersOnce() } returns emptyList()
    }

    // ── Load tests ────────────────────────────────────────

    @Test
    fun `load returns page with players on success`() = runTest {
        coEvery { api.getPlayers() } returns mockPlayerDtos

        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = 1,
                loadSize = 5,
                placeholdersEnabled = false
            )
        )

        assertTrue(result is PagingSource.LoadResult.Page)
        val page = result as PagingSource.LoadResult.Page
        assertEquals(3, page.data.size)
    }

    @Test
    fun `load first page has null prevKey`() = runTest {
        coEvery { api.getPlayers() } returns mockPlayerDtos

        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = 1,
                loadSize = 5,
                placeholdersEnabled = false
            )
        ) as PagingSource.LoadResult.Page

        assertNull(result.prevKey)
    }

    @Test
    fun `load has null nextKey — single page`() = runTest {
        coEvery { api.getPlayers() } returns mockPlayerDtos

        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = 1,
                loadSize = 5,
                placeholdersEnabled = false
            )
        ) as PagingSource.LoadResult.Page

        assertNull(result.nextKey)
    }

    @Test
    fun `load falls back to Room when api fails`() = runTest {
        coEvery { api.getPlayers() } throws Exception("Network error")
        coEvery { playerDao.getAllPlayersOnce() } returns mockPlayerEntities

        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = 1,
                loadSize = 5,
                placeholdersEnabled = false
            )
        ) as PagingSource.LoadResult.Page

        // Should return Room data
        assertEquals(2, result.data.size)
        assertEquals("Jordane_Johnson78", result.data[0].name)
    }

    @Test
    fun `load returns empty when api fails and room empty`() = runTest {
        coEvery { api.getPlayers() } throws Exception("Network error")
        coEvery { playerDao.getAllPlayersOnce() } returns emptyList()

        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = 1,
                loadSize = 5,
                placeholdersEnabled = false
            )
        ) as PagingSource.LoadResult.Page

        assertEquals(0, result.data.size)
    }

    // ── Deduplication tests ───────────────────────────────

    @Test
    fun `load deduplicates players with same id`() = runTest {
        coEvery { api.getPlayers() } returns mockPlayerDtos

        // Load page 1
        pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = 1,
                loadSize = 5,
                placeholdersEnabled = false
            )
        )

        // Load page 2 — same data should be deduplicated
        val result = pagingSource.load(
            PagingSource.LoadParams.Append(
                key = 2,
                loadSize = 5,
                placeholdersEnabled = false
            )
        ) as PagingSource.LoadResult.Page

        assertEquals(0, result.data.size)
    }

    // ── Filter tests ──────────────────────────────────────

    @Test
    fun `load filters by search query`() = runTest {
        coEvery { api.getPlayers() } returns mockPlayerDtos

        val filteredSource = PlayerPagingSource(
            api = api,
            playerDao = playerDao,
            searchQuery = "Harvey"
        )

        val result = filteredSource.load(
            PagingSource.LoadParams.Refresh(
                key = 1,
                loadSize = 5,
                placeholdersEnabled = false
            )
        ) as PagingSource.LoadResult.Page

        assertEquals(1, result.data.size)
        assertEquals("Harvey86", result.data[0].name)
    }

    @Test
    fun `load filters by club type`() = runTest {
        coEvery { api.getPlayers() } returns mockPlayerDtos

        val filteredSource = PlayerPagingSource(
            api = api,
            playerDao = playerDao,
            clubFilter = "Driver"
        )

        val result = filteredSource.load(
            PagingSource.LoadParams.Refresh(
                key = 1,
                loadSize = 5,
                placeholdersEnabled = false
            )
        ) as PagingSource.LoadResult.Page

        assertEquals(1, result.data.size)
        assertEquals("Driver", result.data[0].clubType)
    }

    @Test
    fun `load returns all players when club filter is All`() = runTest {
        coEvery { api.getPlayers() } returns mockPlayerDtos

        val filteredSource = PlayerPagingSource(
            api = api,
            playerDao = playerDao,
            clubFilter = "All"
        )

        val result = filteredSource.load(
            PagingSource.LoadParams.Refresh(
                key = 1,
                loadSize = 5,
                placeholdersEnabled = false
            )
        ) as PagingSource.LoadResult.Page

        assertEquals(3, result.data.size)
    }

    @Test
    fun `load combines search and club filter`() = runTest {
        coEvery { api.getPlayers() } returns mockPlayerDtos

        val filteredSource = PlayerPagingSource(
            api = api,
            playerDao = playerDao,
            searchQuery = "Jordane",
            clubFilter = "Driver"
        )

        val result = filteredSource.load(
            PagingSource.LoadParams.Refresh(
                key = 1,
                loadSize = 5,
                placeholdersEnabled = false
            )
        ) as PagingSource.LoadResult.Page

        assertEquals(1, result.data.size)
        assertEquals("Jordane_Johnson78", result.data[0].name)
    }

    @Test
    fun `getRefreshKey returns null for empty state`() {
        val state = PagingState<Int, com.rapsodo.golftracker.domain.model.Player>(
            pages = emptyList(),
            anchorPosition = null,
            config = androidx.paging.PagingConfig(pageSize = 5),
            leadingPlaceholderCount = 0
        )

        val key = pagingSource.getRefreshKey(state)
        assertNull(key)
    }

    // ── Rank tests ────────────────────────────────────────

    @Test
    fun `load assigns ranks correctly`() = runTest {
        coEvery { api.getPlayers() } returns mockPlayerDtos

        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = 1,
                loadSize = 5,
                placeholdersEnabled = false
            )
        ) as PagingSource.LoadResult.Page

        // First player should have rank 1
        assertEquals(1, result.data[0].rank)
        assertEquals(2, result.data[1].rank)
        assertEquals(3, result.data[2].rank)
    }

    @Test
    fun `load sorts by carry distance descending`() = runTest {
        coEvery { api.getPlayers() } returns mockPlayerDtos

        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = 1,
                loadSize = 5,
                placeholdersEnabled = false
            )
        ) as PagingSource.LoadResult.Page

        // Jordane (280 carry) should be first
        assertEquals("Jordane_Johnson78", result.data[0].name)
    }
}