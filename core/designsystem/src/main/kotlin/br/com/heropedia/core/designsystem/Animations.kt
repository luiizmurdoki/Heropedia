package br.com.heropedia.core.designsystem

import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition

/** Arquivos gerados por tools/lottie/gerar.py. */
enum class HeroAnimation(@param:RawRes val file: Int) {
    LOADING(R.raw.loading),
    FAVORITE(R.raw.favorite_burst),
    VERSUS(R.raw.versus_impact),
    EMPTY_SEARCH(R.raw.empty_search),
}

@Composable
fun LoopingAnimation(animation: HeroAnimation, modifier: Modifier = Modifier) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(animation.file))
    LottieAnimation(composition, modifier = modifier, iterations = LottieConstants.IterateForever)
}

/** Toca uma vez e avisa quando terminar. */
@Composable
fun OneShotAnimation(animation: HeroAnimation, modifier: Modifier = Modifier, onEnd: () -> Unit = {}) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(animation.file))
    val progress = animateLottieCompositionAsState(composition)
    val currentOnEnd by rememberUpdatedState(onEnd)
    LaunchedEffect(progress.isAtEnd, progress.isPlaying) {
        if (composition != null && progress.isAtEnd && !progress.isPlaying) currentOnEnd()
    }
    LottieAnimation(composition, progress = { progress.progress }, modifier = modifier)
}
