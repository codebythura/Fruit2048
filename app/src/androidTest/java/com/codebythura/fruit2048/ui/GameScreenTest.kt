package com.codebythura.fruit2048.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.codebythura.fruit2048.HiltTestActivity
import com.codebythura.fruit2048.R
import com.codebythura.fruit2048.data.GRID_SIZE
import com.codebythura.fruit2048.data.GridData
import com.codebythura.fruit2048.database.GameStateEntity
import com.codebythura.fruit2048.repository.GameDataRepository
import com.codebythura.fruit2048.repository.GameStateRepository
import com.codebythura.fruit2048.ui.game.GameScreen
import com.codebythura.fruit2048.ui.theme.Fruit2048Theme
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject


@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class GameScreenTest {

    @get:Rule(order = 0)
    val hiltTest = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Inject
    lateinit var gameDataRepo: GameDataRepository

    @Inject
    lateinit var gameStateRepo: GameStateRepository

    private val activity by lazy { composeRule.activity }

    @Before
    fun setup() {
        hiltTest.inject()
        composeRule.mainClock.autoAdvance = true
    }

    @Test
    fun showNewScoreDialog() {

        (gameDataRepo as FakeGameDataRepository).resetBestScore()
        (gameStateRepo as FakeGameStateRepository).apply {
            val state1 = GameStateEntity(
                id = 1,
                state = List(GRID_SIZE) { List(GRID_SIZE) { null } },
                score = 0,
                isOver = false,
            )
            setState(state1)
            val state2 = GameStateEntity(
                id = 1,
                state = listOf(
                    listOf(GridData(value = 2),GridData(value = 4),GridData(value = 2),GridData(value = 4)),
                    listOf(GridData(value = 4),GridData(value = 2),GridData(value = 4),GridData(value = 2)),
                    listOf(GridData(value = 256),GridData(value = 4),GridData(value = 2),GridData(value = 128)),
                    listOf(null,GridData(value = 32),GridData(value = 64),GridData(value = 256)),
                ),
                score = 1_000,
                isOver = false,
            )
            setState(state2)
        }

        setGameScreen()
        resumeDialog().assertIsDisplayed()
        resumeDialogButton().assertIsDisplayed().assertIsEnabled().performClick()
        resumeDialog().assertIsNotDisplayed()

        gameContent().performTouchInput { swipeLeft() }

        composeRule.waitUntil(timeoutMillis = 500) {
            composeRule.onAllNodesWithTag(activity.getString(R.string.game_over_dialog))
                .fetchSemanticsNodes().isNotEmpty()
        }
        gameOverDialog().assertIsDisplayed()
        gameOverDialogTryAgainButton().assertIsDisplayed().assertIsEnabled().performClick()
        gameOverDialog().assertIsNotDisplayed()
        undoButton().assertIsNotEnabled()

        newScoreDialog().assertIsDisplayed()
        newScoreDialogDismissButton().assertIsDisplayed().assertIsEnabled().performClick()
        newScoreDialog().assertIsNotDisplayed()

    }

    @Test
    fun showGameOverDialog() {

        (gameStateRepo as FakeGameStateRepository).apply {
            val state1 = GameStateEntity(
                id = 1,
                state = List(GRID_SIZE) { List(GRID_SIZE) { null } },
                score = 0,
                isOver = false,
            )
            setState(state1)
            val state2 = GameStateEntity(
                id = 1,
                state = listOf(
                    listOf(GridData(value = 2),GridData(value = 4),GridData(value = 2),GridData(value = 4)),
                    listOf(GridData(value = 4),GridData(value = 2),GridData(value = 4),GridData(value = 2)),
                    listOf(GridData(value = 256),GridData(value = 4),GridData(value = 2),GridData(value = 128)),
                    listOf(null,GridData(value = 32),GridData(value = 64),GridData(value = 256)),
                ),
                score = 0,
                isOver = false,
            )
            setState(state2)
        }

        setGameScreen()
        resumeDialog().assertIsDisplayed()
        resumeDialogButton().assertIsDisplayed().assertIsEnabled().performClick()
        resumeDialog().assertIsNotDisplayed()

        gameContent().performTouchInput { swipeLeft() }

        composeRule.waitUntil(timeoutMillis = 500) {
            composeRule.onAllNodesWithTag(activity.getString(R.string.game_over_dialog))
                .fetchSemanticsNodes().isNotEmpty()
        }
        gameOverDialog().assertIsDisplayed()
        gameOverDialogTryAgainButton().assertIsDisplayed().assertIsEnabled().performClick()
        gameOverDialog().assertIsNotDisplayed()
        undoButton().assertIsNotEnabled()

    }


    @Test
    fun showResumeDialogAndStartNewGame() {

        (gameStateRepo as FakeGameStateRepository).apply {
            val state1 = GameStateEntity(
                id = 1,
                state = listOf(
                    listOf(GridData(value = 2),null,null,null),
                    List(GRID_SIZE) { null },
                    listOf(null,null,GridData(value = 2)),
                    List(GRID_SIZE) { null },
                ),
                score = 0,
                isOver = false,
            )
            setState(state1)
            val state2 = GameStateEntity(
                id = 1,
                state = List(GRID_SIZE) { List(GRID_SIZE) { null } },
                score = 0,
                isOver = false,
            )
            setState(state2)
        }

        setGameScreen()
        resumeDialog().assertIsDisplayed()
        resumeDialogNewGameButton().assertIsDisplayed().assertIsEnabled().performClick()
        resumeDialog().assertIsNotDisplayed()
        undoButton().assertIsNotEnabled()

    }


    @Test
    fun showResumeDialogAndResumeGame() {

        (gameStateRepo as FakeGameStateRepository).apply {
            val state1 = GameStateEntity(
                id = 1,
                state = listOf(
                    listOf(GridData(value = 2),null,null,null),
                    List(GRID_SIZE) { null },
                    listOf(null,null,GridData(value = 2)),
                    List(GRID_SIZE) { null },
                ),
                score = 0,
                isOver = false,
            )
            setState(state1)
            val state2 = GameStateEntity(
                id = 1,
                state = List(GRID_SIZE) { List(GRID_SIZE) { null } },
                score = 0,
                isOver = false,
            )
            setState(state2)
        }

        setGameScreen()
        resumeDialog().assertIsDisplayed()
        resumeDialogButton().assertIsDisplayed().assertIsEnabled().performClick()
        resumeDialog().assertIsNotDisplayed()

    }

    @Test
    fun cancelRestartConfirmDialogAndUndoEnabled() {

        setGameScreen()
        gameContent().performTouchInput { swipeRight() }
        undoButton().assertIsEnabled()

        newGameButton().assertIsDisplayed().assertIsEnabled().performClick()
        restartConfirmDialog().assertIsDisplayed()
        restartDialogCancelButton().assertIsDisplayed().assertIsEnabled().performClick()
        undoButton().assertIsEnabled()

    }

    @Test
    fun confirmRestartConfirmDialogAndUndoDisabled() {
        setGameScreen()
        gameContent().performTouchInput { swipeRight() }
        undoButton().assertIsEnabled()
        newGameButton().assertIsDisplayed().assertIsEnabled().performClick()
        restartConfirmDialog().assertIsDisplayed()
        restartDialogConfirmButton().assertIsDisplayed().assertIsEnabled().performClick()
        undoButton().assertIsNotEnabled()
    }

    @Test
    fun checkPlayGuideDialog() {
        (gameDataRepo as FakeGameDataRepository).showPlayGuide()
        setGameScreen()
        composeRule.waitUntil(timeoutMillis = 500) {
            composeRule.onAllNodesWithTag(activity.getString(R.string.play_guide_dialog))
                .fetchSemanticsNodes().isNotEmpty()
        }
        playGuideDialog().assertIsDisplayed()
        playGuideDialogDismissButton().assertIsDisplayed().assertIsDisplayed().performClick()
        playGuideDialog().assertIsNotDisplayed()
    }

    @Test
    fun startGameAndCheckUndoAfterSwipes() {
        setGameScreen()
        undoButton().assertIsDisplayed().assertIsNotEnabled()
        gameContent().performTouchInput { swipeRight() }
        undoButton().assertIsEnabled().performClick()
        composeRule.waitForIdle()
        undoButton().assertIsNotEnabled()
    }

    // Game Over Dialog
    private fun gameOverDialog() = composeRule.onNodeWithTag(activity.getString(R.string.game_over_dialog))

    private fun gameOverDialogTryAgainButton() = composeRule.onNodeWithTag(activity.getString(R.string.dialog_try_again_button))

    // Play Guide Dialog
    private fun playGuideDialog() = composeRule.onNodeWithTag(activity.getString(R.string.play_guide_dialog))

    private fun playGuideDialogDismissButton() = composeRule.onNodeWithTag(activity.getString(R.string.dialog_ok_button))


    // New Best Score Dialog
    private fun newScoreDialog() = composeRule.onNodeWithTag(activity.getString(R.string.new_best_score_dialog))

    private fun newScoreDialogDismissButton() = composeRule.onNodeWithTag(activity.getString(R.string.dialog_close_button))


    // Resume Game Dialog
    private fun resumeDialog() = composeRule.onNodeWithTag(activity.getString(R.string.game_resume_dialog))

    private fun resumeDialogButton() = composeRule.onNodeWithTag(activity.getString(R.string.dialog_resume_game_button))

    private fun resumeDialogNewGameButton() = composeRule.onNodeWithTag(activity.getString(R.string.dialog_new_game_button))


    // Restart Confirm Dialog
    private fun restartConfirmDialog() = composeRule.onNodeWithTag(activity.getString(R.string.restart_confirm_dialog))

    private fun restartDialogCancelButton() = composeRule.onNodeWithTag(activity.getString(R.string.dialog_cancel_button))

    private fun restartDialogConfirmButton() = composeRule.onNodeWithTag(activity.getString(R.string.dialog_confirm_button))


    // Game Screen Components
    private fun gameContent() = composeRule.onNodeWithTag(activity.getString(R.string.game_content))

    private fun undoButton() = composeRule.onNodeWithTag(activity.getString(R.string.undo_btn))

    private fun newGameButton() = composeRule.onNodeWithTag(activity.getString(R.string.new_game_button))


    // Set Game Screen
    private fun setGameScreen() = composeRule.setContent { Fruit2048Theme { GameScreen() } }

//    @After
//    fun teardown() {
//        database.close()
//    }


}