package com.borabor.movieapp.presentation.screen.home.movieexplore

import androidx.core.os.bundleOf
import androidx.navigation.fragment.findNavController
import com.borabor.movieapp.util.Constants
import com.borabor.movieapp.util.Content
import com.borabor.movieapp.util.Detail
import com.borabor.movieapp.util.BackendRecommendationStore
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.fragment.app.viewModels
import com.borabor.movieapp.R
import com.borabor.movieapp.databinding.FragmentMovieExploreBinding
import com.borabor.movieapp.presentation.adapter.MovieAdapter
import com.borabor.movieapp.presentation.adapter.RecommendationAdapter
import com.borabor.movieapp.presentation.base.BaseFragment
import com.borabor.movieapp.util.playYouTubeVideo
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MovieExploreFragment : BaseFragment<FragmentMovieExploreBinding>(R.layout.fragment_movie_explore) {

    override val viewModel: MovieExploreViewModel by viewModels()

    val adapterTrending = MovieAdapter(isTrending = true) { playTrailer(it) }
    val adapterPopular = MovieAdapter()
    val adapterTopRated = MovieAdapter()
    val adapterNowPlaying = MovieAdapter()
    val adapterUpcoming = MovieAdapter()

    val adapterRecommended = RecommendationAdapter { movie ->
        viewModel.onRecommendedMovieClicked(movie)

        showSnackbar(
            message = "Added to history: ${movie.title}",
            indefinite = false,
            anchor = true
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        manageViewPagerAdapterLifecycle(binding.vpTrendings, true)

        manageRecyclerViewAdapterLifecycle(
            binding.rvRecommend,
            binding.rvPopular,
            binding.rvTopRated,
            binding.rvNowPlaying,
            binding.rvUpcoming
        )

        setupSpinner()
        setupRecommendationSeeAll()

        collectFlows(
            listOf(
                ::collectTrendingMovies,
                ::collectBackendRecommendations,
                ::collectSelectedHistoryText,
                ::collectPopularMovies,
                ::collectTopRatedMovies,
                ::collectNowPlayingMovies,
                ::collectUpcomingMovies,
                ::collectUiState
            )
        )
    }

    private fun playTrailer(movieId: Int) {
        val videoKey = viewModel.getTrendingMovieTrailerKey(movieId)

        if (videoKey.isEmpty()) {
            showSnackbar(
                message = getString(R.string.trending_trailer_error),
                indefinite = false,
                anchor = true
            )
        } else {
            playYouTubeVideo(videoKey)
        }
    }

    private fun setupSpinner() {
        val items = resources.getStringArray(R.array.viable_countries)

        val spinnerAdapter = object : ArrayAdapter<String>(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            items
        ) {
            override fun isEnabled(position: Int): Boolean = position != 0

            override fun getDropDownView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {
                val view: TextView = super.getDropDownView(
                    position,
                    convertView,
                    parent
                ) as TextView

                view.text = items[position].split(",")[0]
                return view
            }
        }

        val listener = object : AdapterView.OnItemSelectedListener, View.OnTouchListener {
            var isTouch = false

            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                if (position == 0) return

                val selectedItem = parent?.getItemAtPosition(position).toString().split(",")
                val countryName = selectedItem[0]
                val countryCode = selectedItem[1]

                view?.let {
                    (it as TextView).text = countryName
                }

                if (isTouch) {
                    viewModel.getNowPlayingMoviesInSelectedRegion(
                        countryName,
                        countryCode
                    )
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}

            override fun onTouch(v: View?, event: MotionEvent?): Boolean {
                isTouch = true
                return false
            }
        }

        binding.spNowPlaying.apply {
            adapter = spinnerAdapter
            onItemSelectedListener = listener
            setOnTouchListener(listener)
        }
    }

    private fun setupRecommendationSeeAll() {
        binding.tvRecommendSeeAll.setOnClickListener {
            BackendRecommendationStore.recommendations = viewModel.backendRecommendations.value

            val bundle = bundleOf(
                Constants.CONTENT_TYPE to Content.RECOMMENDATIONS,
                Constants.DETAIL_TYPE to Detail.MOVIE,
                Constants.GENRE_ID to 0,
                Constants.LIST_ID to null,
                Constants.TITLE to getString(R.string.title_recommended_for_you),
                Constants.BACKGROUND_COLOR to 0,
                Constants.REGION to null
            )

            findNavController().navigate(
                R.id.action_global_seeAllFragment,
                bundle
            )
        }
    }

    private suspend fun collectTrendingMovies() {
        viewModel.trendingMovies.collect { trendingMovies ->
            adapterTrending.submitList(trendingMovies.take(10))
        }
    }

    private suspend fun collectBackendRecommendations() {
        viewModel.backendRecommendations.collect { recommendations ->
            adapterRecommended.submitList(recommendations)
        }
    }

    private suspend fun collectSelectedHistoryText() {
        viewModel.selectedHistoryText.collect { text ->
            binding.tvRecommendationHistory.text = text
        }
    }

    private suspend fun collectPopularMovies() {
        viewModel.popularMovies.collect { popularMovies ->
            adapterPopular.submitList(popularMovies)
        }
    }

    private suspend fun collectTopRatedMovies() {
        viewModel.topRatedMovies.collect { topRatedMovies ->
            adapterTopRated.submitList(topRatedMovies)
        }
    }

    private suspend fun collectNowPlayingMovies() {
        viewModel.nowPlayingMovies.collect { nowPlayingMovies ->
            adapterNowPlaying.submitList(nowPlayingMovies)
        }
    }

    private suspend fun collectUpcomingMovies() {
        viewModel.upcomingMovies.collect { upcomingMovies ->
            adapterUpcoming.submitList(upcomingMovies)
        }
    }

    private suspend fun collectUiState() {
        viewModel.uiState.collect { state ->
            if (state.isError) {
                showSnackbar(
                    message = state.errorText!!,
                    actionText = getString(R.string.button_retry),
                    anchor = true
                ) {
                    viewModel.retryConnection {
                        viewModel.initRequests()
                    }
                }
            }
        }
    }
}