package dev.felima.motum.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import dev.felima.motum.ui.theme.MotumTheme

data class VehiclePhotoItem(
    val url: String,
    val angle: String,
    val author: String,
    val license: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehiclePhotoCarousel(
    photos: List<VehiclePhotoItem>,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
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

        AsyncImage(
            model = photo.url,
            contentDescription = photo.angle,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .maskClip(MaterialTheme.shapes.extraLarge)
        )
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
        VehiclePhotoCarousel(photos = samplePhotos)
    }
}