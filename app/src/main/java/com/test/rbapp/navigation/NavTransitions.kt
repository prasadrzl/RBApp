package com.test.rbapp.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.ui.unit.IntOffset
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute

/**
 * Screen animations for the app. Opening Account details slides; everything else fades.
 * Replaces the default back animation, which shrinks the screen ("zoom out").
 */
object NavTransitions {

    private const val SLIDE_MS = 300
    private const val FADE_MS = 150

    private val slideSpec = tween<IntOffset>(SLIDE_MS, easing = FastOutSlowInEasing)
    private val slideFadeSpec = tween<Float>(SLIDE_MS, easing = FastOutSlowInEasing)
    private val fadeSpec = tween<Float>(FADE_MS)

    /** Home → Account details and back. Tab switches from the details screen still fade. */
    private fun AnimatedContentTransitionScope<NavBackStackEntry>.isDrillDown(): Boolean {
        val from = initialState.destination
        val to = targetState.destination
        return (from.hasRoute(HomeRoute::class) && to.hasRoute(AccountDetailsRoute::class)) ||
            (from.hasRoute(AccountDetailsRoute::class) && to.hasRoute(HomeRoute::class))
    }

    val enter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        if (isDrillDown()) {
            // The new screen is opaque and slides in on top, no fade needed.
            slideIntoContainer(SlideDirection.Start, slideSpec)
        } else {
            fadeIn(fadeSpec)
        }
    }

    val exit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        if (isDrillDown()) {
            // The screen underneath moves only a quarter of the way, like a parallax.
            slideOutOfContainer(SlideDirection.Start, slideSpec) { it / 4 } + fadeOut(slideFadeSpec)
        } else {
            fadeOut(fadeSpec)
        }
    }

    val popEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        if (isDrillDown()) {
            slideIntoContainer(SlideDirection.End, slideSpec) { it / 4 } + fadeIn(slideFadeSpec)
        } else {
            fadeIn(fadeSpec)
        }
    }

    val popExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        if (isDrillDown()) {
            slideOutOfContainer(SlideDirection.End, slideSpec)
        } else {
            fadeOut(fadeSpec)
        }
    }

    // Used during a back swipe, so the screen follows the finger.
    val predictivePopEnter: AnimatedContentTransitionScope<NavBackStackEntry>.(Int) -> EnterTransition =
        { popEnter() }

    val predictivePopExit: AnimatedContentTransitionScope<NavBackStackEntry>.(Int) -> ExitTransition =
        { popExit() }
}
