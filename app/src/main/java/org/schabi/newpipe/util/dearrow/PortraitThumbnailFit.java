package org.schabi.newpipe.util.dearrow;

import android.graphics.drawable.Drawable;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.squareup.picasso.Callback;

import org.schabi.newpipe.R;

/**
 * Letterboxes portrait thumbnails (e.g. YouTube Shorts) in list rows instead of cropping them to
 * the row's landscape frame.
 *
 * <p>Upstream fixed this in v5.7.0 ({@code 515d15c25}) inside its own DeArrow binder, which the
 * fork replaces with its own DeArrow, so the fork carries its own version. It applies to every
 * opted-in row whether DeArrow is on or not; it lives in this package because the package holds
 * the fork's code.</p>
 *
 * <p>A row opts its thumbnail view in with {@link #reset} at bind time. That records the scale
 * type the layout declared (normally {@code centerCrop}) and restores it, since a recycled view
 * may still carry the previous item's {@code fitCenter}. Whenever a new image lands,
 * {@link #fit} picks {@code fitCenter} for a portrait drawable and the recorded type otherwise.
 * Views that never opted in -- the video-detail header and the play queue, which share
 * {@link DeArrowItemController} with the list rows -- are left exactly as they are.</p>
 */
public final class PortraitThumbnailFit {
    private PortraitThumbnailFit() {
    }

    /**
     * Opt a list thumbnail in and restore its layout scale type for a fresh bind. Call before
     * starting the row's thumbnail load.
     *
     * @param view the row's thumbnail view
     */
    public static void reset(@NonNull final ImageView view) {
        final Object base = view.getTag(R.id.portrait_fit_base_scale_type);
        if (base instanceof ImageView.ScaleType) {
            view.setScaleType((ImageView.ScaleType) base);
        } else {
            // First bind of this view: the scale type is still the one the layout inflated.
            view.setTag(R.id.portrait_fit_base_scale_type, view.getScaleType());
        }
    }

    /**
     * Fit the image the view shows now: {@code fitCenter} if it is portrait, the layout's own
     * scale type otherwise. A no-op for a view that was never opted in with {@link #reset}.
     *
     * @param view the thumbnail view, after its drawable changed
     */
    public static void fit(@NonNull final ImageView view) {
        final Object base = view.getTag(R.id.portrait_fit_base_scale_type);
        if (!(base instanceof ImageView.ScaleType)) {
            return;
        }
        final Drawable drawable = view.getDrawable();
        final boolean portrait = drawable != null
                && isPortrait(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
        view.setScaleType(portrait ? ImageView.ScaleType.FIT_CENTER : (ImageView.ScaleType) base);
    }

    /**
     * A Picasso callback that runs {@link #fit} once the load has put its image (or its error
     * drawable) on the view.
     *
     * @param view the view the load targets
     * @return the callback to pass to {@code into(view, callback)}
     */
    @NonNull
    public static Callback fitWhenLoaded(@NonNull final ImageView view) {
        return new Callback() {
            @Override
            public void onSuccess() {
                fit(view);
            }

            @Override
            public void onError(final Exception e) {
                // The error drawable is on the view now; fit that rather than the last image.
                fit(view);
            }
        };
    }

    /**
     * Whether an image of this intrinsic size is portrait. A drawable without an intrinsic size
     * reports -1, which counts as not portrait.
     *
     * @param width  intrinsic width in pixels
     * @param height intrinsic height in pixels
     * @return true only for a real size that is taller than it is wide
     */
    static boolean isPortrait(final int width, final int height) {
        return width > 0 && height > width;
    }
}
