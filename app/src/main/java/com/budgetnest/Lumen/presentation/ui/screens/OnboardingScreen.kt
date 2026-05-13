package com.budgetnest.Lumen.presentation.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.budgetnest.Lumen.R
import com.budgetnest.Lumen.presentation.viewmodel.OnboardingViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

// ── Modelo de datos de cada página ───────────────────────────────────────────
data class OnboardingPage(
    val emoji: String,
    val titleRes: Int,
    val subtitleRes: Int?,   // Solo la primera página tiene subtítulo
    val descRes: Int
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    viewModel: OnboardingViewModel = koinViewModel()
) {
    val scope = rememberCoroutineScope()

    val pages = listOf(
        OnboardingPage(
            emoji = "💡",
            titleRes = R.string.onboarding_0_titulo,
            subtitleRes = R.string.onboarding_0_subtitulo,
            descRes = R.string.onboarding_0_desc
        ),
        OnboardingPage(
            emoji = "💰",
            titleRes = R.string.onboarding_1_titulo,
            subtitleRes = null,
            descRes = R.string.onboarding_1_desc
        ),
        OnboardingPage(
            emoji = "📊",
            titleRes = R.string.onboarding_2_titulo,
            subtitleRes = null,
            descRes = R.string.onboarding_2_desc
        ),
        OnboardingPage(
            emoji = "🎯",
            titleRes = R.string.onboarding_3_titulo,
            subtitleRes = null,
            descRes = R.string.onboarding_3_desc
        )
    )

    val pagerState = rememberPagerState { pages.size }
    val isLastPage = pagerState.currentPage == pages.lastIndex

    // Función que marca el onboarding como visto y navega
    fun finish() {
        scope.launch {
            viewModel.markOnboardingSeen()
            onFinish()
        }
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ── BOTÓN SALTAR ────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.End
            ) {
                if (!isLastPage) {
                    TextButton(onClick = { finish() }) {
                        Text(
                            text = stringResource(R.string.onboarding_saltar),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f)
                        )
                    }
                }
            }

            // ── PAGER ───────────────────────────────────────────────────────
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { pageIndex ->
                OnboardingPageContent(page = pages[pageIndex])
            }

            // ── DOTS ────────────────────────────────────────────────────────
            DotsIndicator(
                totalDots = pages.size,
                selectedIndex = pagerState.currentPage
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── BOTÓN PRINCIPAL ─────────────────────────────────────────────
            Button(
                onClick = {
                    if (isLastPage) {
                        finish()
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = if (isLastPage)
                        stringResource(R.string.onboarding_comenzar)
                    else
                        stringResource(R.string.onboarding_siguiente),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// ── CONTENIDO DE CADA PÁGINA ──────────────────────────────────────────────────
@Composable
private fun OnboardingPageContent(page: OnboardingPage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Emoji grande en caja redondeada
        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = page.emoji,
                fontSize = 52.sp
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Título
        Text(
            text = stringResource(page.titleRes),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp
            ),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        // Subtítulo opcional (solo página 0)
        page.subtitleRes?.let {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(it),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Descripción
        Text(
            text = stringResource(page.descRes),
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
    }
}

// ── DOTS INDICATOR ────────────────────────────────────────────────────────────
@Composable
private fun DotsIndicator(
    totalDots: Int,
    selectedIndex: Int
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalDots) { index ->
            val isSelected = index == selectedIndex
            val width by animateDpAsState(
                targetValue = if (isSelected) 22.dp else 7.dp,
                animationSpec = tween(durationMillis = 250),
                label = "dot_width_$index"
            )
            Box(
                modifier = Modifier
                    .height(7.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.15f)
                    )
            )
        }
    }
}