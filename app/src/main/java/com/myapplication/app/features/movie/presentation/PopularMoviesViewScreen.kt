package com.myapplication.app.features.movie.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.myapplication.app.features.movie.domain.model.MovieModel
import org.koin.androidx.compose.koinViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer

@Composable
fun PopularMoviesViewScreen(movies: List<MovieModel>, viewModel: PopularMoviesViewModel = koinViewModel()) {
    val uiState by viewModel.state.collectAsState()
    Box(modifier = Modifier.fillMaxSize()) {
        when (uiState) {
            is PopularMoviesViewModel.UiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            is PopularMoviesViewModel.UiState.Success -> {
                val movieList = (uiState as PopularMoviesViewModel.UiState.Success).movies
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    items(movieList.size) {
                        CardMovie(movie = movieList[it], viewModel)
                    }
                }
            }
            is PopularMoviesViewModel.UiState.Error -> {
                // Optionally show error message
                Text(
                    text = (uiState as PopularMoviesViewModel.UiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
fun CardMovie(movie: MovieModel, viewModel: PopularMoviesViewModel) {
    var pressed by remember { mutableStateOf(false) }

    OutlinedCard(
        modifier = Modifier
            .padding(4.dp)
            .fillMaxSize()
            .graphicsLayer(
                scaleX = if (pressed) 0.97f else 1f,
                scaleY = if (pressed) 0.97f else 1f
            ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 10.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.7f)
            ) {
                AsyncImage(
                    model = movie.pathUrl.value,
                    contentDescription = movie.title,
                    modifier = Modifier
                        .fillMaxSize()
                )

                // Gradiente en la parte inferior para mejorar visibilidad del texto
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xAA000000))
                            )
                        )
                )
            }

            Text(
                text = movie.title,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth(),
                maxLines = 2,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )

            StarRating(
                rating = movie.rating,
                onRatingChanged = { viewModel.rateMovie(movie.id, it) }
            )
        }
    }
}


@Composable
fun StarRating(
    rating: Int,
    onRatingChanged: (Int) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..5) {
            IconButton(onClick = { onRatingChanged(i) }) {
                Icon(
                    imageVector = if (i <= rating) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "$i corazones",
                    tint = if (i <= rating) Color(0xFFFF4081) else Color.Gray,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}