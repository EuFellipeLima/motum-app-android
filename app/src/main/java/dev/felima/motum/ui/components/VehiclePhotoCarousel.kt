package dev.felima.motum.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.BrokenImage
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds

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
                delay(220.milliseconds)
                visible = false
                delay(260.milliseconds)
                onDismiss()
            }
        }

        BackHandler(onBack = triggerButtonDismiss)

        val motionScheme = MaterialTheme.motionScheme

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(motionScheme.fastEffectsSpec()) +
                    scaleIn(initialScale = 0.85f, animationSpec = motionScheme.defaultSpatialSpec()),
            exit = fadeOut(motionScheme.fastEffectsSpec()) +
                    scaleOut(targetScale = 0.92f, animationSpec = motionScheme.fastSpatialSpec()),
            modifier = modifier.fillMaxSize()
        ) {
            val uriHandler = LocalUriHandler.current
            val density = LocalDensity.current
            val dismissThresholdPx = with(density) { 130.dp.toPx() }
            val pagerState = rememberPagerState(initialPage = initialIndex) { photos.size }
            val activePhoto = photos[pagerState.currentPage]

            var isDragging by remember { mutableStateOf(false) }
            var axisLocked by remember { mutableStateOf(false) }
            var horizontalGesture by remember { mutableStateOf(false) }

            val scope = rememberCoroutineScope()
            val offsetY = remember { Animatable(0f) }
            val currentOffsetY = offsetY.value

            val closingFraction by animateFloatAsState(
                targetValue = if (closingByButton) 1f else 0f,
                animationSpec = motionScheme.fastEffectsSpec(),
                label = "ViewerClosingFraction"
            )

            val dragRatio = (abs(currentOffsetY) / (dismissThresholdPx * 2.0f)).coerceIn(0f, 1f)
            val cornerFactor = maxOf(dragRatio, closingFraction)
            val animatedCornerRadius = lerp(0.dp, 28.dp, cornerFactor)
            val mediaShape = RoundedCornerShape(animatedCornerRadius)

            val backdropAlpha = (0.94f * (1f - cornerFactor * 0.65f)).coerceIn(0.2f, 0.94f)
            val imageScale = (1f - cornerFactor * 0.16f).coerceIn(0.84f, 1f)
            val chromeAlpha = (1f - cornerFactor * 1.4f).coerceIn(0f, 1f)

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
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 12.dp)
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
                                            scope.launch { offsetY.stop() }
                                        }
                                    },
                                    onDragEnd = {
                                        val shouldDismiss = isDragging && abs(offsetY.value) > dismissThresholdPx
                                        isDragging = false
                                        axisLocked = false
                                        horizontalGesture = false
                                        if (shouldDismiss) {
                                            triggerDragDismiss()
                                        } else {
                                            scope.launch {
                                                offsetY.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = motionScheme.defaultSpatialSpec()
                                                )
                                            }
                                        }
                                    },
                                    onDragCancel = {
                                        isDragging = false
                                        axisLocked = false
                                        horizontalGesture = false
                                        scope.launch {
                                            offsetY.animateTo(
                                                targetValue = 0f,
                                                animationSpec = motionScheme.defaultSpatialSpec()
                                            )
                                        }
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
                                            scope.launch { offsetY.snapTo(offsetY.value + dragAmount) }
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
                            SubcomposeAsyncImage(
                                model = pagePhoto.url,
                                contentDescription = pagePhoto.angle,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                val state by painter.state.collectAsState()
                                if (state is AsyncImagePainter.State.Loading) {
                                    SkeletonBox(
                                        modifier = Modifier
                                            .wrapContentSize(Alignment.Center)
                                            .fillMaxWidth()
                                            .height(240.dp)
                                            .clip(mediaShape)
                                    )
                                } else {
                                    val intrinsicSize = painter.intrinsicSize
                                    val hasIntrinsicSize =
                                        intrinsicSize.isSpecified &&
                                                intrinsicSize.width > 0f &&
                                                intrinsicSize.height > 0f

                                    val imageModifier = if (hasIntrinsicSize) {
                                        Modifier
                                            .wrapContentSize(Alignment.Center)
                                            .aspectRatio(intrinsicSize.width / intrinsicSize.height)
                                            .clip(mediaShape)
                                    } else {
                                        Modifier
                                            .wrapContentSize(Alignment.Center)
                                            .fillMaxWidth()
                                            .clip(mediaShape)
                                    }

                                    SubcomposeAsyncImageContent(
                                        modifier = imageModifier,
                                        contentScale = if (hasIntrinsicSize) ContentScale.Crop else ContentScale.Fit
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { alpha = chromeAlpha }
                            .background(Color.Black.copy(alpha = 0.72f))
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        val fullCredit = stringResource(
                            id = R.string.photo_viewer_credit,
                            activePhoto.author,
                            activePhoto.license
                        )
                        val isDarkScheme = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                        val linkColor = if (isDarkScheme) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        }
                        val creditAnnotated = remember(
                            fullCredit,
                            activePhoto.license,
                            activePhoto.licenseUrl,
                            linkColor
                        ) {
                            buildAnnotatedString {
                                append(fullCredit)
                                activePhoto.licenseUrl?.let { url ->
                                    val start = fullCredit.indexOf(activePhoto.license)
                                    if (start >= 0) {
                                        addLink(
                                            url = LinkAnnotation.Url(
                                                url = url,
                                                styles = TextLinkStyles(
                                                    style = SpanStyle(
                                                        color = linkColor,
                                                        textDecoration = TextDecoration.Underline
                                                    )
                                                )
                                            ),
                                            start = start,
                                            end = start + activePhoto.license.length
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = creditAnnotated,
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
                                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                        contentDescription = null,
                                        tint = linkColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = stringResource(id = R.string.photo_viewer_original_link),
                                        color = linkColor,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }

                FilledTonalIconButton(
                    onClick = triggerButtonDismiss,
                    shapes = IconButtonDefaults.shapes(),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(16.dp)
                        .size(56.dp)
                        .graphicsLayer { alpha = chromeAlpha }
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(id = R.string.cd_photo_viewer_close),
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VehiclePhotoCarouselPreview() {
    val licenseUrl = "https://creativecommons.org/licenses/by-sa/4.0/"
    val samplePhotos = listOf(
        VehiclePhotoItem(
            url = "https://img.felima.dev/vehicles/audi/audi_a3/audi_a3_8v/full/front_34.webp?v=c889ca26",
            angle = "front_34",
            author = "Damian B Oh",
            license = "CC BY-SA 4.0",
            sourceUrl = "https://commons.wikimedia.org/wiki/File:Audi_A3_40_TFSI_8V_FL_Glacier_White_Metallic_(5).jpg",
            licenseUrl = licenseUrl
        ),
        VehiclePhotoItem(
            url = "https://img.felima.dev/vehicles/audi/audi_a3/audi_a3_8v/full/rear_34.webp?v=4fef6d01",
            angle = "rear_34",
            author = "Damian B Oh",
            license = "CC BY-SA 4.0",
            sourceUrl = "https://commons.wikimedia.org/wiki/File:Audi_A3_40_TFSI_8V_FL_Glacier_White_Metallic_(12).jpg",
            licenseUrl = licenseUrl
        ),
        VehiclePhotoItem(
            url = "https://img.felima.dev/vehicles/audi/audi_a3/audi_a3_8v/full/front.webp?v=2eb85ee0",
            angle = "front",
            author = "Damian B Oh",
            license = "CC BY-SA 4.0",
            sourceUrl = "https://commons.wikimedia.org/wiki/File:Audi_A3_40_TFSI_8V_FL_Glacier_White_Metallic_(1).jpg",
            licenseUrl = licenseUrl
        )
    )

    MotumTheme(darkTheme = true) {
        VehiclePhotoCarousel(
            photos = samplePhotos,
            contentPadding = PaddingValues(horizontal = 16.dp)
        )
    }
}