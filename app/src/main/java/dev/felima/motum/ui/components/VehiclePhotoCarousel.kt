package dev.felima.motum.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.BrokenImage
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImagePainter
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import dev.felima.motum.R
import dev.felima.motum.ui.theme.MotumTheme
import kotlin.math.abs

data class VehiclePhotoItem(
    val url: String,
    val angle: String,
    val author: String,
    val license: String,
    val sourceUrl: String? = null,
    val licenseUrl: String? = null,
    val isConverted: Boolean = true
)

@Composable
fun SkeletonBox(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "SkeletonShimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "SkeletonAlpha"
    )

    Box(
        modifier = modifier.background(
            MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = alpha)
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehiclePhotoCarousel(
    photos: List<VehiclePhotoItem>,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    enableViewer: Boolean = true,
    onPhotoClick: (index: Int, photo: VehiclePhotoItem) -> Unit = { _, _ -> }
) {
    if (photos.isEmpty()) return

    val carouselState = rememberCarouselState { photos.size }
    var viewerStartIndex by remember { mutableIntStateOf(-1) }

    HorizontalMultiBrowseCarousel(
        state = carouselState,
        preferredItemWidth = 280.dp,
        itemSpacing = 8.dp,
        contentPadding = contentPadding,
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
    ) { index ->
        val photo = photos[index]

        SubcomposeAsyncImage(
            model = photo.url,
            contentDescription = photo.angle,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .maskClip(MaterialTheme.shapes.extraLarge)
                .clickable {
                    if (enableViewer) {
                        viewerStartIndex = index
                    }
                    onPhotoClick(index, photo)
                }
        ) {
            val state by painter.state.collectAsState()
            when (state) {
                is AsyncImagePainter.State.Loading -> {
                    SkeletonBox(modifier = Modifier.fillMaxSize())
                }

                is AsyncImagePainter.State.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BrokenImage,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                else -> {
                    SubcomposeAsyncImageContent()
                }
            }
        }
    }

    if (enableViewer && viewerStartIndex in photos.indices) {
        VehiclePhotoViewer(
            photos = photos,
            initialIndex = viewerStartIndex,
            onDismiss = { viewerStartIndex = -1 }
        )
    }
}

@Composable
private fun VehiclePhotoViewer(
    photos: List<VehiclePhotoItem>,
    initialIndex: Int,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (photos.isEmpty() || initialIndex !in photos.indices) return

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        var visible by remember(initialIndex) { mutableStateOf(false) }
        var closingByButton by remember(initialIndex) { mutableStateOf(false) }
        var dismissedByDrag by remember(initialIndex) { mutableStateOf(false) }

        val triggerButtonDismiss = {
            if (!closingByButton && !dismissedByDrag) {
                closingByButton = true
            }
        }

        val triggerDragDismiss = {
            if (!closingByButton && !dismissedByDrag) {
                dismissedByDrag = true
                onDismiss()
            }
        }

        LaunchedEffect(initialIndex) {
            closingByButton = false
            dismissedByDrag = false
            visible = true
        }

        LaunchedEffect(closingByButton) {
            if (closingByButton) {
                kotlinx.coroutines.delay(220)
                visible = false
                kotlinx.coroutines.delay(180)
                onDismiss()
            }
        }

        BackHandler(onBack = triggerButtonDismiss)

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.92f, animationSpec = tween(220)),
            exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.92f, animationSpec = tween(180)),
            modifier = modifier.fillMaxSize()
        ) {
            val uriHandler = LocalUriHandler.current
            val density = LocalDensity.current
            val dismissThresholdPx = with(density) { 130.dp.toPx() }
            val pagerState = rememberPagerState(initialPage = initialIndex) { photos.size }
            val activePhoto = photos[pagerState.currentPage]

            var rawOffsetY by remember { mutableFloatStateOf(0f) }
            var isDragging by remember { mutableStateOf(false) }
            var axisLocked by remember { mutableStateOf(false) }
            var horizontalGesture by remember { mutableStateOf(false) }

            val returnOffsetY by animateFloatAsState(
                targetValue = 0f,
                animationSpec = tween(180),
                label = "ViewerReturnOffsetY"
            )
            val currentOffsetY = if (isDragging) rawOffsetY else returnOffsetY

            val closingFraction by animateFloatAsState(
                targetValue = if (closingByButton) 1f else 0f,
                animationSpec = tween(durationMillis = 220),
                label = "ViewerClosingFraction"
            )

            val dragRatio = (abs(currentOffsetY) / (dismissThresholdPx * 2.0f)).coerceIn(0f, 1f)
            val cornerFactor = maxOf(dragRatio, closingFraction)
            val animatedCornerRadius = lerp(0.dp, 28.dp, cornerFactor)
            val mediaShape = RoundedCornerShape(animatedCornerRadius)

            val backdropAlpha = (0.94f * (1f - maxOf(dragRatio, closingFraction) * 0.65f)).coerceIn(0.2f, 0.94f)
            val imageScale = (1f - maxOf(dragRatio, closingFraction) * 0.16f).coerceIn(0.84f, 1f)

            val closeInteractionSource = remember { MutableInteractionSource() }
            val isClosePressed by closeInteractionSource.collectIsPressedAsState()
            val isCloseHovered by closeInteractionSource.collectIsHoveredAsState()
            val closeCornerRadius by animateDpAsState(
                targetValue = if (isClosePressed || isCloseHovered) 12.dp else 50.dp,
                animationSpec = tween(durationMillis = 250),
                label = "CloseButtonCornerRadius"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = backdropAlpha))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                FilledTonalIconButton(
                    onClick = triggerButtonDismiss,
                    interactionSource = closeInteractionSource,
                    shape = RoundedCornerShape(closeCornerRadius),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(16.dp)
                        .size(56.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(id = R.string.cd_photo_viewer_close),
                        modifier = Modifier.size(26.dp)
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 84.dp)
                        .graphicsLayer {
                            translationY = currentOffsetY
                            scaleX = imageScale
                            scaleY = imageScale
                        }
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onDragStart = {
                                    axisLocked = false
                                    horizontalGesture = false
                                    if (!pagerState.isScrollInProgress) {
                                        rawOffsetY = 0f
                                    }
                                },
                                onDragEnd = {
                                    val shouldDismiss = isDragging && abs(rawOffsetY) > dismissThresholdPx
                                    isDragging = false
                                    axisLocked = false
                                    horizontalGesture = false
                                    rawOffsetY = 0f
                                    if (shouldDismiss) triggerDragDismiss()
                                },
                                onDragCancel = {
                                    isDragging = false
                                    axisLocked = false
                                    horizontalGesture = false
                                    rawOffsetY = 0f
                                },
                                onVerticalDrag = { change, dragAmount ->
                                    if (horizontalGesture || pagerState.isScrollInProgress) {
                                        return@detectVerticalDragGestures
                                    }
                                    val dx = abs(change.position.x - change.previousPosition.x)
                                    val dy = abs(change.position.y - change.previousPosition.y)
                                    if (!axisLocked && (dx > 2f || dy > 2f)) {
                                        axisLocked = true
                                        if (dx > dy * 1.3f) {
                                            horizontalGesture = true
                                            return@detectVerticalDragGestures
                                        }
                                        isDragging = true
                                    }
                                    if (isDragging) {
                                        change.consume()
                                        rawOffsetY += dragAmount
                                    }
                                }
                            )
                        }
                ) {
                    HorizontalPager(
                        state = pagerState,
                        userScrollEnabled = !isDragging,
                        modifier = Modifier.fillMaxSize()
                    ) { pageIndex ->
                        val pagePhoto = photos[pageIndex]
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            SubcomposeAsyncImage(
                                model = pagePhoto.url,
                                contentDescription = pagePhoto.angle,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(mediaShape)
                            ) {
                                val state by painter.state.collectAsState()
                                if (state is AsyncImagePainter.State.Loading) {
                                    SkeletonBox(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(240.dp)
                                            .clip(mediaShape)
                                    )
                                } else {
                                    SubcomposeAsyncImageContent()
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.72f))
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = stringResource(
                            id = R.string.photo_viewer_credit,
                            activePhoto.author,
                            activePhoto.license
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    if (activePhoto.isConverted) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(id = R.string.photo_viewer_converted_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }

                    activePhoto.sourceUrl?.let { source ->
                        Spacer(modifier = Modifier.height(4.dp))
                        TextButton(
                            onClick = { uriHandler.openUri(source) },
                            modifier = Modifier.padding(start = 0.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(id = R.string.photo_viewer_original_link),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VehiclePhotoCarouselPreview() {
    val samplePhotos = listOf(
        VehiclePhotoItem(
            url = "https://img.felima.dev/vehicles/audi/audi_a3/audi_a3_8v/full/front_34.webp?v=c889ca26",
            angle = "front_34",
            author = "Damian B Oh",
            license = "CC BY-SA 4.0",
            sourceUrl = "https://commons.wikimedia.org/"
        ),
        VehiclePhotoItem(
            url = "https://img.felima.dev/vehicles/audi/audi_a3/audi_a3_8v/full/rear_34.webp?v=4fef6d01",
            angle = "rear_34",
            author = "Damian B Oh",
            license = "CC BY-SA 4.0"
        ),
        VehiclePhotoItem(
            url = "https://img.felima.dev/vehicles/audi/audi_a3/audi_a3_8v/full/front.webp?v=2eb85ee0",
            angle = "front",
            author = "Damian B Oh",
            license = "CC BY-SA 4.0"
        )
    )

    MotumTheme(darkTheme = true) {
        VehiclePhotoCarousel(
            photos = samplePhotos,
            contentPadding = PaddingValues(horizontal = 16.dp)
        )
    }
}