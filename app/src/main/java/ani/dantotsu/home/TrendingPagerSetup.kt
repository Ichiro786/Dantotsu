package ani.dantotsu.home

import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import ani.dantotsu.MediaPageTransformer
import ani.dantotsu.R
import ani.dantotsu.media.MediaAdaptor
import ani.dantotsu.settings.saving.PrefManager
import ani.dantotsu.settings.saving.PrefName

private const val TRENDING_AUTO_SCROLL_DELAY_MS = 4000L

/** Auto-advance state of one trending pager, kept in the pager's tag. */
private class TrendingAutoScroll(private val pager: ViewPager2) {
    var paused = false
    val advance = Runnable { pager.currentItem += 1 }

    fun schedule() {
        pager.removeCallbacks(advance)
        if (!paused && PrefManager.getVal(PrefName.TrendingScroller)) {
            pager.postDelayed(advance, TRENDING_AUTO_SCROLL_DELAY_MS)
        }
    }
}

/**
 * Shared setup for the trending carousel on the Anime and Manga pages: adapter, page transformer
 * and the optional auto-advance (driven by the pager's own message queue, so nothing is left
 * running once the view is gone). The page callback is registered once per pager (it used to be
 * added again on every season tap / refresh, stacking advances), and the fragment pauses it in
 * onPause.
 */
fun ViewPager2.setupTrending(adaptor: MediaAdaptor) {
    this.adapter = adaptor
    offscreenPageLimit = 3
    getChildAt(0).overScrollMode = RecyclerView.OVER_SCROLL_NEVER
    setPageTransformer(MediaPageTransformer())
    if (getTag(R.id.trending_auto_scroll) == null) {
        val auto = TrendingAutoScroll(this)
        setTag(R.id.trending_auto_scroll, auto)
        registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                auto.schedule()
            }
        })
    }
}

fun ViewPager2.pauseTrendingAutoScroll() {
    val auto = getTag(R.id.trending_auto_scroll) as? TrendingAutoScroll ?: return
    auto.paused = true
    removeCallbacks(auto.advance)
}

fun ViewPager2.resumeTrendingAutoScroll() {
    val auto = getTag(R.id.trending_auto_scroll) as? TrendingAutoScroll ?: return
    auto.paused = false
    auto.schedule()
}
