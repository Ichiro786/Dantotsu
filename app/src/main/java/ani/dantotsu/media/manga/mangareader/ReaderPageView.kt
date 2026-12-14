package ani.dantotsu.media.manga.mangareader

import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ani.dantotsu.NoGestureSubsamplingImageView
import ani.dantotsu.R
import com.alexvasilkov.gestures.views.GestureFrameLayout
import com.google.android.material.button.MaterialButton

/**
 * Builds one reader page: a zoomable frame holding the image, its loading spinner and a cover view.
 * Child ids match what the reader code looks up with `findViewById`.
 */
fun readerPageView(context: Context): GestureFrameLayout {
    val matchParent = ViewGroup.LayoutParams.MATCH_PARENT
    val wrap = ViewGroup.LayoutParams.WRAP_CONTENT
    return GestureFrameLayout(context).apply {
        layoutParams = RecyclerView.LayoutParams(matchParent, matchParent)
        controller.settings.apply {
            disableGestures()
            doubleTapZoom = 1.5f
            maxZoom = 6f
            isRestrictRotation = true
            isRotationEnabled = true
        }
        addView(
            FrameLayout(context).apply {
                addView(
                    NoGestureSubsamplingImageView(context, null).apply {
                        id = R.id.imgProgImageNoGestures
                        isFocusable = false
                        isPanEnabled = false
                        isZoomEnabled = false
                    },
                    FrameLayout.LayoutParams(matchParent, matchParent, Gravity.CENTER)
                )
                // M3 Expressive contained loading indicator (same view the WebGPU reader uses).
                addView(
                    LayoutInflater.from(context).inflate(R.layout.item_reader_loading_indicator, this, false).apply {
                        id = R.id.imgProgProgress
                    },
                    FrameLayout.LayoutParams(wrap, wrap, Gravity.CENTER)
                )
                addView(View(context).apply { id = R.id.imgProgCover }, FrameLayout.LayoutParams(matchParent, matchParent))
                // Shown instead of an endless spinner when a page could not be loaded (ImageAdapter.loadImage).
                addView(
                    LinearLayout(context).apply {
                        id = R.id.imgProgError
                        orientation = LinearLayout.VERTICAL
                        gravity = Gravity.CENTER
                        visibility = View.GONE
                        val pad = (16 * resources.displayMetrics.density).toInt()
                        setPadding(pad, pad, pad, pad)
                        addView(TextView(context).apply {
                            gravity = Gravity.CENTER
                            setText(R.string.reader_page_failed)
                            textSize = 14f
                        })
                        addView(
                            MaterialButton(context).apply {
                                id = R.id.imgProgRetry
                                setText(R.string.reader_retry)
                                setIconResource(R.drawable.ic_round_refresh_24)
                            },
                            LinearLayout.LayoutParams(wrap, wrap).apply { topMargin = pad / 2 }
                        )
                    },
                    FrameLayout.LayoutParams(wrap, wrap, Gravity.CENTER)
                )
            },
            FrameLayout.LayoutParams(matchParent, matchParent)
        )
    }
}
