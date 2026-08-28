package com.example.entrecopasbar.ui

import android.content.Context
import android.util.AttributeSet
import android.widget.VideoView

/**
 * Soy un componente de vista de video personalizado.
 * Mi propósito es ajustar el tamaño del video para que ocupe toda la pantalla manteniendo su relación de aspecto.
 */
class FullScreenVideoView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : VideoView(context, attrs, defStyleAttr) {

    private var videoWidth = 0
    private var videoHeight = 0

    fun setVideoSize(width: Int, height: Int) {
        videoWidth = width
        videoHeight = height
        requestLayout()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val parentHeight = MeasureSpec.getSize(heightMeasureSpec)

        if (videoWidth > 0 && videoHeight > 0) {
            val videoAspectRatio = videoWidth.toFloat() / videoHeight.toFloat()
            val newWidth = (parentHeight * videoAspectRatio).toInt()
            setMeasuredDimension(newWidth, parentHeight)
        } else {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        }
    }
}
