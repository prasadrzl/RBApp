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
 * Screen transitions for both NavHosts.
 *
 * Navigation Compose's default predictive-back animation scales the leaving screen
 * down to 70% ("zoom out"). These replace it: drilling into a screen slides
 * horizontally, everything else (tab switches, Login ↔ Main) cross-fades. The
 * predictive versions reuse the same animations, so a back swipe moves the screen
 * with the finger instead of shrinking it.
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

    // Used while a back gesture is in progress; the swipe edge isn't needed.
    val predictivePopEnter: AnimatedContentTransitionScope<NavBackStackEntry>.(Int) -> EnterTransition =
        { popEnter() }

    val predictivePopExit: AnimatedContentTransitionScope<NavBackStackEntry>.(Int) -> ExitTransition =
        { popExit() }
}
