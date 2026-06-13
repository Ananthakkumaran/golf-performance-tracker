package com.rapsodo.golftracker.data.repository

import app.cash.turbine.test
import com.rapsodo.golftracker.data.local.dao.PlayerDao
import com.rapsodo.golftracker.data.local.dao.ShotDao
import com.rapsodo.golftracker.data.local.entity.PlayerEntity
import com.rapsodo.golftracker.data.local.entity.ShotEntity
import com.rapsodo.golftracker.data.remote.api.GolfApiService
import com.rapsodo.golftracker.data.remote.dto.PlayerDto
import com.rapsodo.golftracker.data.remote.dto.ShotDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GolfRepositoryImplTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var api: GolfApiService
    private lateinit var playerDao: PlayerDao
    private lateinit var shotDao: ShotDao
    private lateinit var repository: GolfRepositoryImpl

    private val mockPlayerEntity = PlayerEntity(
        id = "1",
        name = "Jordane_Johnson78",
        avatarUrl = "https://example.com/avatar.jpg",
        country = "Tunisia",
        handicap = 71.0,
        clubType = "Driver",
        avgBallSpeed = 145.0,
        avgLaunchAngle = 12.0,
        avgCarryDistance = 280.0,
        avgSpinRate = 2800.0
    )

    private val mockPlayerDto = PlayerDto(
        id = "1",
        name = "Jordane_Johnson78",
        avatarUrl = "https://example.com/avatar.jpg",
        country = "Tunisia",
        handicap = 71.0,
        clubType = "Driver",
        avgBallSpeed = 145.0,
        avgLaunchAngle = 12.0,
        avgCarryDistance = 280.0,
        avgSpinRate = 2800.0
    )

    private val mockShotEntity = ShotEntity(
        id = "1",
        playerId = "1",
        clubType = "Driver",
        ballSpeed = 145.0,
        launchAngle = 12.0,
        carryDistance = 280.0,
        spinRate = 2800.0,
        smashFactor = 1.45,
        shotDate = "2024-06-01"
    )

    private val mockShotDto = ShotDto(
        id = "1",
        playerId = "1",
        clubType = "Driver",
        ballSpeed = 145.0,
        launchAngle = 12.0,
        carryDistance = 280.0,
        spinRate = 2800.0,
        smashFactor = 1.45,
        shotDate = "2024-06-01"
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        api = mockk()
        playerDao = mockk()
        shotDao = mockk()
        repository = GolfRepositoryImpl(api, playerDao, shotDao)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ── Player tests ──────────────────────────────────────

    @Test
    fun `getPlayers returns mapped domain models from dao`() = runTest {
        every { playerDao.getAllPlayers() } returns flowOf(listOf(mockPlayerEntity))

        repository.getPlayers().test {
            val players = awaitItem()
            assertEquals(1, players.size)
            assertEquals("1", players[0].id)
            assertEquals("Jordane_Johnson78", players[0].name)
            assertEquals("Driver", players[0].clubType)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `getPlayerById returns correct player`() = runTest {
        every { playerDao.getPlayerById("1") } returns flowOf(mockPlayerEntity)

        repository.getPlayerById("1").test {
            val player = awaitItem()
            assertEquals("1", player?.id)
            assertEquals("Jordane_Johnson78", player?.name)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `getPlayerById returns null for unknown id`() = runTest {
        every { playerDao.getPlayerById("999") } returns flowOf(null)

        repository.getPlayerById("999").test {
            val player = awaitItem()
            assertEquals(null, player)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `searchPlayers returns filtered results`() = runTest {
        every { playerDao.searchPlayers("Jordane") } returns flowOf(
            listOf(mockPlayerEntity)
        )

        repository.searchPlayers("Jordane").test {
            val players = awaitItem()
            assertEquals(1, players.size)
            assertEquals("Jordane_Johnson78", players[0].name)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `searchPlayers returns empty for no match`() = runTest {
        every { playerDao.searchPlayers("xyz") } returns flowOf(emptyList())

        repository.searchPlayers("xyz").test {
            val players = awaitItem()
            assertEquals(0, players.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ── Sync tests ────────────────────────────────────────

    @Test
    fun `syncPlayers fetches from api and saves to dao`() = runTest {
        coEvery { api.getPlayers() } returns listOf(mockPlayerDto)
        coEvery { playerDao.upsertPlayers(any()) } returns Unit

        repository.syncPlayers()
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify { api.getPlayers() }
        coVerify { playerDao.upsertPlayers(any()) }
    }

    @Test
    fun `syncPlayers does not throw on api error`() = runTest {
        coEvery { api.getPlayers() } throws Exception("Network error")

        // Should not throw
        repository.syncPlayers()
        testDispatcher.scheduler.advanceUntilIdle()
    }

    @Test
    fun `syncPlayers saves correct number of players`() = runTest {
        val players = listOf(mockPlayerDto, mockPlayerDto.copy(id = "2"))
        coEvery { api.getPlayers() } returns players
        coEvery { playerDao.upsertPlayers(any()) } returns Unit

        repository.syncPlayers()
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify {
            playerDao.upsertPlayers(
                match { it.size == 2 }
            )
        }
    }

    // ── Shot tests ────────────────────────────────────────

    @Test
    fun `getShotsForPlayer returns mapped shots`() = runTest {
        every { shotDao.getShotsForPlayer("1") } returns flowOf(
            listOf(mockShotEntity)
        )

        repository.getShotsForPlayer("1").test {
            val shots = awaitItem()
            assertEquals(1, shots.size)
            assertEquals("1", shots[0].id)
            assertEquals("Driver", shots[0].clubType)
            assertEquals(145.0, shots[0].ballSpeed, 0.01)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `getShotsForPlayer returns empty list when no shots`() = runTest {
        every { shotDao.getShotsForPlayer("99") } returns flowOf(emptyList())

        repository.getShotsForPlayer("99").test {
            val shots = awaitItem()
            assertEquals(0, shots.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `syncShotsForPlayer fetches from api and saves to dao`() = runTest {
        coEvery { api.getShotsForPlayer("1") } returns listOf(mockShotDto)
        coEvery { shotDao.upsertShots(any()) } returns Unit

        repository.syncShotsForPlayer("1")
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify { api.getShotsForPlayer("1") }
        coVerify { shotDao.upsertShots(any()) }
    }

    @Test
    fun `syncShotsForPlayer does not throw on api error`() = runTest {
        coEvery { api.getShotsForPlayer("1") } throws Exception("Network error")

        // Should not throw
        repository.syncShotsForPlayer("1")
        testDispatcher.scheduler.advanceUntilIdle()
    }
}