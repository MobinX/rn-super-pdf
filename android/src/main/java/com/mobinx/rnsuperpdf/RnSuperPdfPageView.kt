package com.mobinx.rnsuperpdf

import android.content.Context
import android.graphics.*
import expo.modules.kotlin.AppContext
import expo.modules.kotlin.views.ExpoView

/**
 * Individual page view component for rendering a single PDF page with overlays
 */
class RnSuperPdfPageView(context: Context, appContext: AppContext) : ExpoView(context, appContext) {
    
    private var pageIndex: Int = 0
    private var highlights: List<Map<String, Any>> = emptyList()
    
    private val highlightPaint = Paint().apply {
        style = Paint.Style.FILL
        alpha = 100 // Semi-transparent
    }
    
    init {
        setWillNotDraw(false)
    }
    
    fun setPageIndex(index: Int) {
        pageIndex = index
        invalidate()
    }
    
    fun setHighlights(highlightList: List<Map<String, Any>>) {
        highlights = highlightList
        invalidate()
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        // Draw highlight overlays
        for (highlight in highlights) {
            val startX = (highlight["startX"] as? Number)?.toFloat() ?: continue
            val startY = (highlight["startY"] as? Number)?.toFloat() ?: continue
            val endX = (highlight["endX"] as? Number)?.toFloat() ?: continue
            val endY = (highlight["endY"] as? Number)?.toFloat() ?: continue
            val color = (highlight["color"] as? String) ?: "#FFFF00"
            
            highlightPaint.color = Color.parseColor(color)
            
            // Draw highlight rectangle
            canvas.drawRect(startX, startY, endX, endY, highlightPaint)
        }
    }
    
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        // TODO: Get actual page dimensions from PDF
        // For now, use default sizing
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }
}
