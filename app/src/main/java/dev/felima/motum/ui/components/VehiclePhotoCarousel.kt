package dev.felima.motum.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BrokenImage
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImagePainter
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import dev.felima.motum.ui.theme.MotumTheme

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
    onPhotoClick: (index: Int, photo: VehiclePhotoItem) -> Unit = { _, _ ->}
) {
    if (photos.isEmpty()) return

    val carouselState = rememberCarouselState { photos.size }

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
                .clickable { onPhotoClick(index, photo) }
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
}

@Preview(showBackground = true)
@Composable
private fun VehiclePhotoCarouselPreview() {
    val samplePhotos = listOf(
        VehiclePhotoItem(
            url = "https://img.felima.dev/vehicles/audi/audi_a3/audi_a3_8v/full/front_34.webp?v=c889ca26",
            angle = "front_34",
            author = "Damian B Oh",
            license = "CC BY-SA 4.0"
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