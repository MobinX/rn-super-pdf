package com.mobinx.rnsuperpdf

import android.content.Context
import android.graphics.*
import android.util.Base64
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import androidx.core.view.GestureDetectorCompat
import com.shockwave.pdfium.PdfDocument
import com.shockwave.pdfium.PdfiumCore
import expo.modules.kotlin.AppContext
import expo.modules.kotlin.viewevent.EventDispatcher
import expo.modules.kotlin.views.ExpoView
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.max
import kotlin.math.min

/**
 * Main PDF Document view that handles PDFium rendering, gestures, and text selection
 */
class RnSuperPdfDocumentView(context: Context, appContext: AppContext) : ExpoView(context, appContext) {
    
    // Event dispatchers
    private val onZoomChange by EventDispatcher()
    private val onPanChange by EventDispatcher()
    private val onUserDragStart by EventDispatcher()
    private val onUserDragEnd by EventDispatcher()
    private val onLinkClicked by EventDispatcher()
    private val onDocumentLoaded by EventDispatcher()
    private val onDocumentError by EventDispatcher()
    
    // PDFium core
    private var pdfiumCore: PdfiumCore? = null
    private var pdfDocument: PdfDocument? = null
    private var pageCount: Int = 0
    private var currentFilePath: String? = null
    
    // Rendering state
    private val pageBitmapCache = LruBitmapCache(maxSize = 20 * 1024 * 1024) // 20MB cache
    private val paint = Paint().apply {
        isAntiAlias = true
        isFilterBitmap = true
        isDither = true
    }
    
    // Zoom and pan state
    private var zoomPercentage: Float = 100f
    private var minZoomPercentage: Float = 50f
    private var maxZoomPercentage: Float = 500f
    private var panOffsetX: Float = 0f
    private var panOffsetY: Float = 0f
    
    // Matrix for zoom/pan transformations
    private val matrix = Matrix()
    
    // Gesture detection
    private val scaleGestureDetector: ScaleGestureDetector
    private val gestureDetector: GestureDetectorCompat
    
    // Styling
    private var dragBGColor: Int = Color.parseColor("#FFEB3B")
    private var dragTextColor: Int = Color.parseColor("#000000")
    private var handlerColor: Int = Color.parseColor("#FFC107")
    
    // Text selection state
    private var isSelecting: Boolean = false
    private var selectionStartX: Float = 0f
    private var selectionStartY: Float = 0f
    private var selectionEndX: Float = 0f
    private var selectionEndY: Float = 0f
    
    private val selectionPaint = Paint().apply {
        color = Color.parseColor("#FFEB3B")
        alpha = 100
        style = Paint.Style.FILL
    }
    
    private val handlerPaint = Paint().apply {
        color = Color.parseColor("#FFC107")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    
    init {
        setWillNotDraw(false) // Enable onDraw
        
        pdfiumCore = PdfiumCore(context)
        
        // Scale gesture detector for pinch-to-zoom
        scaleGestureDetector = ScaleGestureDetector(context, ScaleListener())
        
        // Gesture detector for pan, tap, long press
        gestureDetector = GestureDetectorCompat(context, GestureListener())
    }
    
    // ========================================================================
    // Public API - Called from Module
    // ========================================================================
    
    fun loadDocument(filePath: String, isUrl: Boolean) {
        try {
            val file = if (isUrl) {
                // TODO: Download file from URL
                File(filePath)
            } else {
                File(filePath)
            }
            
            if (!file.exists()) {
                onDocumentError(mapOf("error" to "File not found: $filePath"))
                return
            }
            
            // Close previous document if exists
            pdfiumCore?.closeDocument(pdfDocument)
            pageBitmapCache.clear()
            
            // Open new document
            pdfDocument = pdfiumCore?.newDocument(file)
            pageCount = pdfiumCore?.getPageCount(pdfDocument) ?: 0
            currentFilePath = filePath
            
            onDocumentLoaded(mapOf("pageCount" to pageCount))
            invalidate()
        } catch (e: Exception) {
            onDocumentError(mapOf("error" to e.message))
        }
    }
    
    fun setZoomPercentage(percentage: Float) {
        val clamped = percentage.coerceIn(minZoomPercentage, maxZoomPercentage)
        if (zoomPercentage != clamped) {
            zoomPercentage = clamped
            pageBitmapCache.clear() // Clear cache on zoom change
            updateMatrix()
            onZoomChange(mapOf("zoomPercentage" to zoomPercentage))
            invalidate()
        }
    }
    
    fun getZoomPercentage(): Float = zoomPercentage
    
    fun setMinZoom(min: Float) {
        minZoomPercentage = min
    }
    
    fun setMaxZoom(max: Float) {
        maxZoomPercentage = max
    }
    
    fun getPageCount(): Int = pageCount
    
    fun setDragBGColor(color: Int) {
        dragBGColor = color
        selectionPaint.color = color
        invalidate()
    }
    
    fun setDragTextColor(color: Int) {
        dragTextColor = color
        invalidate()
    }
    
    fun setHandlerColor(color: Int) {
        handlerColor = color
        handlerPaint.color = color
        invalidate()
    }
    
    private fun updateMatrix() {
        matrix.reset()
        val scale = zoomPercentage / 100f
        matrix.postScale(scale, scale)
        matrix.postTranslate(panOffsetX, panOffsetY)
    }
    
    // ========================================================================
    // Page Rendering
    // ========================================================================
    
    fun getPageImage(pageIndex: Int): String {
        if (pdfDocument == null || pageIndex >= pageCount || pageIndex < 0) {
            return ""
        }
        
        try {
            pdfiumCore?.openPage(pdfDocument, pageIndex)
            
            val width = pdfiumCore?.getPageWidth(pdfDocument, pageIndex) ?: 0
            val height = pdfiumCore?.getPageHeight(pdfDocument, pageIndex) ?: 0
            
            if (width == 0 || height == 0) return ""
            
            // Render at 100% scale for export
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            pdfiumCore?.renderPageBitmap(pdfDocument, bitmap, pageIndex, 0, 0, width, height)
            
            // Convert to base64
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            val base64 = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
            
            bitmap.recycle()
            return base64
        } catch (e: Exception) {
            return ""
        }
    }
    
    fun getPageDimensions(pageIndex: Int): Map<String, Int> {
        if (pdfDocument == null || pageIndex >= pageCount) {
            return mapOf("width" to 0, "height" to 0)
        }
        
        try {
            pdfiumCore?.openPage(pdfDocument, pageIndex)
            val width = pdfiumCore?.getPageWidth(pdfDocument, pageIndex) ?: 0
            val height = pdfiumCore?.getPageHeight(pdfDocument, pageIndex) ?: 0
            
            return mapOf("width" to width, "height" to height)
        } catch (e: Exception) {
            return mapOf("width" to 0, "height" to 0)
        }
    }
    
    private fun renderPage(pageIndex: Int, targetWidth: Int, targetHeight: Int): Bitmap? {
        if (pdfDocument == null || pageIndex >= pageCount || pageIndex < 0) {
            return null
        }
        
        val cacheKey = "page_${pageIndex}_${targetWidth}_${targetHeight}"
        
        // Check cache first
        pageBitmapCache.get(cacheKey)?.let { return it }
        
        try {
            pdfiumCore?.openPage(pdfDocument, pageIndex)
            
            val pageWidth = pdfiumCore?.getPageWidth(pdfDocument, pageIndex) ?: 0
            val pageHeight = pdfiumCore?.getPageHeight(pdfDocument, pageIndex) ?: 0
            
            if (pageWidth == 0 || pageHeight == 0) return null
            
            // Calculate scaled dimensions
            val scale = zoomPercentage / 100f
            val scaledWidth = (pageWidth * scale).toInt()
            val scaledHeight = (pageHeight * scale).toInt()
            
            // Create bitmap
            val bitmap = Bitmap.createBitmap(scaledWidth, scaledHeight, Bitmap.Config.ARGB_8888)
            
            // Render page
            pdfiumCore?.renderPageBitmap(
                pdfDocument,
                bitmap,
                pageIndex,
                0, 0,
                scaledWidth, scaledHeight
            )
            
            // Cache the bitmap
            pageBitmapCache.put(cacheKey, bitmap)
            
            return bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
    
    fun extractTextFromPage(pageIndex: Int): String {
        if (pdfDocument == null || pageIndex >= pageCount || pageIndex < 0) {
            return ""
        }
        
        try {
            pdfiumCore?.openPage(pdfDocument, pageIndex)
            
            // Get text from page using PDFium textPage API
            val textPage = pdfiumCore?.openTextPage(pdfDocument, pageIndex)
            val charCount = pdfiumCore?.textCountChars(textPage) ?: 0
            
            if (charCount == 0) {
                pdfiumCore?.closeTextPage(textPage)
                return ""
            }
            
            // Extract text
            val text = pdfiumCore?.textGetText(textPage, 0, charCount) ?: ""
            
            pdfiumCore?.closeTextPage(textPage)
            return text
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }
    
    fun getTextBoundingBoxes(pageIndex: Int): List<Map<String, Any>> {
        if (pdfDocument == null || pageIndex >= pageCount || pageIndex < 0) {
            return emptyList()
        }
        
        try {
            pdfiumCore?.openPage(pdfDocument, pageIndex)
            
            val textPage = pdfiumCore?.openTextPage(pdfDocument, pageIndex)
            val charCount = pdfiumCore?.textCountChars(textPage) ?: 0
            
            if (charCount == 0) {
                pdfiumCore?.closeTextPage(textPage)
                return emptyList()
            }
            
            val boxes = mutableListOf<Map<String, Any>>()
            
            // Get bounding box for each character
            for (i in 0 until charCount) {
                val rect = pdfiumCore?.textGetCharBox(textPage, i)
                val char = pdfiumCore?.textGetText(textPage, i, 1)
                
                if (rect != null && char != null) {
                    boxes.add(mapOf(
                        "x" to rect.left,
                        "y" to rect.top,
                        "width" to (rect.right - rect.left),
                        "height" to (rect.bottom - rect.top),
                        "text" to char
                    ))
                }
            }
            
            pdfiumCore?.closeTextPage(textPage)
            return boxes
        } catch (e: Exception) {
            e.printStackTrace()
            return emptyList()
        }
    }
    
    fun searchText(query: String): List<Map<String, Any>> {
        if (pdfDocument == null || query.isEmpty()) {
            return emptyList()
        }
        
        val results = mutableListOf<Map<String, Any>>()
        
        try {
            for (pageIndex in 0 until pageCount) {
                pdfiumCore?.openPage(pdfDocument, pageIndex)
                val pageText = extractTextFromPage(pageIndex)
                
                // Simple text search (case-insensitive)
                val lowerQuery = query.lowercase()
                val lowerText = pageText.lowercase()
                var index = lowerText.indexOf(lowerQuery)
                
                while (index != -1) {
                    // TODO: Get actual coordinates from text position
                    results.add(mapOf(
                        "pageIndex" to pageIndex,
                        "text" to pageText.substring(index, index + query.length),
                        "startX" to 0,
                        "startY" to 0,
                        "endX" to 0,
                        "endY" to 0
                    ))
                    
                    index = lowerText.indexOf(lowerQuery, index + 1)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        return results
    }
    
    fun scrollToPage(pageIndex: Int) {
        // TODO: Calculate offset and scroll to page
    }
    
    // ========================================================================
    // Touch & Gesture Handling
    // ========================================================================
    
    override fun onTouchEvent(event: MotionEvent): Boolean {
        var handled = scaleGestureDetector.onTouchEvent(event)
        handled = gestureDetector.onTouchEvent(event) || handled
        
        // Handle text selection drag
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                // Check if long press initiated selection
            }
            MotionEvent.ACTION_MOVE -> {
                if (isSelecting) {
                    selectionEndX = event.x
                    selectionEndY = event.y
                    invalidate()
                }
            }
            MotionEvent.ACTION_UP -> {
                if (isSelecting) {
                    handleSelectionEnd()
                }
            }
        }
        
        return handled || super.onTouchEvent(event)
    }
    
    private inner class ScaleListener : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            val scaleFactor = detector.scaleFactor
            val newZoom = (zoomPercentage * scaleFactor).coerceIn(minZoomPercentage, maxZoomPercentage)
            
            if (newZoom != zoomPercentage) {
                setZoomPercentage(newZoom)
            }
            
            return true
        }
    }
    
    private inner class GestureListener : GestureDetector.SimpleOnGestureListener() {
        override fun onScroll(
            e1: MotionEvent?,
            e2: MotionEvent,
            distanceX: Float,
            distanceY: Float
        ): Boolean {
            if (!isSelecting) {
                panOffsetX -= distanceX
                panOffsetY -= distanceY
                
                updateMatrix()
                
                onPanChange(mapOf(
                    "offsetX" to panOffsetX,
                    "offsetY" to panOffsetY
                ))
                
                invalidate()
                return true
            }
            return false
        }
        
        override fun onDoubleTap(e: MotionEvent): Boolean {
            // Toggle between 100% and 200% zoom
            val targetZoom = if (zoomPercentage <= 100f) 200f else 100f
            setZoomPercentage(targetZoom)
            return true
        }
        
        override fun onLongPress(e: MotionEvent) {
            // Initiate text selection
            isSelecting = true
            selectionStartX = e.x
            selectionStartY = e.y
            selectionEndX = e.x
            selectionEndY = e.y
            
            onUserDragStart(mapOf(
                "startX" to selectionStartX,
                "startY" to selectionStartY,
                "endX" to selectionEndX,
                "endY" to selectionEndY
            ))
        }
    }
    
    private fun handleSelectionEnd() {
        isSelecting = false
        
        // Extract text from selection coordinates
        val selectedText = extractTextFromSelection(
            selectionStartX, selectionStartY,
            selectionEndX, selectionEndY
        )
        
        // Get text positions within selection
        val textPositions = getTextBoxesInSelection(
            selectionStartX, selectionStartY,
            selectionEndX, selectionEndY
        )
        
        // Transform screen coordinates to PDF coordinates
        val scale = zoomPercentage / 100f
        val pdfStartX = (selectionStartX - panOffsetX) / scale
        val pdfStartY = (selectionStartY - panOffsetY) / scale
        val pdfEndX = (selectionEndX - panOffsetX) / scale
        val pdfEndY = (selectionEndY - panOffsetY) / scale
        
        onUserDragEnd(mapOf(
            "startX" to pdfStartX,
            "startY" to pdfStartY,
            "endX" to pdfEndX,
            "endY" to pdfEndY,
            "highlightedText" to selectedText,
            "highlightedTextPositions" to textPositions
        ))
        
        invalidate()
    }
    
    private fun extractTextFromSelection(
        startX: Float, startY: Float,
        endX: Float, endY: Float
    ): String {
        if (pdfDocument == null) return ""
        
        try {
            // Transform screen coordinates to PDF coordinates
            val scale = zoomPercentage / 100f
            val pdfStartX = (min(startX, endX) - panOffsetX) / scale
            val pdfStartY = (min(startY, endY) - panOffsetY) / scale
            val pdfEndX = (max(startX, endX) - panOffsetX) / scale
            val pdfEndY = (max(startY, endY) - panOffsetY) / scale
            
            // For now, extract from first visible page
            // TODO: Handle multi-page selection
            val pageIndex = 0
            pdfiumCore?.openPage(pdfDocument, pageIndex)
            
            val textPage = pdfiumCore?.openTextPage(pdfDocument, pageIndex)
            val charCount = pdfiumCore?.textCountChars(textPage) ?: 0
            
            if (charCount == 0) {
                pdfiumCore?.closeTextPage(textPage)
                return ""
            }
            
            val selectedChars = StringBuilder()
            
            // Check each character if it's within selection bounds
            for (i in 0 until charCount) {
                val rect = pdfiumCore?.textGetCharBox(textPage, i)
                val char = pdfiumCore?.textGetText(textPage, i, 1)
                
                if (rect != null && char != null) {
                    val charCenterX = (rect.left + rect.right) / 2
                    val charCenterY = (rect.top + rect.bottom) / 2
                    
                    if (charCenterX >= pdfStartX && charCenterX <= pdfEndX &&
                        charCenterY >= pdfStartY && charCenterY <= pdfEndY) {
                        selectedChars.append(char)
                    }
                }
            }
            
            pdfiumCore?.closeTextPage(textPage)
            return selectedChars.toString()
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }
    
    private fun getTextBoxesInSelection(
        startX: Float, startY: Float,
        endX: Float, endY: Float
    ): List<Map<String, Any>> {
        if (pdfDocument == null) return emptyList()
        
        try {
            // Transform screen coordinates to PDF coordinates
            val scale = zoomPercentage / 100f
            val pdfStartX = (min(startX, endX) - panOffsetX) / scale
            val pdfStartY = (min(startY, endY) - panOffsetY) / scale
            val pdfEndX = (max(startX, endX) - panOffsetX) / scale
            val pdfEndY = (max(startY, endY) - panOffsetY) / scale
            
            val pageIndex = 0
            pdfiumCore?.openPage(pdfDocument, pageIndex)
            
            val textPage = pdfiumCore?.openTextPage(pdfDocument, pageIndex)
            val charCount = pdfiumCore?.textCountChars(textPage) ?: 0
            
            if (charCount == 0) {
                pdfiumCore?.closeTextPage(textPage)
                return emptyList()
            }
            
            val boxes = mutableListOf<Map<String, Any>>()
            
            for (i in 0 until charCount) {
                val rect = pdfiumCore?.textGetCharBox(textPage, i)
                val char = pdfiumCore?.textGetText(textPage, i, 1)
                
                if (rect != null && char != null) {
                    val charCenterX = (rect.left + rect.right) / 2
                    val charCenterY = (rect.top + rect.bottom) / 2
                    
                    if (charCenterX >= pdfStartX && charCenterX <= pdfEndX &&
                        charCenterY >= pdfStartY && charCenterY <= pdfEndY) {
                        boxes.add(mapOf(
                            "x" to rect.left,
                            "y" to rect.top,
                            "width" to (rect.right - rect.left),
                            "height" to (rect.bottom - rect.top),
                            "text" to char
                        ))
                    }
                }
            }
            
            pdfiumCore?.closeTextPage(textPage)
            return boxes
        } catch (e: Exception) {
            e.printStackTrace()
            return emptyList()
        }
    }
    
    // ========================================================================
    // Drawing
    // ========================================================================
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        if (pdfDocument == null) {
            drawPlaceholder(canvas)
            return
        }
        
        // Draw white background
        canvas.drawColor(Color.WHITE)
        
        // Save canvas state
        val saveCount = canvas.save()
        
        // Apply zoom and pan transformation
        canvas.concat(matrix)
        
        // Calculate and render visible pages
        renderVisiblePages(canvas)
        
        // Restore canvas
        canvas.restoreToCount(saveCount)
        
        // Draw text selection overlay if active
        if (isSelecting) {
            drawSelection(canvas)
        }
    }
    
    private fun renderVisiblePages(canvas: Canvas) {
        // For simplicity, render pages vertically stacked
        var currentY = 0f
        val pageSpacing = 20f // Gap between pages
        
        // Determine which pages are visible based on current view
        val visibleRect = RectF(
            -panOffsetX / (zoomPercentage / 100f),
            -panOffsetY / (zoomPercentage / 100f),
            (-panOffsetX + width) / (zoomPercentage / 100f),
            (-panOffsetY + height) / (zoomPercentage / 100f)
        )
        
        for (pageIndex in 0 until minOf(pageCount, 10)) { // Limit to first 10 pages for demo
            try {
                pdfiumCore?.openPage(pdfDocument, pageIndex)
                
                val pageWidth = pdfiumCore?.getPageWidth(pdfDocument, pageIndex) ?: 0
                val pageHeight = pdfiumCore?.getPageHeight(pdfDocument, pageIndex) ?: 0
                
                if (pageWidth == 0 || pageHeight == 0) continue
                
                val pageRect = RectF(0f, currentY, pageWidth.toFloat(), currentY + pageHeight)
                
                // Check if page is visible
                if (RectF.intersects(pageRect, visibleRect)) {
                    // Render this page
                    val bitmap = renderPage(pageIndex, pageWidth, pageHeight)
                    if (bitmap != null) {
                        canvas.drawBitmap(bitmap, 0f, currentY, paint)
                    }
                }
                
                currentY += pageHeight + pageSpacing
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    private fun drawSelection(canvas: Canvas) {
        // Draw semi-transparent selection rectangle
        val left = min(selectionStartX, selectionEndX)
        val top = min(selectionStartY, selectionEndY)
        val right = max(selectionStartX, selectionEndX)
        val bottom = max(selectionStartY, selectionEndY)
        
        canvas.drawRect(left, top, right, bottom, selectionPaint)
        
        // Draw drag handlers (circles at corners)
        val handleRadius = 20f
        canvas.drawCircle(selectionStartX, selectionStartY, handleRadius, handlerPaint)
        canvas.drawCircle(selectionEndX, selectionEndY, handleRadius, handlerPaint)
    }
    
    private fun drawPlaceholder(canvas: Canvas) {
        canvas.drawColor(Color.LTGRAY)
        
        val text = "Loading PDF..."
        val textPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 40f
            textAlign = Paint.Align.CENTER
        }
        
        canvas.drawText(text, width / 2f, height / 2f, textPaint)
    }
    
    // ========================================================================
    // Cleanup
    // ========================================================================
    
    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        pdfiumCore?.closeDocument(pdfDocument)
        pageBitmapCache.clear()
    }
    
    // ========================================================================
    // Bitmap Cache
    // ========================================================================
    
    private class LruBitmapCache(private val maxSize: Int) {
        private val cache = LinkedHashMap<String, Bitmap>(16, 0.75f, true)
        private var currentSize = 0
        
        fun get(key: String): Bitmap? = cache[key]
        
        fun put(key: String, bitmap: Bitmap) {
            val bitmapSize = bitmap.byteCount
            
            // Evict if needed
            while (currentSize + bitmapSize > maxSize && cache.isNotEmpty()) {
                val firstKey = cache.keys.first()
                val removed = cache.remove(firstKey)
                if (removed != null) {
                    currentSize -= removed.byteCount
                    removed.recycle()
                }
            }
            
            cache[key] = bitmap
            currentSize += bitmapSize
        }
        
        fun clear() {
            cache.values.forEach { it.recycle() }
            cache.clear()
            currentSize = 0
        }
    }
}
